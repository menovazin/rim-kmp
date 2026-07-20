import ComposableArchitecture
import Foundation
import RimLogic

// MARK: - TokenStore dependency
//
// Persists a single access token. The `@DependencyClient` shape, the
// `.test(token:)`/`.inMemory` factories, and the `tokenStore` dependency key
// are ported verbatim from rim-ios so `AppRoot`/`LoginReducer` and their tests
// transfer unchanged. Only the `liveValue` is rewired: it forwards to the
// shared KMP `SessionRepository` (resolved via the `sessionRepository()`
// Kotlin accessor exposed by `:core:umbrella`) instead of rim-ios's Keychain
// implementation (design.md decision 2). No Swift Keychain code remains.

@DependencyClient
public struct TokenStore: Sendable {
    var saveToken: @Sendable (String) async -> Void
    var getToken: @Sendable () async -> String?
    var clearToken: @Sendable () async -> Void
}

extension TokenStore: DependencyKey {
    public static let liveValue = TokenStore.live
}

extension TokenStore: TestDependencyKey {
    /// Default test value traps on use, surfacing missing wiring in tests.
    public static let testValue = TokenStore()
    /// Pre-filled in-memory test client for unit tests that don't care about the saved value.
    public static let previewValue = TokenStore(
        saveToken: { _ in },
        getToken: { nil },
        clearToken: {}
    )
}

extension DependencyValues {
    public var tokenStore: TokenStore {
        get { self[TokenStore.self] }
        set { self[TokenStore.self] = newValue }
    }
}

// MARK: - In-memory test helpers

extension TokenStore {
    /// Returns a deterministic in-memory test client seeded with a token.
    ///
    /// Tests inject this so they never touch the shared `SessionRepository`:
    /// ```swift
    /// let store = TestStore(initialState: ...) { AppRoot() }
    /// store.dependencies.tokenStore = .test(token: "fake_x")
    /// ```
    public static func test(token: String? = nil) -> TokenStore {
        var current = token
        return TokenStore(
            saveToken: { current = $0 },
            getToken: { current },
            clearToken: { current = nil }
        )
    }

    /// Returns an in-memory client with no stored token (alias for `.test(token: nil)`).
    public static var inMemory: TokenStore { .test(token: nil) }
}

// MARK: - Live implementation (rewired onto the shared KMP `SessionRepository`)

extension TokenStore {
    /// Production (live) `TokenStore` backed by the shared `SessionRepository`
    /// (resolved via the SKIE-surfaced `sessionRepository()` accessor on
    /// `:core:umbrella`). `SessionRepository` is synchronous in Kotlin; the `async`
    /// closures wrap the synchronous calls (no `await` needed — they return
    /// immediately, matching the rim-ios `TokenStore` closure signatures).
    /// The shared `:data` iOS session storage (ADR 0006) backs the token, so
    /// iOS session persistence is consistent with the CMP-on-iOS app.
    public static let live: TokenStore = {
        TokenStore(
            saveToken: { token in
                let repo = try? sessionRepository()
                repo?.saveToken(token: token)
            },
            getToken: {
                let repo = try? sessionRepository()
                return repo?.getToken()
            },
            clearToken: {
                let repo = try? sessionRepository()
                repo?.clear()
            }
        )
    }()
}
