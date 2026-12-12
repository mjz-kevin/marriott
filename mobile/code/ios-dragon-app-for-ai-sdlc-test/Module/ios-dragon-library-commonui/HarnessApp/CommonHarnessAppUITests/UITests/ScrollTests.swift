//
//  ScrollTests.swift
//  CommonHarnessAppUITests
//
//  Created by Ryan Tan on 2/21/25.
//

import XCTest
import UITestUtilities

final class ScrollTests: TestCase {

    var brandColorsPage: BrandColorsPage!
    
    override func setUp() async throws {
        try await super.setUpWithError()
        let homePage = HomePageObject(app: app)
        brandColorsPage = homePage.tapTokensRow()
            .tapBrandColors()
    }

    override func tearDown() async throws {
        try await super.tearDownWithError()
    }

    func testBrandColors() async throws {
        
        // Verify Brand Colors page
        XCTAssertTrue(try brandColorsPage.isShowing())
        
        // Flip Color Scheme
        brandColorsPage = brandColorsPage.tapSwitchToDark()
        XCTAssertTrue(try brandColorsPage.isShowing())
        
        // Scroll to specific Brand and verify color categories are displayed
        XCTAssertTrue(brandColorsPage.areBrandColorsDisplayed(for: "FourPoints"))
        
    }
}
