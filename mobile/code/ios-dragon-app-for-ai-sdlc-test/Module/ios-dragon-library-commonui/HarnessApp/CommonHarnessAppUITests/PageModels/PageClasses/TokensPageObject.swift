//
//  TokensPageObject.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 2/21/25.
//

import XCTest
import UITestUtilities

class TokensPageObject: PageObject, TokensPage {
    
    private var brandColorsRow: XCUIElement { app.buttons["Brand Colors"] }
    
    func tapBrandColors() -> any BrandColorsPage {
        brandColorsRow.forceTap()
        return BrandColorsPageObject(app: app)
    }
    
}
