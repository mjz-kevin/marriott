//
//  ElementUtility.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 3/18/25.
//

import XCTest
import Foundation

// MARK: - Picker Utilities

/// Provides utilities for interacting with picker wheels, date pickers, switches, and keyboards.
///
/// These extensions handle common UI control interactions with retry logic and
/// bilingual support (English and Chinese).
extension XCUIElement {

    /// Direction for picker wheel scrolling.
    public enum PickerDirection {
        /// Scroll upward to select higher values
        case up

        /// Scroll downward to select lower values
        case down
    }

    /// Sets a picker wheel to the specified value.
    ///
    /// Scrolls the picker in the specified direction and attempts to adjust to the target value.
    /// Retries multiple times if the initial attempts fail.
    ///
    /// Example:
    /// ```swift
    /// let yearPicker = app.pickerWheels.firstMatch
    /// yearPicker.setPicker(to: "2025", direction: .down, attempts: 10)
    /// ```
    ///
    /// - Parameters:
    ///   - target: The target value to select
    ///   - direction: The scroll direction. Default is `.up`.
    ///   - attempts: Maximum number of attempts. Default is 5.
    /// - Returns: `true` if the picker was successfully set to the target value
    @discardableResult
    public func setPicker(to target: String,
                          direction: PickerDirection = .up,
                          attempts: Int = 5) -> Bool {
        var tries = 0
        
        guard waitForHittable() else {
            XCTFail("UITest: Picker is not accessible")
            return false
        }
        
        guard self.elementType == .pickerWheel else {
            XCTFail("Element is not a Picker")
            return false
        }
        
        while tries < attempts {
            
            if self.value as? String == target {
                return true
            }
            
            switch direction {
            case .up:
                self.swipeUp(velocity: .slow)
            case .down:
                self.swipeDown(velocity: .slow)
            }
            
            self.adjust(toPickerWheelValue: target)
            
            tries += 1
        }
        return false
    }
    
}

// MARK: - Date Picker Utilities

/// Provides date selection utilities for date pickers.
///
/// Handles both English and Chinese locales for month and year selection.
extension XCUIElement {

    /// Selects a specific date in a date picker.
    ///
    /// Expands the date picker, navigates to the correct month and year,
    /// then taps the specific day button.
    ///
    /// Example:
    /// ```swift
    /// let datePicker = app.datePickers.firstMatch
    /// let checkInDate = Date().addingTimeInterval(86400 * 7) // 7 days from now
    /// datePicker.selectDate(checkInDate)
    /// ```
    ///
    /// - Parameter date: The date to select
    public func selectDate(_ date: Date) {
        self.tap()
        
        /// Date Components
        let calendar = Calendar.current
        let dayComponent = calendar.component(.day, from: date)
        let monthComponent = calendar.component(.month, from: date)
        let yearComponent = calendar.component(.year, from: date)
        
        /// Navigate to selected month and year
        goToMonthAndYear(monthComponent, yearComponent)
        
        /// Select specific day
        let dayFormat = String(format: "%d",dayComponent)
        let day = self.buttons.staticTexts[dayFormat].firstMatch
        
        if day.waitForState(.hittable, timeout: 2) {
            day.forceTap()
        }
    }
    
    private func goToMonthAndYear(_ month: Int, _ year: Int) {
        
        /// Expand Date Picker
        let monthAndYearButton = self.buttons["DatePicker.Show"].firstMatch
        
        /// Tap Date Picker drop down to expose picker wheel
        if monthAndYearButton.waitForState(.hittable) {
            monthAndYearButton.forceTap()
        } else {
            self.navigationBars.firstMatch.staticTexts.firstMatch.forceTap()
        }
        
        /// Select the year
        if self.buttons["月"].exists {
            self.pickerWheels.firstMatch.setPicker(to: String(year)+"年")
        } else {
            self.pickerWheels.element(boundBy: 1).setPicker(to: String(year))
        }
        
        /// Select the month
        if self.buttons["月"].exists {
            self.pickerWheels.element(boundBy: 1).setPicker(to: String(month)+"月")
        } else {
            self.pickerWheels.firstMatch.setPicker(to: String(month))
        }
        
        self.buttons["DatePicker.Hide"].firstMatch.tap()
        
    }
    
    /// Selects today's date in the date picker.
    ///
    /// Taps the "Today" button to quickly select the current date.
    ///
    /// Example:
    /// ```swift
    /// let datePicker = app.datePickers.firstMatch
    /// datePicker.selectToday()
    /// ```
    func selectToday() {
        self.buttons.contains(text: "Today").firstMatch.forceTap()
    }
}

// MARK: - Switch Utilities

/// Provides switch toggle utilities with state verification.
extension XCUIElement {

    /// Sets a switch to the specified on/off state.
    ///
    /// Only toggles the switch if its current state differs from the target state.
    /// Verifies that the switch reached the desired state after toggling.
    ///
    /// Example:
    /// ```swift
    /// let notificationsSwitch = app.switches["notifications"]
    /// notificationsSwitch.setSwitch(to: true)  // Turn on
    ///
    /// let darkModeSwitch = app.switches["darkMode"]
    /// darkModeSwitch.setSwitch(to: false)  // Turn off
    /// ```
    ///
    /// - Parameter value: The desired switch state (`true` for on, `false` for off)
    /// - Returns: `true` if the switch was successfully set to the target state
    @discardableResult
    public func setSwitch(to value: Bool) -> Bool {
        guard self.exists else {
            XCTFail("Switch does not exist")
            return false
        }
        
        /// Current State
        let currentState = self.value as? String
        let currentValueIsOn = currentState == "1" || currentState == "true" || currentState == "on"
        
        /// Toggle based on value
        if currentValueIsOn != value {
            self.tap()
        }
        
        /// Verify the switches expected state
        let newState = self.value as? String
        let newValueIsOn = newState == "1" || newState == "true" || newState == "on"
        
        if newValueIsOn != value {
            XCTFail("Couldn't set toggle to \(value)")
            return false
        }
        
        return true
    }
}

// MARK: - Keyboard Utilities

/// Provides keyboard interaction utilities with multiple dismiss strategies.
///
/// These methods handle keyboard appearance, dismissal with various fallback strategies,
/// and work with different keyboard types and configurations.
extension XCUIApplication {

    /// Waits for the keyboard to appear on screen.
    ///
    /// Example:
    /// ```swift
    /// let emailField = app.textFields["email"]
    /// emailField.tap()
    /// app.waitForKeyboard(timeout: 5)
    /// ```
    ///
    /// - Parameter timeout: Maximum time to wait in seconds. Default is 3 seconds.
    /// - Returns: `true` if the keyboard appeared within the timeout
    @discardableResult
    public func waitForKeyboard(timeout: TimeInterval = 3) -> Bool {
        let keyboard = self.keyboards.firstMatch
        let expectation = XCTNSPredicateExpectation(predicate: NSPredicate(format: "exists == true"), object: keyboard)
        
        let result = XCTWaiter.wait(for: [expectation], timeout: timeout)
        return result == .completed
    }
    
    /// Dismisses the on-screen keyboard using multiple strategies.
    ///
    /// Tries different dismissal methods in sequence:
    /// 1. Tap "Hide keyboard" button
    /// 2. Tap "Done" button (keyboard, navigation bar, or toolbar)
    /// 3. Tap "Return" or similar buttons (Continue, Next, Join, Send, Search, Go)
    /// 4. Tap outside the keyboard area
    ///
    /// Automatically handles keyboard tutorial dismissal if present.
    ///
    /// Example:
    /// ```swift
    /// let emailField = app.textFields["email"]
    /// emailField.enterText("user@example.com")
    /// app.dismissKeyboard()
    /// ```
    ///
    /// - Parameter attempts: Maximum number of dismissal attempts. Default is 3.
    /// - Returns: `true` if the keyboard was successfully dismissed
    @discardableResult
    public func dismissKeyboard(attempts: Int = 3) -> Bool {
        let keyboard = self.keyboards.firstMatch
        
        /// Dismiss keyboard tutorial if displayed
        if self.otherElements["UIContinuousPathIntroductionView"].buttons["Continue"].exists {
            self.buttons["Continue"].tap()
        }
        
        /// Do nothing if keyboard is not displayed
        guard keyboard.exists else {
            return true
        }
        
        var retries = 0
        
        /// Goes through methods to dismiss
        while keyboard.exists && retries < attempts {
            retries += 1
            if useHideKeyboard() || useDoneButtonToDismiss() ||
                useReturnButtonToDismiss() || useOutsideTap() {
                if !keyboard.exists {
                    break
                }
            }
        }
        
        if keyboard.exists {
            XCTFail("Couldn't dismiss keyboard with \(attempts) attempts.")
        }
        
        return false
    }
    
    /// Try dismissing keyboard using the Done button
    private func useDoneButtonToDismiss() -> Bool {
        /// From the keyboard
        let doneButton = keyboards.buttons["Done"].firstMatch
        let navDoneButton = navigationBars.buttons["Done"].firstMatch
        let toolBarDoneButton = toolbars.buttons["Done"].firstMatch
        
        let similarButtons = [
            doneButton,
            navDoneButton,
            toolBarDoneButton
        ]
        
        /// Look for Done buttons on keyboard, navbar, and toolbar
        for btn in similarButtons {
            if btn.exists {
                btn.tap()
                return !self.keyboards.element.exists
            }
        }
        return false
        
    }
    
    /// Try dismissing keyboard using the Return button
    private func useReturnButtonToDismiss() -> Bool {
        let returnButton = keyboards.buttons["Return"].firstMatch
        if returnButton.exists {
            returnButton.tap()
            return true
        }
        
        /// Tries to handle different keyboards that use buttons similar to Return
        let similarButtons = ["Continue", "Next", "Join", "Send", "Search", "Go"]
        
        for btn in similarButtons {
            let keyboardBtn = keyboards.buttons[btn].firstMatch
            if keyboardBtn.exists {
                keyboardBtn.tap()
                return true
            }
        }
        return false
        
    }
    
    /// Try dismissing keyboard using the Hide Keyboard toolbar button
    private func useHideKeyboard() -> Bool {
        let hideKeyboard = keyboards.buttons["Hide keyboard"].firstMatch
        if hideKeyboard.exists {
            hideKeyboard.tap()
            return true
        }
        
        /// Tries to handle similar buttons if Hide Keyboard is not present
        let dismissKeyboard = keyboards.buttons.matching(NSPredicate(format: "identifier CONTAINS[cd] 'keyboard'"))
        if dismissKeyboard.firstMatch.exists {
            dismissKeyboard.firstMatch.tap()
            return true
        }
        return false
        
    }
    
    /// Try dismissing keyboard using the Hide Keyboard toolbar button
    private func useOutsideTap() -> Bool {
        /// Tap right above keyboard
        coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.1)).tap()
        return true
        
    }
    
//    @discardableResult
//    func isKeyboardDismissed(timeout: TimeInterval = 1) -> Bool {
//        let keyboard = self.keyboards.element
//        let expectation = XCTNSPredicateExpectation(predicate: NSPredicate(format: "exists == false"), object: keyboard)
//        
//        let result = XCTWaiter.wait(for: [expectation], timeout: timeout)
//        return result == .completed
//    }
}
