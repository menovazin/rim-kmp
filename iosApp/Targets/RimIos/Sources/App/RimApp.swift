import RimLogic
import SwiftUI

@main
struct RimApp: App {
    @State private var themeController = RimThemeController()

    init() {
        // Start shared KMP DI before any repository/use-case resolution.
        //
        // IMPORTANT: the correct call is `RimLogicInitializer.shared.doInit()`.
        // In Swift, `RimLogicInitializer.init()` resolves to the ObjC class
        // factory method (creates an instance) — NOT the Kotlin `fun init()`
        // which starts Koin. The actual Kotlin function is exported as
        // `doInit()` on the shared singleton per the ObjC swift_name attribute.
        //
        // Idempotent: a second call is a no-op (Koin's `startKoin` guards
        // against re-entry once a context is active).
        RimLogicInitializer.shared.doInit()
        // Seed the theme controller from the shared `ThemeRepository` (the
        // Drawer toggle later writes back through `ThemeStore.live`, which
        // forwards to the same repository).
        if let scheme = ThemeStore.live.load() {
            themeController.setScheme(scheme)
        }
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
