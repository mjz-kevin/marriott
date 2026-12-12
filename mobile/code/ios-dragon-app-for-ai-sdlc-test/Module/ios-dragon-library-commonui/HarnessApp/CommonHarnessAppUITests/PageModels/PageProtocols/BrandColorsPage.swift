//
//  BrandColorsPage.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 2/21/25.
//

import XCTest
import UITestUtilities

protocol BrandColorsPage: Page {
    func tapSwitchToDark() -> Self
    func areBrandColorsDisplayed(for brand: String) -> Bool
}
