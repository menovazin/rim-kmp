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
        KingfisherBootstrap.configure()
        let persistence = ThemeStorePersistenceAdapter(store: .live)
        _themeController = State(wrappedValue: RimThemeController(persistence: persistence))
    }

    var body: some Scene {
        WindowGroup {
            // `RimRootView` hosts a stable `@State` store of `AppRoot`;
            // live deps (TokenStore, etc.) come from DependencyKey.liveValue.
            RimRootView()
                .rimTheme(themeController.theme)
                .environment(themeController)
        }
    }
}
