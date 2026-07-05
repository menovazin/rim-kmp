import XCTest
import RimLogic

@testable import RimIos

/// Exercises the SKIE-surfaced `Result`/`PagedResult`/`Character` types and
/// the Swift adapter functions end-to-end, proving the KMP↔Swift bridge works
/// without a running Koin context or network.
///
/// The reducer's `.test(pages:)` factory already covers the Swift `PageResult`
/// mapping in the TCA layer; these tests cover the SKIE `onEnum(of:)` sealed
/// `Result` deconstruction and the KMP→Swift field mapping (design.md
/// decision 4, task 8.5).
final class RimLogicInteropTests: XCTestCase {

    // MARK: - Helpers

    private func kmpCharacter(id: Int32, name: String = "Rick") -> RimLogic.Character {
        RimLogic.Character(
            id: id,
            name: name,
            status: "Alive",
            species: "Human",
            type: "",
            gender: "Male",
            image: "https://example.com/\(id).jpeg",
            origin: "Earth (C-137)",
            location: "Citadel of Ricks",
            episodeIds: [RimLogic.KotlinInt(int: 1), RimLogic.KotlinInt(int: 2)]
        )
    }

    private func kmpPage(
        items: [RimLogic.Character],
        totalPages: Int32 = 5,
        nextPage: RimLogic.KotlinInt? = nil
    ) -> RimLogic.PagedResult<RimLogic.Character> {
        RimLogic.PagedResult(
            items: items,
            totalPages: totalPages,
            nextPage: nextPage
        )
    }

    // MARK: - Success path

    func test_success_deconstructsAndMapsFields() throws {
        let kmp = kmpPage(
            items: [kmpCharacter(id: 1), kmpCharacter(id: 2, name: "Morty")],
            totalPages: 42,
            nextPage: RimLogic.KotlinInt(int: 3)
        )
        let result: RimLogic.Result<RimLogic.PagedResult<RimLogic.Character>> =
            RimLogic.ResultSuccess(data: kmp)

        let paged = try toThrowingCharacterPage(result)
        let page = toCharacterPageResult(paged, currentPage: 2)

        XCTAssertEqual(page.items.count, 2)
        XCTAssertEqual(page.page, 2)
        XCTAssertEqual(page.totalPages, 42)
        XCTAssertTrue(page.hasNext)

        let first = page.items[0]
        XCTAssertEqual(first.id, 1)
        XCTAssertEqual(first.name, "Rick")
        XCTAssertEqual(first.originName, "Earth (C-137)")
        XCTAssertEqual(first.locationName, "Citadel of Ricks")
        XCTAssertEqual(first.originUrl, "")
        XCTAssertEqual(first.locationUrl, "")
        XCTAssertEqual(first.episodeIds, [1, 2])
    }

    func test_success_nilNextPage_mapsHasNextFalse() throws {
        let kmp = kmpPage(items: [], totalPages: 5, nextPage: nil)
        let result: RimLogic.Result<RimLogic.PagedResult<RimLogic.Character>> =
            RimLogic.ResultSuccess(data: kmp)

        let paged = try toThrowingCharacterPage(result)
        let page = toCharacterPageResult(paged, currentPage: 5)

        XCTAssertFalse(page.hasNext)
        XCTAssertEqual(page.page, 5)
    }

    // MARK: - Error path

    func test_error_throwsWrappedError() {
        let throwable = RimLogic.KotlinThrowable(message: "boom", cause: nil)
        // `ResultError` is `Result<KotlinNothing>`; Swift's static covariance
        // check rejects the direct assignment to `Result<PagedResult<Character>>`,
        // so erase through `Any` and cast back (the instance is-a `Result<T>`
        // for any `T` at runtime via Kotlin `Nothing` subtyping).
        let erased: Any = RimLogic.ResultError(error: throwable)
        let result = erased as! RimLogic.Result<RimLogic.PagedResult<RimLogic.Character>>

        XCTAssertThrowsError(try toThrowingCharacterPage(result)) { thrown in
            guard case let .kotlin(message) = thrown as? RimLogicCharactersError else {
                return XCTFail("Expected .kotlin error, got \(thrown)")
            }
            XCTAssertTrue(message.contains("boom"))
        }
    }

    // MARK: - Episode adapter round-trip

    func test_episodePage_deconstructsAndMapsFields() throws {
        let kmpEpisode = RimLogic.Episode(
            id: 7,
            name: "Pilot",
            episodeCode: "S01E01",
            airDate: "December 2, 2013",
            characterIds: [RimLogic.KotlinInt(int: 1), RimLogic.KotlinInt(int: 2)]
        )
        let kmpPage = RimLogic.PagedResult<RimLogic.Episode>(
            items: [kmpEpisode],
            totalPages: 3,
            nextPage: RimLogic.KotlinInt(int: 2)
        )
        let result: RimLogic.Result<RimLogic.PagedResult<RimLogic.Episode>> =
            RimLogic.ResultSuccess(data: kmpPage)

        let paged = try toThrowingEpisodePage(result)
        let page = toEpisodePageResult(paged, currentPage: 1)

        XCTAssertEqual(page.items.count, 1)
        XCTAssertEqual(page.page, 1)
        XCTAssertEqual(page.totalPages, 3)
        XCTAssertTrue(page.hasNext)

        let episode = page.items[0]
        XCTAssertEqual(episode.id, 7)
        XCTAssertEqual(episode.name, "Pilot")
        XCTAssertEqual(episode.episodeCode, "S01E01")
        XCTAssertEqual(episode.airDate, "December 2, 2013")
        XCTAssertEqual(episode.characterIds, [1, 2])
    }

    func test_episodePage_nilNextPage_mapsHasNextFalse() throws {
        let kmpPage = RimLogic.PagedResult<RimLogic.Episode>(
            items: [],
            totalPages: 3,
            nextPage: nil
        )
        let result: RimLogic.Result<RimLogic.PagedResult<RimLogic.Episode>> =
            RimLogic.ResultSuccess(data: kmpPage)

        let paged = try toThrowingEpisodePage(result)
        let page = toEpisodePageResult(paged, currentPage: 3)

        XCTAssertFalse(page.hasNext)
    }

    // MARK: - Location adapter round-trip

    func test_locationPage_deconstructsAndMapsFields() throws {
        let kmpLocation = RimLogic.Location(
            id: 4,
            name: "Earth (C-137)",
            type: "Planet",
            dimension: "Dimension C-137",
            residentIds: [RimLogic.KotlinInt(int: 1), RimLogic.KotlinInt(int: 2), RimLogic.KotlinInt(int: 3)]
        )
        let kmpPage = RimLogic.PagedResult<RimLogic.Location>(
            items: [kmpLocation],
            totalPages: 7,
            nextPage: RimLogic.KotlinInt(int: 2)
        )
        let result: RimLogic.Result<RimLogic.PagedResult<RimLogic.Location>> =
            RimLogic.ResultSuccess(data: kmpPage)

        let paged = try toThrowingLocationPage(result)
        let page = toLocationPageResult(paged, currentPage: 1)

        XCTAssertEqual(page.items.count, 1)
        XCTAssertEqual(page.page, 1)
        XCTAssertEqual(page.totalPages, 7)
        XCTAssertTrue(page.hasNext)

        let location = page.items[0]
        XCTAssertEqual(location.id, 4)
        XCTAssertEqual(location.name, "Earth (C-137)")
        XCTAssertEqual(location.type, "Planet")
        XCTAssertEqual(location.dimension, "Dimension C-137")
        XCTAssertEqual(location.residentIds, [1, 2, 3])
    }

    func test_locationPage_nilNextPage_mapsHasNextFalse() throws {
        let kmpPage = RimLogic.PagedResult<RimLogic.Location>(
            items: [],
            totalPages: 7,
            nextPage: nil
        )
        let result: RimLogic.Result<RimLogic.PagedResult<RimLogic.Location>> =
            RimLogic.ResultSuccess(data: kmpPage)

        let paged = try toThrowingLocationPage(result)
        let page = toLocationPageResult(paged, currentPage: 7)

        XCTAssertFalse(page.hasNext)
    }

    // MARK: - ThemeType adapter

    func test_themeType_mapping() {
        XCTAssertEqual(toRimColorScheme(.dark), .dark)
        XCTAssertEqual(toRimColorScheme(.light), .light)
        XCTAssertNil(toRimColorScheme(.system))

        XCTAssertEqual(toThemeType(.dark), .dark)
        XCTAssertEqual(toThemeType(.light), .light)
    }

    // MARK: - ThemeRepository / SessionRepository round-trip via live Koin
    //
    // These tests require a running Koin context (started by
    // `RimLogicInitializer.shared.doInit()`). They prove the SKIE-surfaced
    // `SessionRepository`/`ThemeRepository` read/write through the shared
    // `:data` settings storage. Skipped if Koin could not be started (e.g.
    // when running under a test host that lacks the iOS platform modules).

    func test_sessionRepository_roundTrip() throws {
        let repo = try koinSessionRepository()
        repo.saveToken(token: "fake_test_token")
        XCTAssertEqual(repo.getToken(), "fake_test_token")
        XCTAssertTrue(repo.hasToken())

        repo.clear()
        XCTAssertNil(repo.getToken())
        XCTAssertFalse(repo.hasToken())
    }

    func test_themeRepository_roundTrip() throws {
        let repo = try koinThemeRepository()

        repo.setTheme(type: .dark)
        XCTAssertEqual(repo.getTheme(), .dark)

        repo.setTheme(type: .light)
        XCTAssertEqual(repo.getTheme(), .light)
    }

    // MARK: - Koin startup helper

    /// Starts Koin (idempotent) and resolves the `SessionRepository`. Skips
    /// the test if Koin can't be started — the pure adapter tests above prove
    /// the bridge works; these tests verify the live repository wiring.
    private func koinSessionRepository() throws -> RimLogic.SessionRepository {
        RimLogicInitializer.shared.doInit()
        do {
            return try sessionRepository()
        } catch {
            throw XCTSkip("Koin not started in test host: \(error)")
        }
    }

    private func koinThemeRepository() throws -> RimLogic.ThemeRepository {
        RimLogicInitializer.shared.doInit()
        do {
            return try themeRepository()
        } catch {
            throw XCTSkip("Koin not started in test host: \(error)")
        }
    }
}
