//
//  HomePageObject.swift
//  CommonHarnessAppUITests
//
//  Created by Ryan Tan on 2/19/25.
//

import XCTest
import UITestUtilities

class HomePageObject: PageObject, HomePage {
    
    private var tokensRow: XCUIElement { app.buttons["Tokens"] }
    private var buttonsRow: XCUIElement { app.buttons["Buttons"] }
    private var inputRow: XCUIElement { app.buttons["Input"] }
    
    func tapButtonsRow() -> any ButtonsPage {
        buttonsRow.forceTap()
        return ButtonsPageObject(app: app)
    }
    
    func tapTokensRow() -> any TokensPage {
        tokensRow.forceTap()
        return TokensPageObject(app: app)
    }
    
    func tapInputRow() -> any InputPage {
        inputRow.forceTap()
        return InputPageObject(app: app)
    }
    
}
