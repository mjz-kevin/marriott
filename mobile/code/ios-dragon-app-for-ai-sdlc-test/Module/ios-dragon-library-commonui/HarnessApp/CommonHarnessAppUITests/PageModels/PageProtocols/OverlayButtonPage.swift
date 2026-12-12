//
//  OverlayButtonPage.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 2/19/25.
//

import XCTest
import UITestUtilities

protocol OverlayButtonPage: Page {
    func tap(_ button: XCUIElement) -> Self
    
}
