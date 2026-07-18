import RimLogic
import SwiftUI

private struct ThemeStorePersistenceAdapter: RimThemePersistence {
    let store: ThemeStore
    func load() -> RimColorScheme? { store.load() }
    func save(_ scheme: RimColorScheme) { store.save(scheme) }
}

@main
struct RimApp: App {
    @State private var themeController: RimThemeController

    init() {
        // Start shared KMP DI before any repository/use-case resolution.
        RimLogicInitializer.shared.doInit()
        RimFonts.registerIfNeeded()
        let persistence = ThemeStorePersistenceAdapter(store: .live)
        _themeController = State(wrappedValue: RimThemeController(persistence: persistence))
    }

    var body: some Scene {
        WindowGroup {
            // `RimRootView` (ported from rim-ios) constructs `AppRootView`
            // with the `AppRoot` reducer and wires `TokenStore.live`.
            RimRootView()
                .rimTheme(themeController.theme)
                .environment(themeController)
        }
    }
}
