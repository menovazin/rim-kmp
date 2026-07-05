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

// MARK: - Episode adapters
//
// The KMP `Episode` fields already match the ported rim-ios `Episode` value
// type field-for-field (`id`, `name`, `episodeCode`, `airDate`,
// `characterIds`), so the mappers are straight copies. The `PagedResult` and
// `Result` adapters mirror the Character ones (design.md decision 4).

/// Maps the KMP `Episode` onto the ported rim-ios value type.
func toEpisode(_ kmp: RimLogic.Episode) -> Episode {
    Episode(
        id: Int(kmp.id),
        name: kmp.name,
        episodeCode: kmp.episodeCode,
        airDate: kmp.airDate,
        characterIds: kmp.characterIds.map { $0.intValue }
    )
}

/// Maps the KMP `PagedResult<Episode>` onto the ported rim-ios `PageResult<Episode>`.
/// `hasNext = nextPage != nil`; `page` is supplied by the caller (ADR 0005).
func toEpisodePageResult(
    _ kmp: RimLogic.PagedResult<RimLogic.Episode>,
    currentPage: Int
) -> PageResult<Episode> {
    let episodes: [Episode] = (kmp.items as [Any]).compactMap { item in
        (item as? RimLogic.Episode).map(toEpisode)
    }
    return PageResult(
        items: episodes,
        page: currentPage,
        totalPages: Int(kmp.totalPages),
        hasNext: kmp.nextPage != nil
    )
}

/// Deconstructs the SKIE-surfaced sealed `Result<PagedResult<Episode>>` into a
/// Swift value or a thrown error.
func toThrowingEpisodePage(
    _ result: RimLogic.Result<RimLogic.PagedResult<RimLogic.Episode>>
) throws -> RimLogic.PagedResult<RimLogic.Episode> {
    switch onEnum(of: result) {
    case let .success(success):
        guard let page = success.data else {
            throw RimLogicCharactersError.unexpectedNilPayload
        }
        return page
    case let .error(failure):
        throw RimLogicCharactersError.kotlin(failure.error.description)
    }
}

// MARK: - Location adapters
//
// The KMP `Location` fields already match the ported rim-ios `Location` value
// type field-for-field (`id`, `name`, `type`, `dimension`, `residentIds`).

/// Maps the KMP `Location` onto the ported rim-ios value type.
func toLocation(_ kmp: RimLogic.Location) -> Location {
    Location(
        id: Int(kmp.id),
        name: kmp.name,
        type: kmp.type,
        dimension: kmp.dimension,
        residentIds: kmp.residentIds.map { $0.intValue }
    )
}

/// Maps the KMP `PagedResult<Location>` onto the ported rim-ios `PageResult<Location>`.
func toLocationPageResult(
    _ kmp: RimLogic.PagedResult<RimLogic.Location>,
    currentPage: Int
) -> PageResult<Location> {
    let locations: [Location] = (kmp.items as [Any]).compactMap { item in
        (item as? RimLogic.Location).map(toLocation)
    }
    return PageResult(
        items: locations,
        page: currentPage,
        totalPages: Int(kmp.totalPages),
        hasNext: kmp.nextPage != nil
    )
}

/// Deconstructs the SKIE-surfaced sealed `Result<PagedResult<Location>>` into a
/// Swift value or a thrown error.
func toThrowingLocationPage(
    _ result: RimLogic.Result<RimLogic.PagedResult<RimLogic.Location>>
) throws -> RimLogic.PagedResult<RimLogic.Location> {
    switch onEnum(of: result) {
    case let .success(success):
        guard let page = success.data else {
            throw RimLogicCharactersError.unexpectedNilPayload
        }
        return page
    case let .error(failure):
        throw RimLogicCharactersError.kotlin(failure.error.description)
    }
}

// MARK: - ThemeType adapter
//
// SKIE surfaces the KMP `ThemeType` enum as a native Swift enum
// (`RimLogic.ThemeType.light`/`.dark`/`.system`). The ported rim-ios
// `RimColorScheme` is `dark`/`light`; `SYSTEM` maps to `nil` meaning "follow
// system" (design.md decision 3).

/// Maps the KMP `ThemeType` onto the ported `RimColorScheme?`.
/// `DARK → .dark`, `LIGHT → .light`, `SYSTEM → nil` (follow system).
func toRimColorScheme(_ kmp: RimLogic.ThemeType) -> RimColorScheme? {
    switch kmp {
    case .dark:   return .dark
    case .light:  return .light
    case .system: return nil
    @unknown default: return nil
    }
}

/// Maps the ported `RimColorScheme` onto the KMP `ThemeType`.
/// `.dark → DARK`, `.light → LIGHT` (the native iOS Drawer only cycles
/// dark/light, so `SYSTEM` is never written from this app).
func toThemeType(_ scheme: RimColorScheme) -> RimLogic.ThemeType {
    switch scheme {
    case .dark:  return .dark
    case .light: return .light
    }
}
