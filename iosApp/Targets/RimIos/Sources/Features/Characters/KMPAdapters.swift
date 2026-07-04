import Foundation
import RimLogic

// MARK: - KMP → Swift value-type adapters
//
// `RimLogic` (SKIE-surfaced) exposes the KMP `Character`, `PagedResult`, and
// `Result` types as ObjC classes. These adapters bridge them onto the ported
// rim-ios value types (`Character`, `PageResult`) the SwiftUI views and TCA
// reducers consume. Lives in the app target — the Kotlin side stays unaware
// of the Swift presentation model (design.md decision 4).
//
// Swift cannot add generic-parameter-aware `extension`s on ObjC-imported
// generic classes (`extension of a generic Objective-C class cannot access the
// class's generic parameters at runtime`), so the adapters are free functions.

/// Maps the KMP `Character` onto the ported rim-ios value type.
///
/// The KMP entity flattens origin/location to a single `String` each; the
/// ported `Character` value type carries `originName`/`locationName` (plus
/// unused `originUrl`/`locationUrl` which the views never read — left empty
/// per design.md decision 4 / task 7.2).
func toCharacter(_ kmp: RimLogic.Character) -> Character {
    Character(
        id: Int(kmp.id),
        name: kmp.name,
        status: kmp.status,
        species: kmp.species,
        type: kmp.type,
        gender: kmp.gender,
        image: kmp.image,
        originName: kmp.origin,
        originUrl: "",
        locationName: kmp.location,
        locationUrl: "",
        episodeIds: kmp.episodeIds.map { $0.intValue }
    )
}

/// Maps the KMP `PagedResult` onto the ported rim-ios `PageResult`.
///
/// The KMP `PagedResult` omits the echoed page number and exposes
/// `nextPage: Int?` instead of `hasNext: Bool`, so `page` is supplied by the
/// caller (the client knows which page it requested) and `hasNext` is derived
/// from `nextPage != nil` (design.md decision 4, ADR 0005).
///
/// `items` is typed `[Any]` in Swift (ObjC NSArray<id>); the elements are
/// cast to `RimLogic.Character` — the `CharacterRepository.getCharacters`
/// contract guarantees this element type.
func toCharacterPageResult(
    _ kmp: RimLogic.PagedResult<RimLogic.Character>,
    currentPage: Int
) -> PageResult<Character> {
    let characters: [Character] = (kmp.items as [Any]).compactMap { item in
        (item as? RimLogic.Character).map(toCharacter)
    }
    return PageResult(
        items: characters,
        page: currentPage,
        totalPages: Int(kmp.totalPages),
        hasNext: kmp.nextPage != nil
    )
}

/// Deconstructs the SKIE-surfaced sealed `Result` into a Swift value or a
/// thrown error. Uses SKIE's `onEnum(of:)` to switch over the `__Sealed`
/// enum (`Result.success` / `Result.error`). Free function — extensions on
/// generic ObjC classes cannot constrain the type parameter at runtime.
func toThrowingCharacterPage(
    _ result: RimLogic.Result<RimLogic.PagedResult<RimLogic.Character>>
) throws -> RimLogic.PagedResult<RimLogic.Character> {
    switch onEnum(of: result) {
    case let .success(success):
        guard let page = success.data else {
            throw RimLogicCharactersError.unexpectedNilPayload
        }
        return page
    case let .error(failure):
        // `KotlinThrowable` is an NSObject but not an `Error`; wrap it so the
        // TCA reducer's failure path fires (design.md decision 6.2).
        throw RimLogicCharactersError.kotlin(failure.error.description)
    }
}

/// Error used when the SKIE bridge returns an unexpected nil payload or a
/// Kotlin throwable that does not bridge to `Error`.
enum RimLogicCharactersError: Error {
    case unexpectedNilPayload
    case kotlin(String)
}
