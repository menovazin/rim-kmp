import ComposableArchitecture
import Foundation

/// Minimal root reducer for the Characters tracer bullet.
///
/// Mirrors the slice of `ShellReducer` (from `arch-refs/rim-ios`) that scopes
/// `CharactersReducer` and routes `cardTapped` into a `NavigationStack` path.
/// The Shell/Drawer/Logout wiring is out of scope for this slice and will be
/// added by a later native-iOS slice.
@Reducer
struct RimRootReducer {
    @ObservableState
    struct State: Equatable {
        var characters: CharactersReducer.State = CharactersReducer.State()
        var path: StackState<Path.State> = StackState()
    }

    @Reducer(state: .equatable)
    enum Path {
        case characterDetail(CharacterDetailReducer)
    }

    @CasePathable
    enum Action {
        case characters(CharactersReducer.Action)
        case path(StackAction<Path.State, Path.Action>)
    }

    var body: some ReducerOf<Self> {
        Scope(state: \.characters, action: \.characters) {
            CharactersReducer()
        }
        Reduce { state, action in
            switch action {
            case let .characters(.cardTapped(character)):
                state.path.append(.characterDetail(
                    CharacterDetailReducer.State(character: character)
                ))
                return .none
            case .characters:
                return .none
            case .path:
                return .none
            }
        }
        .forEach(\.path, action: \.path)
    }
}
