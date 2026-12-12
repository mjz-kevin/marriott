//
//  OverlayButtonPageObject.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 2/19/25.
//

import XCTest
import UITestUtilities

class OverlayButtonPageObject: PageObject, OverlayButtonPage {
    
    // Elements
    private var navBar: XCUIElement { app.navigationBars.firstMatch }
    private var overlayIconButton: XCUIElement { app.descendant(withType: .button, id: "overlayIconButton") }
    private var overlayButton: XCUIElement { app.descendant(withType: .button, id: "overlayButton") }
    private var onScrimOverlayIconButton: XCUIElement { app.descendant(withType: .button, id: "onScrimOverlayIconButton")}
    private var onScrimOverlayButton: XCUIElement { app.descendant(withType: .button, id: "onScrimOverlayButton") }
    private var iconOverlayButton: XCUIElement { app.descendant(withType: .button, id: "iconOverlayButton") }
    private var onScrimIconOverlayButton: XCUIElement { app.descendant(withType: .button, id: "onScrimIconOverlayButton") }
    
    override func isShowing() throws -> Bool {
        let overlayElements: Set = [
            navBar,
            overlayIconButton,
            overlayButton,
            onScrimOverlayIconButton,
            onScrimOverlayButton,
            iconOverlayButton,
            onScrimIconOverlayButton
        ]
        return overlayElements.allSatisfy { $0.exists }
    }
    
    func tap(_ button: XCUIElement) -> Self {
        button.tap()
        return self
    }
}
