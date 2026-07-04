import ComposableArchitecture
import Foundation
import RimLogic

// MARK: - RimLogicCharactersClient
//
// TCA dependency client bridging the SwiftUI/TCA layer to the shared KMP
// `CharacterRepository` exposed by the `RimLogic` framework. Mirrors rim-ios's
// `APIClient` shape exactly so the ported `CharactersReducer` and its tests
// transfer verbatim — only the dependency key's live value changes (the live
// value calls Kotlin via SKIE instead of URLSession). Design.md decision 5.

@DependencyClient
struct RimLogicCharactersClient: Sendable {
    var fetchCharacters: @Sendable (Int) async throws -> PageResult<Character>
}

// MARK: - DependencyKey

extension RimLogicCharactersClient: DependencyKey {
    static let liveValue: RimLogicCharactersClient = .live
}

extension RimLogicCharactersClient: TestDependencyKey {
    static let testValue = RimLogicCharactersClient()
    static let previewValue = RimLogicCharactersClient(
        fetchCharacters: { _ in
            PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
        }
    )
}

extension DependencyValues {
    /// Backs the reducer's `@Dependency(\.apiClient)` — kept verbatim from
    /// rim-ios so the ported `CharactersReducer` and its `TestStore` tests need
    /// no edits (only the type is renamed; the dependency key stays `apiClient`).
    var apiClient: RimLogicCharactersClient {
        get { self[RimLogicCharactersClient.self] }
        set { self[RimLogicCharactersClient.self] = newValue }
    }
}

// MARK: - In-memory test helpers (verbatim from rim-ios, type-renamed)

extension RimLogicCharactersClient {
    /// Returns a deterministic test client that serves `pages` in order.
    public static func test(pages: [PageResult<Character>]) -> RimLogicCharactersClient {
        var iterator = pages.makeIterator()
        return RimLogicCharactersClient(
            fetchCharacters: { _ in
                iterator.next() ?? PageResult(items: [], page: 1, totalPages: 1, hasNext: false)
            }
        )
    }

    /// Returns a test client that always throws the given error.
    public static func failing(
        with error: Error = URLError(.notConnectedToInternet)
    ) -> RimLogicCharactersClient {
        RimLogicCharactersClient(
            fetchCharacters: { _ in throw error }
        )
    }
}

// MARK: - Live implementation (rewired onto the KMP framework)

extension RimLogicCharactersClient {
    /// Live client: resolves the shared `CharacterRepository` from Koin (via the
    /// SKIE-surfaced `characterRepository()` accessor on `:logic`), calls the
    /// SKIE-async `getCharacters(page:)`, deconstructs the sealed `Result` enum,
    /// and maps onto the ported `PageResult<Character>`.
    static let live: RimLogicCharactersClient = RimLogicCharactersClient(
        fetchCharacters: { page in
            let repo = try characterRepository()
            let result = try await repo.getCharacters(page: Int32(page))
            let paged = try toThrowingCharacterPage(result)
            return toCharacterPageResult(paged, currentPage: page)
        }
    )
}
