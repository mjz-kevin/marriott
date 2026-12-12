//
//  DragonAppUITests.swift
//  DragonAppUITests
//
//  Created by Bain Kennedy on 8/4/25.
//

import XCTest

final class DragonAppUITests: XCTestCase {

    override func setUpWithError() throws {
        // Put setup code here. This method is called before the invocation of each test method in the class.

        // In UI tests it is usually best to stop immediately when a failure occurs.
        continueAfterFailure = false

        // In UI tests it’s important to set the initial state - such as interface orientation - required for your tests before they run. The setUp method is a good place to do this.
    }

    override func tearDownWithError() throws {
        // Put teardown code here. This method is called after the invocation of each test method in the class.
    }

    @MainActor
    func testTabsAreDisplayed() throws {
        let app = XCUIApplication()
        app.launch()
        
        // Verify tab bar exists
        let tabBar = app.tabBars.firstMatch
        XCTAssertTrue(tabBar.exists, "Tab bar should exist")
        
        // Verify Loyalty tab exists and is accessible
        let loyaltyTab = app.tabBars.buttons["Loyalty"]
        XCTAssertTrue(loyaltyTab.exists, "Loyalty tab should exist")
        XCTAssertTrue(loyaltyTab.isHittable, "Loyalty tab should be hittable")
        
        // Verify Shop tab exists and is accessible
        let shopTab = app.tabBars.buttons["Shop"]
        XCTAssertTrue(shopTab.exists, "Shop tab should exist")
        XCTAssertTrue(shopTab.isHittable, "Shop tab should be hittable")
    }
    
    @MainActor
    func testTabSwitching() throws {
        let app = XCUIApplication()
        app.launch()
        
        let loyaltyTab = app.tabBars.buttons["Loyalty"]
        let shopTab = app.tabBars.buttons["Shop"]
        
        // Test switching to Shop tab
        shopTab.tap()
        XCTAssertTrue(shopTab.isSelected, "Shop tab should be selected after tapping")
        
        // Test switching back to Loyalty tab
        loyaltyTab.tap()
        XCTAssertTrue(loyaltyTab.isSelected, "Loyalty tab should be selected after tapping")
    }
    
    @MainActor
    func testTabContent() throws {
        let app = XCUIApplication()
        app.launch()
        
        // Test that content loads or loading indicators appear
        // Since modules load asynchronously, we should see either content or loading states
        
        // Check Loyalty tab content
        let loyaltyTab = app.tabBars.buttons["Loyalty"]
        loyaltyTab.tap()
        
        // Should have either actual loyalty content or loading indicator
        let hasLoyaltyContent = app.staticTexts.containing(NSPredicate(format: "label CONTAINS 'Loading Loyalty'")).count > 0 ||
                               app.otherElements.count > 2 // More than just tab bar elements
        XCTAssertTrue(hasLoyaltyContent, "Loyalty tab should show content or loading state")
        
        // Check Shop tab content
        let shopTab = app.tabBars.buttons["Shop"]
        shopTab.tap()
        
        // Should have either actual shop content or loading indicator
        let hasShopContent = app.staticTexts.containing(NSPredicate(format: "label CONTAINS 'Loading Shop'")).count > 0 ||
                            app.otherElements.count > 2 // More than just tab bar elements
        XCTAssertTrue(hasShopContent, "Shop tab should show content or loading state")
    }

    @MainActor
    func testLaunchPerformance() throws {
        // This measures how long it takes to launch your application.
        measure(metrics: [XCTApplicationLaunchMetric()]) {
            XCUIApplication().launch()
        }
    }
}
