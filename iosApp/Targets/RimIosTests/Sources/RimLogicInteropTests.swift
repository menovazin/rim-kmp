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
}
