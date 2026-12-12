//
//  InputPageObject.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 2/21/25.
//

import XCTest
import UITestUtilities

class InputPageObject: PageObject, InputPage {
    
    private var sampleTextField: XCUIElement { app.textFields["sampleTextField"] }
    private var samplePicker: XCUIElement { app.textFields["samplePicker"] }
    private var areaCodePicker: XCUIElement {  app.textFields["areaCodePicker"] }
    private var phoneTextField: XCUIElement {  app.textFields["phoneTextField"] }
    
    override func isShowing() throws -> Bool {
        let elements: Set = [
            sampleTextField,
            samplePicker,
            areaCodePicker,
            phoneTextField
        ]
    
        return elements.allSatisfy { $0.exists }
    }
    
    func placeText(entry: String) -> Self {
        sampleTextField.enterText(entry)
        return self
    }
    
    func setPicker(option: String) -> Self {
        if getPickerValue == "" {
            samplePicker.forceTap(timeout: 2)
        }
        app.pickers.pickerWheels.firstMatch.setPicker(to: option)
        return self
    }
    
    func setAreaCode(_ code: String) -> Self {
        if getAreaCode == "" {
            areaCodePicker.forceTap(timeout: 2)
        }
        app.pickers.pickerWheels.firstMatch.setPicker(to: code)
        return self
    }
    
    func placePhone(entry: String) -> Self {
        phoneTextField.enterText(entry)
        return self
    }
    
    var getTextFieldValue: String {
        sampleTextField.value as? String ?? ""
    }
    
    var getPickerValue: String {
        samplePicker.value as? String ?? ""
    }
    
    var getAreaCode: String {
        areaCodePicker.value as? String ?? ""
    }
    
    var getPhoneNumber: String {
        phoneTextField.value as? String ?? ""
    }
}
