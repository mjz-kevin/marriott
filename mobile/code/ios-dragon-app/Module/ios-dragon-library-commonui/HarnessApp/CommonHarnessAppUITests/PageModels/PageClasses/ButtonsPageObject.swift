//
//  ButtonsPageObject.swift
//  CommonHarnessAppUITests
//
//  Created by Ryan Tan on 2/19/25.
//

import XCTest
import UITestUtilities

class ButtonsPageObject: PageObject, ButtonsPage {
    
    private var overlayButton: XCUIElement { app.buttons["Overlay Button"].firstMatch }
    
    func tapOverlayButtonRow() -> any OverlayButtonPage {
        overlayButton.tap()
        return OverlayButtonPageObject(app: app)
    }
    
}
