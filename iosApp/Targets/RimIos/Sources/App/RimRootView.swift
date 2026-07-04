import ComposableArchitecture
import SwiftUI

/// Minimal root for the Characters tracer bullet.
///
/// The Shell/Drawer is out of scope for this slice; the root directly hosts
/// the Characters grid inside a `NavigationStack` and pushes `CharacterDetail`
/// on card tap. Future native-iOS slices (Episodes, Locations, Login, Shell)
/// will replace this with the full `RimRootView` from rim-ios.
struct RimRootView: View {
    @Environment(\.rimTheme) private var theme

    @State private var store: StoreOf<RimRootReducer> = Store(
        initialState: RimRootReducer.State()
    ) {
        RimRootReducer()
    }

    var body: some View {
        NavigationStack(
            path: $store.scope(state: \.path, action: \.path)
        ) {
            VStack(spacing: 0) {
                RimAppBar(
                    title: "Characters",
                    leading: .none
                )

                CharactersView(
                    store: store.scope(state: \.characters, action: \.characters)
                )
            }
            .toolbar(.hidden, for: .navigationBar)
        } destination: { store in
            switch store.case {
            case let .characterDetail(detailStore):
                CharacterDetailView(store: detailStore)
            }
        }
        .tint(theme.colors.primary)
    }
}
