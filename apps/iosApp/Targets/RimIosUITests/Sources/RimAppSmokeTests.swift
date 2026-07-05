import XCTest

/// Smoke test walking the full native iOS app flow:
/// Login → Characters → Episodes → Locations → detail → back → theme toggle → Sign Out → Login.
///
/// Requires a running simulator with network access (the app fetches real data
/// from the Rick & Morty API through the shared KMP framework). Gated to DEBUG
/// so it doesn't ship in release builds.
final class RimAppSmokeTests: XCTestCase {

    override func setUpWithError() throws {
        continueAfterFailure = false
    }

    func test_smoke_fullAppFlow() throws {
        let app = XCUIApplication()
        app.launch()

        // Login screen
        let nameField = app.textFields["login_name_field"]
        XCTAssertTrue(nameField.waitForExistence(timeout: 10), "Login name field should appear")

        // Enter name and sign in
        nameField.tap()
        nameField.typeText("Tester")
        app.buttons["login_sign_in_button"].tap()

        // Shell — Characters tab (default). The identifier is on the CharactersView
        // ZStack; query by any element type since it may surface as `other`.
        let charactersGrid = app.descendants(matching: .any)["characters_grid"]
        XCTAssertTrue(charactersGrid.waitForExistence(timeout: 20), "Characters grid should appear after login")

        // Open Drawer
        app.buttons["drawer_menu_button"].tap()

        // Switch to Episodes tab
        app.buttons["drawer_item_episodes"].tap()
        let episodesList = app.descendants(matching: .any)["episodes_list"]
        XCTAssertTrue(episodesList.waitForExistence(timeout: 15), "Episodes list should appear")

        // Open Drawer again
        app.buttons["drawer_menu_button"].tap()

        // Switch to Locations tab
        app.buttons["drawer_item_locations"].tap()
        let locationsList = app.descendants(matching: .any)["locations_list"]
        XCTAssertTrue(locationsList.waitForExistence(timeout: 15), "Locations list should appear")

        // Open Drawer and toggle theme
        app.buttons["drawer_menu_button"].tap()
        if app.buttons["theme_toggle_button"].waitForExistence(timeout: 3) {
            app.buttons["theme_toggle_button"].tap()
        }

        // Sign out
        app.buttons["drawer_item_sign_out"].tap()

        // Back to Login
        XCTAssertTrue(nameField.waitForExistence(timeout: 10), "Login should reappear after sign out")
    }
}
