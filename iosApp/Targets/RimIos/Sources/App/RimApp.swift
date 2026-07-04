import RimLogic
import SwiftUI

/// Live persistence for the active color scheme, backed by `UserDefaults`.
private struct LiveThemePersistence: RimThemePersistence {
    func load() -> RimColorScheme? {
        guard let raw = UserDefaults.standard.string(forKey: "theme") else { return nil }
        return RimColorScheme(rawValue: raw)
    }

    func save(_ scheme: RimColorScheme) {
        UserDefaults.standard.set(scheme.rawValue, forKey: "theme")
    }
}

@main
struct RimApp: App {
    @State private var themeController = RimThemeController(persistence: LiveThemePersistence())

    init() {
        // Start shared KMP DI before any repository/use-case resolution.
        // Idempotent: a second call is a no-op (Koin's `startKoin` guards
        // against re-entry once a context is active).
        RimLogicInitializer.init()
    }

    var body: some Scene {
        WindowGroup {
            RimRootView()
                .rimTheme(themeController.theme)
                .environment(themeController)
        }
    }
}
