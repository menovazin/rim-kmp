import RimShared
import SwiftUI
import UIKit

/// Bridges the shared Compose Multiplatform UI (`MainViewController`) into
/// SwiftUI. `MainViewControllerKt.MainViewController()` starts shared Koin DI
/// and returns a `UIViewController` hosting `RimApp()`.
struct ComposeView: UIViewControllerRepresentable {
    func makeUIViewController(context: Context) -> UIViewController {
        MainViewControllerKt.MainViewController()
    }

    func updateUIViewController(_ uiViewController: UIViewController, context: Context) {}
}

struct ContentView: View {
    var body: some View {
        ComposeView()
            .ignoresSafeArea(.all)
    }
}
