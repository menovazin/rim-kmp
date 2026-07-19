import RimLogic
import SwiftUI

@main
struct RimApp: App {
    init() {
        // Start shared KMP DI before any repository/use-case resolution.
        RimLogicInitializer.shared.doInit()
        RimFonts.registerIfNeeded()
        KingfisherBootstrap.configure()
    }

    var body: some Scene {
        WindowGroup {
            // `RimRootView` hosts a stable `@State` store of `AppRoot`;
            // live deps (TokenStore, ThemeStore, etc.) come from DependencyKey.liveValue.
            // Theme is owned by `AppRoot` state and applied via `.rimTheme` in `RimRootView`.
            RimRootView()
        }
    }
}
