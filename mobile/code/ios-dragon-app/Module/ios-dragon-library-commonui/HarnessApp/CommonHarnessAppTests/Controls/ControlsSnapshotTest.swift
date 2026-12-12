//
//  ControlsSnapshotTest.swift
//  CommonHarnessApp
//
//  Created by Ryan Tan on 5/5/25.
//

@testable import CommonUI
import SnapshotTesting
import SwiftUI
import XCTest

class ControlsSnapshotTest: XCTestCase {
    
    var enabledVc: UIViewController = UIHostingController(
        rootView: VStack {
            HStack {
                Text("Checkbox 1")
                Spacer()
                Checkbox("Checkbox 1", isChecked: .constant(true))
            }
            HStack {
                Text("Checkbox 2")
                Spacer()
                Checkbox("Checkbox 2", isChecked: .constant(false))
            }
        }.safeAreaPadding())
    
    var disabledVc: UIViewController = UIHostingController(
        rootView: VStack {
            HStack {
                Text("Checkbox 3")
                Spacer()
                Checkbox("Checkbox 3", isChecked: .constant(true))
            }
            HStack {
                Text("Checkbox 4")
                Spacer()
                Checkbox("Checkbox 4", isChecked: .constant(false))
            }
        }.safeAreaPadding().disabled(true))
    
    var doubleSliderVc: UIViewController = UIHostingController(
        rootView: VStack {
            let selection: ClosedRange<CGFloat> = 250...800
            let closedRange: ClosedRange<CGFloat> = 0...1000
            Text("Selected Range: \(Int(selection.lowerBound)):\(Int(selection.upperBound))")
            DoubleSliderView(
                selection: .constant(selection),
                in: closedRange,
                minimumDistance: 250
            )
        }.safeAreaPadding())
    
    var dropDownVc: UIViewController = UIHostingController(
        rootView: VStack {
            Dropdown("Brand Colors", items: Color.HotelBrand.allCases, selection: .constant(Color.HotelBrand.acHotels))
                .padding()
                .clipShape(RoundedRectangle(cornerRadius: 10))
                .textStyle(.bodySmall)
            HStack(alignment: .top, spacing: 10) {
                Image(icon: .hospitality(type: Icon.Hospitality.accessibility))
                    .frame(width: 16, height: 16)
                Dropdown("Hospitality Icons", items: Icon.Hospitality.allCases.sorted(by: { $0.rawValue < $1.rawValue }), selection: .constant(.accessibility))
            }.padding().textStyle(.bodySmall)
        }.safeAreaPadding())
    
    var radioVc: UIViewController = UIHostingController(
        rootView: VStack(alignment: .leading, space: .spaceDemiLarge) {
            RadioButton(isSelected: .constant(true), label: "Test Item")
            RadioButton(isSelected: .constant(false), label: "Test Item2")
            Divider()
            ForEach(RadioButtonTest.allCases, id: \.self) { testCase in
                RadioButton(tag: testCase, selection: .constant(RadioButtonTest.option3), label: testCase.rawValue)

            }
        }.safeAreaPadding())
    
    var stepperVc: UIViewController = UIHostingController(
        rootView: VStack(alignment: .leading, space: .spaceDemiLarge) {
            HStack {
                Text("No Range")
                Spacer()
                BonvoyStepper(value: .constant(1))
            }
            HStack {
                Text("Range 2-10")
                Spacer()
                BonvoyStepper(value: .constant(2), range: 2...10)
            }
            HStack {
                Text("Range 3-9 step by 3")
                Spacer()
                BonvoyStepper(value: .constant(3), range: 3...9, step: 3)
            }
        }.safeAreaPadding())
    
    var darkMode = UITraitCollection(userInterfaceStyle: UIUserInterfaceStyle.dark)
    
    func testEnabledCheckbox() throws {
        enabledVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: enabledVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: enabledVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testDisabledCheckbox() throws {
        disabledVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: disabledVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: disabledVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testDoubleSlider() throws { // Need to display double slider
        doubleSliderVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: doubleSliderVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: doubleSliderVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testDropdown() throws {
        dropDownVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: dropDownVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: dropDownVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testRadioButton() throws {
        radioVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: radioVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: radioVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
    func testStepper() throws {
        stepperVc.view.frame = UIScreen.main.bounds
        assertSnapshot(of: stepperVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99))
        
        assertSnapshot(of: stepperVc,
                       as: .image(on: .iPhone13Pro, precision: 0.99, traits: darkMode),
                       named: "darkMode")
    }
    
}
