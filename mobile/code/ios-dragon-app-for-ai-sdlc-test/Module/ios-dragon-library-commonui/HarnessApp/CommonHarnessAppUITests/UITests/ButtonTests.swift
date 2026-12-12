//
//  ButtonTests.swift
//  CommonHarnessAppUITests
//
//  Created by Ryan Tan on 2/19/25.
//

import XCTest
import UITestUtilities

final class ButtonTests: TestCase {
    
    var overlayButtonsPage: OverlayButtonPage!
    
    override func setUp() async throws {
        try await super.setUpWithError()
        let homePage = HomePageObject(app: app)
        overlayButtonsPage = homePage.tapButtonsRow()
            .tapOverlayButtonRow()
    }

    override func tearDown() async throws {
        try await super.tearDownWithError()
    }

    func testOverlayButtons() throws {
        // View Page elements
        XCTAssertTrue(try overlayButtonsPage.isShowing())
        
    }
}
