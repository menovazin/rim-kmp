import ComposableArchitecture
import Foundation
import RimLogic

// MARK: - ThemeStore dependency
//
// Persists the active `RimColorScheme`. The `@DependencyClient` shape, the
// `.test(scheme:)`/`.inMemory` factories, and the `themeStore` dependency key
// are ported verbatim from rim-ios so `ShellReducer` and its tests transfer
// unchanged. Only the `liveValue` is rewired: it forwards to the shared KMP
// `ThemeRepository` (resolved via the `themeRepository()` Kotlin accessor
// exposed by `:core:umbrella`) instead of rim-ios's `UserDefaults` implementation
// (design.md decision 2). The `ThemeType ↔ RimColorScheme?` adapter maps
// `DARK → .dark`, `LIGHT → .light`, `SYSTEM → nil` (follow system).

@DependencyClient
public struct ThemeStore: Sendable {
    var load: @Sendable () -> RimColorScheme?
    var save: @Sendable (RimColorScheme) -> Void
}

extension ThemeStore: DependencyKey {
    public static let liveValue = ThemeStore.live
}

extension ThemeStore: TestDependencyKey {
    /// Default test value traps on use, surfacing missing wiring in tests.
    public static let testValue = ThemeStore()
    /// In-memory test client for previews and tests that don't care about persistence.
    public static let previewValue = ThemeStore(
        load: { nil },
        save: { _ in }
    )
}

extension DependencyValues {
    public var themeStore: ThemeStore {
        get { self[ThemeStore.self] }
        set { self[ThemeStore.self] = newValue }
    }
}

// MARK: - In-memory test helpers

extension ThemeStore {
    /// Returns a deterministic in-memory test client seeded with a scheme.
    ///
    /// Tests inject this so they never touch the shared `ThemeRepository`:
    /// ```swift
    /// let store = TestStore(initialState: ...) { ShellReducer() }
    /// store.dependencies.themeStore = .test(scheme: .light)
    /// ```
    public static func test(scheme: RimColorScheme? = nil) -> ThemeStore {
        let box = Box(initial: scheme)
        return ThemeStore(
            load: { box.current },
            save: { box.current = $0 }
        )
    }

    /// Returns an in-memory client with no stored scheme.
    public static var inMemory: ThemeStore { .test(scheme: nil) }

    private final class Box: @unchecked Sendable {
        var current: RimColorScheme?
        init(initial: RimColorScheme?) { self.current = initial }
    }
}

// MARK: - Live implementation (rewired onto the shared KMP `ThemeRepository`)

extension ThemeStore {
    /// Production (live) `ThemeStore` backed by the shared `ThemeRepository`
    /// (resolved via the SKIE-surfaced `themeRepository()` accessor on `:core:umbrella`).
    /// Maps `ThemeType ↔ RimColorScheme?` (`DARK → .dark`, `LIGHT → .light`,
    /// `SYSTEM → nil`). The shared `:data` settings storage (ADR 0006) backs
    /// the theme, so iOS theme persistence is consistent with the CMP-on-iOS
    /// app.
    public static let live: ThemeStore = {
        ThemeStore(
            load: {
                guard let repo = try? themeRepository() else { return nil }
                return toRimColorScheme(repo.getTheme())
            },
            save: { scheme in
                guard let repo = try? themeRepository() else { return }
                repo.setTheme(type: toThemeType(scheme))
            }
        )
    }()
}
