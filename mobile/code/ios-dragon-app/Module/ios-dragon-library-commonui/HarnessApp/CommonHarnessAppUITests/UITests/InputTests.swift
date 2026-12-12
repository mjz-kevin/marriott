//
//  InputTests.swift
//  CommonHarnessAppUITests
//
//  Created by Ryan Tan on 2/20/25.
//

import XCTest
import UITestUtilities

final class InputTests: TestCase {

    var inputPage: InputPage!
    
    override func setUp() async throws {
        try await super.setUpWithError()
        let homePage = HomePageObject(app: app)
        inputPage = homePage.tapInputRow()
    }

    override func tearDown() async throws {
        try await super.tearDownWithError()
    }

    func testInput() throws {
        
        // Test Typing
        let text = "Typing over Sample Placeholder"
        XCTAssertTrue(try inputPage.isShowing())
        inputPage.placeText(entry: text)
        XCTAssertEqual(inputPage.getTextFieldValue, text)
        
        // Test Picker
        inputPage.setPicker(option: "Option 2")
        XCTAssertEqual(inputPage.getPickerValue, "Option 2")
        inputPage.setPicker(option: "Option 1")
        XCTAssertEqual(inputPage.getPickerValue, "Option 1")
        inputPage.setPicker(option: "Option 3")
        XCTAssertEqual(inputPage.getPickerValue, "Option 3")
        
        // Test Area code and phone
        let areaCode = "3"
        let phoneNumber = "323-555-4321"
        inputPage.setAreaCode(areaCode)
        inputPage.placeText(entry: phoneNumber)
        XCTAssertEqual(inputPage.getAreaCode, areaCode)
        XCTAssertEqual(inputPage.getTextFieldValue, phoneNumber)
        
    }

}
