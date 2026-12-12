//
//  BrandColorsPageObject.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 2/21/25.
//

import XCTest
import UITestUtilities

class BrandColorsPageObject: PageObject, BrandColorsPage {
    
    // Elements
    private var navBar: XCUIElement { app.descendant(withText: "Brand Colors") }
    private var switchColorSchemeButton: XCUIElement { app.descendant(withType: .button, id: "switchColorSchemeButton") }
    
    override func isShowing() throws -> Bool {
        let pageElements = [
            navBar,
            switchColorSchemeButton
        ]
        return pageElements.allSatisfy { $0.exists }
    }
    
    func tapSwitchToDark() -> Self {
        switchColorSchemeButton.tap()
        return self
    }
    
    func areBrandColorsDisplayed(for brand: String) -> Bool {
        let brandName = app.staticTexts["\(brand)"]
        let brandCategories: Set = [
            app.descendant(withType: .other, id: "\(brand)-brandActionBackground"),
            app.descendant(withType: .other, id: "\(brand)-brandActionReverse"),
            app.descendant(withType: .other, id: "\(brand)-brandIcon"),
            app.descendant(withType: .other, id: "\(brand)-brandTextLink"),
            app.descendant(withType: .other, id: "\(brand)-brandBackground")
        ]
        
        app.scrollViews.firstMatch.scrollTo(element: brandName, direction: .down)
        return brandName.waitForState(.exists) && brandCategories.allSatisfy { $0.waitForState(.exists) }
    }
    
    
}
