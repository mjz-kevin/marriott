//
//  InputSnapshotTest.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 5/6/25.
//

@testable import CommonUI
import SnapshotTesting
import SwiftUI
import XCTest

class InputSnapshotTest: XCTestCase {
    
//    struct TestWrapper: View {
//        @State var validatedPassword: String?
//        @FocusState var pwField: PasswordField?
//        var body: some View {
//            SetPassword(value: $validatedPassword, passwordFocus: $pwField)
//        }
//    }
    
    var buttonTextVc: UIViewController = UIHostingController(
        rootView: VStack(alignment: .leading) {
                        ButtonTextInput()
                        ButtonTextInput(label: "1 Night")
                }
                .safeAreaPadding())
    
    var pickerVc: UIViewController = UIHostingController(
        rootView: VStack {
            PickerInput("Sample", value: .constant("Sample 1"), options: ["Sample 1"].map { PickerData(key: $0, label: $0)})
            TextInput("Sample", text: .constant("Sample 1"))
            HStack(spacing: 2) {
                PickerInput("Sample", value: .constant("Sample 1"), options: ["Sample 1"].map { PickerData(key: $0, label: $0)})
                TextInput("Sample", text: .constant("Sample 1"))
            }
        }.safeAreaPadding())
    
//    var pwVc: UIViewController = UIHostingController(rootView: TestWrapper().safeAreaPadding())
    
    var textInputVc: UIViewController = UIHostingController(
        rootView: VStack {
            TextInput("Form Input", text: .constant(""))
            TextInput("Form Input", placeholder: "Placehoder Text", text: .constant(""))
            TextInput("My TextField 2", text: .constant(""))
            TextInput("My TextField 3", text: .constant(""), isSecured: true)
            TextInput("My TextField 4", text: .constant(""), isSecured: true, errorMessage: "Passwords do not match")
        }.safeAreaPadding(.horizontal))
    
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testButtonTextInput() throws {
        buttonTextVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: buttonTextVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: buttonTextVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
    func testPickerInput() throws {
        pickerVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: pickerVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999))
        
        assertSnapshot(of: pickerVc,
                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
                       named: "darkMode")
    }
    
//    func testSetPassword() throws {
//        pwVc.view.frame = UIScreen.main.bounds
//        assertSnapshot(of: pwVc,
//                       as: .image(on: .iPhone13Pro, precision: 0.99))
//        
//        assertSnapshot(of: pwVc,
//                       as: .image(on: .iPhone13Pro, precision: 0.999, traits: darkMode),
//                       named: "darkMode")
//    }
    
    func testTextInput() throws {
        textInputVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: textInputVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: textInputVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
}
