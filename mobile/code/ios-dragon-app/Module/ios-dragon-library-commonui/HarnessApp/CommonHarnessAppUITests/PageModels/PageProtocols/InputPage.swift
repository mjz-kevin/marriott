//
//  InputPage.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 2/21/25.
//

import XCTest
import UITestUtilities

protocol InputPage: Page {
    
    @discardableResult func placeText(entry: String) -> Self
    @discardableResult func setPicker(option: String) -> Self
    @discardableResult func setAreaCode(_ code: String) -> Self
    @discardableResult func placePhone(entry: String) -> Self
    var getTextFieldValue: String { get }
    var getPickerValue: String { get }
    var getAreaCode: String { get }
    
}
