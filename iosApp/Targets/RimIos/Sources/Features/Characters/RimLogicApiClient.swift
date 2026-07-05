import ComposableArchitecture
import Foundation
import RimLogic

// MARK: - RimLogicApiClient
//
// TCA dependency client bridging the SwiftUI/TCA layer to the shared KMP
// repositories (`CharacterRepository`/`EpisodeRepository`/`LocationRepository`)
// exposed by the `RimLogic` framework. Mirrors rim-ios's `APIClient` shape
// exactly so the ported `CharactersReducer`/`EpisodesReducer`/`LocationsReducer`
// and their tests transfer verbatim — only the dependency key's live value
// changes (the live value calls Kotlin via SKIE instead of URLSession).
// Design.md decision 1.

@DependencyClient
struct RimLogicApiClient: Sendable {
    var fetchCharacters: @Sendable (Int) async throws -> PageResult<Character>
    var fetchEpisodes: @Sendable (Int) async throws -> PageResult<Episode>
    var fetchLocations: @Sendable (Int) async throws -> PageResult<Location>
}

// MARK: - DependencyKey

extension RimLogicApiClient: DependencyKey {
    static let liveValue: RimLogicApiClient = .live
}

extension RimLogicApiClient: TestDependencyKey {
    static let testValue = RimLogicApiClient()
    static let previewValue = RimLogicApiClient(
        fetchCharacters: { _ in
            PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
        },
        fetchEpisodes: { _ in
            PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
        },
        fetchLocations: { _ in
            PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
        }
    )
}

extension DependencyValues {
    /// Backs the reducer's `@Dependency(\.apiClient)` — kept verbatim from
    /// rim-ios so the ported `CharactersReducer`/`EpisodesReducer`/`LocationsReducer`
    /// and their `TestStore` tests need no edits (only the type is renamed;
    /// the dependency key stays `apiClient`).
    var apiClient: RimLogicApiClient {
        get { self[RimLogicApiClient.self] }
        set { self[RimLogicApiClient.self] = newValue }
    }
}

// MARK: - In-memory test helpers (verbatim from rim-ios, type-renamed)

extension RimLogicApiClient {
    /// Returns a deterministic test client that serves character `pages` in order.
    public static func test(pages: [PageResult<Character>]) -> RimLogicApiClient {
        var iterator = pages.makeIterator()
        return RimLogicApiClient(
            fetchCharacters: { _ in
                iterator.next() ?? PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
            },
            fetchEpisodes: { _ in
                PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
            },
            fetchLocations: { _ in
                PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
            }
        )
    }

    /// Returns a deterministic test client that serves episode `pages` in order.
    public static func test(episodes pages: [PageResult<Episode>]) -> RimLogicApiClient {
        var iterator = pages.makeIterator()
        return RimLogicApiClient(
            fetchCharacters: { _ in
                PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
            },
            fetchEpisodes: { _ in
                iterator.next() ?? PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
            },
            fetchLocations: { _ in
                PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
            }
        )
    }

    /// Returns a deterministic test client that serves location `pages` in order.
    public static func test(locations pages: [PageResult<Location>]) -> RimLogicApiClient {
        var iterator = pages.makeIterator()
        return RimLogicApiClient(
            fetchCharacters: { _ in
                PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
            },
            fetchEpisodes: { _ in
                PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
            },
            fetchLocations: { _ in
                iterator.next() ?? PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
            }
        )
    }

    /// Returns a test client that always throws the given error for all three endpoints.
    public static func failing(
        with error: Error = URLError(.notConnectedToInternet)
    ) -> RimLogicApiClient {
        RimLogicApiClient(
            fetchCharacters: { _ in throw error },
            fetchEpisodes: { _ in throw error },
            fetchLocations: { _ in throw error }
        )
    }

    // MARK: - Per-endpoint failing aliases (parity with rim-ios's `APIClient`)

    /// Returns a test client whose `fetchEpisodes` always throws. Kept so the
    /// ported rim-ios `EpisodesReducerTests` (which use `.failingEpisodes()`)
    /// transfer verbatim.
    public static func failingEpisodes(
        with error: Error = URLError(.notConnectedToInternet)
    ) -> RimLogicApiClient {
        failing(with: error)
    }

    /// Returns a test client whose `fetchLocations` always throws. Kept so the
    /// ported rim-ios `LocationsReducerTests` (which use `.failingLocations()`)
    /// transfer verbatim.
    public static func failingLocations(
        with error: Error = URLError(.notConnectedToInternet)
    ) -> RimLogicApiClient {
        failing(with: error)
    }
}

// MARK: - Live implementation (rewired onto the KMP framework)

extension RimLogicApiClient {
    /// Live client: resolves the shared repositories from Koin (via the
    /// SKIE-surfaced `characterRepository()`/`episodeRepository()`/`locationRepository()`
    /// accessors on `:logic`), calls the SKIE-async `getCharacters(page:)` /
    /// `getEpisodes(page:)` / `getLocations(page:)`, deconstructs each sealed
    /// `Result` enum, and maps onto the ported `PageResult<T>` value types.
    static let live: RimLogicApiClient = RimLogicApiClient(
        fetchCharacters: { page in
            do {
                NSLog("RIMDBG: fetchCharacters(\(page)) start")
                let repo = try characterRepository()
                let result = try await repo.getCharacters(page: Int32(page))
                NSLog("RIMDBG: fetchCharacters(\(page)) result=\(result)")
                let paged = try toThrowingCharacterPage(result)
                return toCharacterPageResult(paged, currentPage: page)
            } catch {
                NSLog("RIMDBG: fetchCharacters(\(page)) failed: \(error)")
                throw error
            }
        },
        fetchEpisodes: { page in
            do {
                NSLog("RIMDBG: fetchEpisodes(\(page)) start")
                let repo = try episodeRepository()
                let result = try await repo.getEpisodes(page: Int32(page))
                let paged = try toThrowingEpisodePage(result)
                return toEpisodePageResult(paged, currentPage: page)
            } catch {
                NSLog("RIMDBG: fetchEpisodes(\(page)) failed: \(error)")
                throw error
            }
        },
        fetchLocations: { page in
            do {
                NSLog("RIMDBG: fetchLocations(\(page)) start")
                let repo = try locationRepository()
                let result = try await repo.getLocations(page: Int32(page))
                let paged = try toThrowingLocationPage(result)
                return toLocationPageResult(paged, currentPage: page)
            } catch {
                NSLog("RIMDBG: fetchLocations(\(page)) failed: \(error)")
                throw error
            }
        }
    )
}
