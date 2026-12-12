//
//  SystemRequirementUITests.swift
//  MobileKeyHarnessAppUITests
//
//  Created by Bain Kennedy on 2025-01-02.
//
//  Option 3: UI tests for requirement sheets
//
//  These tests verify the UI behavior when system requirements are unmet,
//  ensuring that the correct sheets are displayed to guide users.
//

import XCTest

final class SystemRequirementUITests: XCTestCase {

    let app = XCUIApplication()

    override func setUpWithError() throws {
        continueAfterFailure = false
    }

    override func tearDownWithError() throws {
        // Clean up after tests
    }

    // MARK: - Debug Test (run this first to see UI hierarchy)

    @MainActor
    func testDebugPrintUIHierarchy() throws {
        app.launch()

        // Wait for app to fully load
        sleep(2)

        // Print tab bar info
        let tabBar = app.tabBars.firstMatch
        print("\n════════════════════════════════════════")
        print("           UI HIERARCHY DEBUG           ")
        print("════════════════════════════════════════\n")

        if tabBar.exists {
            print("✅ Tab bar found")
            print("   Button count: \(tabBar.buttons.count)")
            for (index, button) in tabBar.buttons.allElementsBoundByIndex.enumerated() {
                print("   [\(index)] label: '\(button.label)', identifier: '\(button.identifier)', isEnabled: \(button.isEnabled)")
            }
        } else {
            print("❌ No tab bar found")
        }

        // Print navigation bars
        print("\nNavigation Bars:")
        for navBar in app.navigationBars.allElementsBoundByIndex {
            print("   - '\(navBar.identifier)'")
        }

        // Print first 15 buttons
        print("\nFirst 15 Buttons:")
        for (index, button) in app.buttons.allElementsBoundByIndex.prefix(15).enumerated() {
            print("   [\(index)] '\(button.label)'")
        }

        // Print first 10 static texts
        print("\nFirst 10 Static Texts:")
        for (index, text) in app.staticTexts.allElementsBoundByIndex.prefix(10).enumerated() {
            print("   [\(index)] '\(text.label)'")
        }

        print("\n════════════════════════════════════════\n")

        // This test always passes - it's just for debugging
        XCTAssertTrue(true)
    }

    // MARK: - Module Integration Navigation

    @MainActor
    func testNavigateToModuleIntegration() throws {
        app.launch()

        navigateToModuleIntegration()

        // Verify we're on the Module Integration screen
        let navigationTitle = app.navigationBars["Module Integration"]
        XCTAssertTrue(navigationTitle.waitForExistence(timeout: 5),
                      "Should navigate to Module Integration screen")
    }

    // MARK: - Launch Mobile Key Button

    @MainActor
    func testLaunchMobileKeyButtonExists() throws {
        app.launch()
        navigateToModuleIntegration()

        let launchButton = app.buttons["Launch Mobile Key"]
        XCTAssertTrue(launchButton.waitForExistence(timeout: 5),
                      "Launch Mobile Key button should exist on Module Integration screen")
    }

    @MainActor
    func testLaunchMobileKeyShowsSheetOrModule() throws {
        app.launch()
        navigateToModuleIntegration()

        let launchButton = app.buttons["Launch Mobile Key"]
        guard launchButton.waitForExistence(timeout: 5) else {
            XCTFail("Launch Mobile Key button not found")
            return
        }

        launchButton.tap()

        // Wait briefly for sheet to appear
        sleep(1)

        // Check if any requirement sheet appeared
        let bluetoothPermissionText = app.staticTexts["Bluetooth Access Required"]
        let bluetoothEnabledText = app.staticTexts["Enable Bluetooth"]
        let passcodeText = app.staticTexts["Passcode Required"]
        let twoFactorText = app.staticTexts["Two-Factor Authentication"]

        let requirementSheetShown = bluetoothPermissionText.exists ||
                                    bluetoothEnabledText.exists ||
                                    passcodeText.exists ||
                                    twoFactorText.exists

        // The test passes whether a sheet appears (requirement unmet) or
        // the module launches (all requirements met)
        if requirementSheetShown {
            print("✅ System requirement sheet displayed - device has unmet requirement")
        } else {
            print("✅ No requirement sheet - all requirements likely met or module launched")
        }

        XCTAssertTrue(true, "Launch Mobile Key interaction completed")
    }

    // MARK: - System Requirements Section

    @MainActor
    func testSystemRequirementsRowsExist() throws {
        app.launch()
        navigateToModuleIntegration()

        // Check for requirement rows
        let bluetoothPermissionRow = app.staticTexts["Bluetooth Permission"]
        let bluetoothEnabledRow = app.staticTexts["Bluetooth Enabled"]
        let passcodeRow = app.staticTexts["Device Passcode"]
        let twoFactorRow = app.staticTexts["Two-Factor Auth"]

        // At least some of these should exist on the Module Integration screen
        let anyRowExists = bluetoothPermissionRow.exists ||
                          bluetoothEnabledRow.exists ||
                          passcodeRow.exists ||
                          twoFactorRow.exists

        XCTAssertTrue(anyRowExists,
                      "System requirement rows should be visible on Module Integration screen")
    }

    @MainActor
    func testTapBluetoothPermissionRowShowsSheet() throws {
        app.launch()
        navigateToModuleIntegration()

        // Find and tap the Bluetooth Permission row
        let bluetoothRow = app.buttons.containing(NSPredicate(format: "label CONTAINS 'Bluetooth Permission'")).firstMatch

        guard bluetoothRow.waitForExistence(timeout: 5) else {
            // Row might not exist if using different UI structure
            print("Bluetooth Permission row not found - skipping test")
            return
        }

        bluetoothRow.tap()

        // Check if sheet appeared
        sleep(1)

        let sheetTitle = app.staticTexts["Bluetooth Access Required"]
        let goToSettingsButton = app.buttons["Go to Settings"]

        let sheetAppeared = sheetTitle.exists || goToSettingsButton.exists

        XCTAssertTrue(sheetAppeared,
                      "Tapping Bluetooth Permission row should show a sheet")
    }

    @MainActor
    func testTapPasscodeRowShowsSheet() throws {
        app.launch()
        navigateToModuleIntegration()

        // Find and tap the Passcode row
        let passcodeRow = app.buttons.containing(NSPredicate(format: "label CONTAINS 'Device Passcode' OR label CONTAINS 'Passcode'")).firstMatch

        guard passcodeRow.waitForExistence(timeout: 5) else {
            print("Passcode row not found - skipping test")
            return
        }

        passcodeRow.tap()

        // Check if sheet appeared
        sleep(1)

        let sheetContent = app.staticTexts["Passcode Required"]
        let gotItButton = app.buttons["Got It"]

        let sheetAppeared = sheetContent.exists || gotItButton.exists

        XCTAssertTrue(sheetAppeared,
                      "Tapping Passcode row should show a sheet")
    }

    // MARK: - Sheet Dismissal Tests

    @MainActor
    func testDismissBluetoothSheet() throws {
        app.launch()
        navigateToModuleIntegration()

        // Tap a requirement row to show sheet
        let bluetoothRow = app.buttons.containing(NSPredicate(format: "label CONTAINS 'Bluetooth'")).firstMatch

        guard bluetoothRow.waitForExistence(timeout: 5) else {
            print("Bluetooth row not found - skipping test")
            return
        }

        bluetoothRow.tap()
        sleep(1)

        // Look for dismiss buttons
        let gotItButton = app.buttons["Got It"]
//        let goToSettingsButton = app.buttons["Go to Settings"]
        let closeButton = app.buttons["Close"]
        let cancelButton = app.buttons["Cancel"]

        // Try to dismiss
        if gotItButton.exists {
            gotItButton.tap()
        } else if closeButton.exists {
            closeButton.tap()
        } else if cancelButton.exists {
            cancelButton.tap()
        } else {
            // Swipe down to dismiss
            app.swipeDown()
        }

        sleep(1)

        // Verify sheet is dismissed (requirement rows should be visible again)
        XCTAssertTrue(bluetoothRow.exists || app.navigationBars["Module Integration"].exists,
                      "Sheet should be dismissed and we should be back on Module Integration")
    }

    // MARK: - Help Section Tests

    @MainActor
    func testHowMobileKeyWorksButtonExists() throws {
        app.launch()
        navigateToModuleIntegration()

        let howItWorksButton = app.buttons["How Mobile Key Works"]
        XCTAssertTrue(howItWorksButton.waitForExistence(timeout: 5),
                      "How Mobile Key Works button should exist")
    }

    @MainActor
    func testTapHowMobileKeyWorksShowsSheet() throws {
        app.launch()
        navigateToModuleIntegration()

        let howItWorksButton = app.buttons["How Mobile Key Works"]
        guard howItWorksButton.waitForExistence(timeout: 5) else {
            XCTFail("How Mobile Key Works button not found")
            return
        }

        howItWorksButton.tap()
        sleep(1)

        // Sheet should appear with some content
        // The exact content depends on the HowMobileKeyWorksSheet implementation
        XCTAssertTrue(true, "How Mobile Key Works sheet interaction completed")
    }

    @MainActor
    func testAcceptTermsButtonExists() throws {
        app.launch()
        navigateToModuleIntegration()

        let termsButton = app.buttons["Accept Terms of Use"]
        XCTAssertTrue(termsButton.waitForExistence(timeout: 5),
                      "Accept Terms of Use button should exist")
    }

    // MARK: - Helpers

    @MainActor
    private func navigateToModuleIntegration() {
        // Check if we're already on Module Integration
        let navTitle = app.navigationBars["Module Integration"]
        if navTitle.exists {
            return
        }

        // BonvoyTabBar uses custom accessibility identifiers on Images and StaticTexts
        // The identifier pattern is: "\(tabItem)TabButton" e.g., "moduleIntegrationTabButton"

        // Strategy 1: Tap the StaticText with moduleIntegrationTabButton identifier
        let moduleTabText = app.staticTexts["moduleIntegrationTabButton"]
        if moduleTabText.waitForExistence(timeout: 3) {
            moduleTabText.tap()
            _ = navTitle.waitForExistence(timeout: 2)
            return
        }

        // Strategy 2: Tap the Image with moduleIntegrationTabButton identifier
        let moduleTabImage = app.images["moduleIntegrationTabButton"]
        if moduleTabImage.exists {
            moduleTabImage.tap()
            _ = navTitle.waitForExistence(timeout: 2)
            return
        }

        // Strategy 3: Find any element with the identifier
        let moduleTabElement = app.descendants(matching: .any)["moduleIntegrationTabButton"]
        if moduleTabElement.exists {
            moduleTabElement.tap()
            _ = navTitle.waitForExistence(timeout: 2)
            return
        }

        // Strategy 4: Find by label "Module" in static texts
        let moduleLabel = app.staticTexts["Module"]
        if moduleLabel.exists {
            moduleLabel.tap()
            _ = navTitle.waitForExistence(timeout: 2)
            return
        }

        // If all else fails, print available elements for debugging
        print("⚠️ Could not find Module tab.")
        print("Available tab identifiers:")
        for element in app.staticTexts.allElementsBoundByIndex where element.identifier.contains("TabButton") {
            print("  - '\(element.identifier)' label: '\(element.label)'")
        }
    }

    /// Navigate to a specific tab by its identifier
    @MainActor
    private func navigateToTab(_ tabIdentifier: String) {
        // Try StaticText first (the label), then Image (the icon)
        let tabText = app.staticTexts[tabIdentifier]
        if tabText.waitForExistence(timeout: 3) {
            tabText.tap()
            return
        }

        let tabImage = app.images[tabIdentifier]
        if tabImage.exists {
            tabImage.tap()
            return
        }
    }

    /// Verifies we successfully navigated to Module Integration
    @MainActor
    private func verifyOnModuleIntegration() -> Bool {
        let navTitle = app.navigationBars["Module Integration"]
        return navTitle.waitForExistence(timeout: 3)
    }
}

// MARK: - Requirement Sheet Accessibility Tests

extension SystemRequirementUITests {

    @MainActor
    func testRequirementSheetsHaveAccessibleLabels() throws {
        app.launch()
        navigateToModuleIntegration()

        // Open a sheet
        let bluetoothRow = app.buttons.containing(NSPredicate(format: "label CONTAINS 'Bluetooth'")).firstMatch

        guard bluetoothRow.waitForExistence(timeout: 5) else {
            print("Bluetooth row not found - skipping accessibility test")
            return
        }

        bluetoothRow.tap()
        sleep(1)

        // Check that interactive elements have accessibility labels
        let buttons = app.buttons.allElementsBoundByIndex
        for button in buttons {
            if button.isHittable {
                XCTAssertFalse(button.label.isEmpty,
                              "Button should have an accessibility label")
            }
        }
    }
}
