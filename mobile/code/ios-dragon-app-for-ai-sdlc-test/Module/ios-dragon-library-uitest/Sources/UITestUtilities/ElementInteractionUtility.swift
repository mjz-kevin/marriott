//
//  ElementInteractionUtility.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 2/28/25.
//

import CoreTestUtilities
import XCTest

// MARK: - Element State Management

/// Provides element state verification and waiting utilities.
///
/// These extensions enable reliable element interactions by waiting for specific states
/// before performing actions, reducing test flakiness.
extension XCUIElement {

    /// Represents possible states an element can be in.
    ///
    /// Use these states with `waitForState(_:timeout:)` to ensure elements are in the
    /// expected state before interacting with them.
    public enum ElementState {
        /// Element exists in the accessibility hierarchy
        case exists

        /// Element is enabled for user interaction
        case enabled

        /// Element is in a selected state (e.g., checkbox, tab)
        case selected

        /// Element has focus
        case hasFocus

        /// Element is hittable (visible and can receive taps)
        case hittable

        /// Element is visible on screen (non-empty frame, exists, and hittable)
        case visible

        /// Element does not exist in the accessibility hierarchy
        case notExists

        /// Keyboard has focus on this element
        case hasKeyboardFocus

        /// Element is expanded (e.g., accordion, dropdown)
        case isExpanded

        /// Element is collapsed
        case isCollapsed
    }
    
    /// Waits for a custom condition to be satisfied.
    ///
    /// Generic wait method that polls the condition until it returns `true` or the timeout expires.
    ///
    /// Example:
    /// ```swift
    /// let button = app.buttons["submit"]
    /// button.wait(timeout: 5) { $0.isEnabled && $0.label == "Submit" }
    /// ```
    ///
    /// - Parameters:
    ///   - timeout: Maximum time to wait in seconds. Default is 3 seconds.
    ///   - condition: Closure that evaluates the element and returns `true` when satisfied
    /// - Returns: `true` if condition was satisfied within timeout, `false` otherwise
    func wait(timeout: TimeInterval = 3,
              condition: @escaping (XCUIElement) -> Bool) -> Bool {
        let predicate = NSPredicate { (_, _) -> Bool in
            return condition(self)
        }

        let expectation = XCTNSPredicateExpectation(predicate: predicate, object: nil)
        return XCTWaiter().wait(for: [expectation], timeout: timeout) == .completed
    }

    /// Waits for the element to become hittable.
    ///
    /// An element is hittable when it exists and can receive tap gestures.
    ///
    /// Example:
    /// ```swift
    /// let loginButton = app.buttons["login"]
    /// if loginButton.waitForHittable() {
    ///     loginButton.tap()
    /// }
    /// ```
    ///
    /// - Parameter timeout: Maximum time to wait in seconds. Default is 5 seconds.
    /// - Returns: `true` if the element became hittable within the timeout
    public func waitForHittable(timeout: TimeInterval = 5) -> Bool {
        wait(timeout: timeout) { $0.exists && $0.isHittable }
    }

    /// Waits for the element to reach a specific state.
    ///
    /// Example:
    /// ```swift
    /// let emailField = app.textFields["email"]
    /// emailField.waitForState(.hasKeyboardFocus, timeout: 3)
    /// ```
    ///
    /// - Parameters:
    ///   - state: The desired element state
    ///   - timeout: Maximum time to wait in seconds. Default is 5 seconds.
    /// - Returns: `true` if the element reached the desired state within the timeout
    public func waitForState(_ state: ElementState, timeout: TimeInterval = 5.0) -> Bool {
        wait(timeout: timeout) {
            $0.matchesState(state)
        }
    }
    
    private func matchesState(_ state: ElementState) -> Bool {
        
        switch state {
        case .exists:
            return exists
        case .enabled:
            return isEnabled
        case .selected:
            return isSelected
        case .hasFocus:
            return hasFocus
        case .hittable:
            return isHittable
        case .visible:
            return !frame.isEmpty && exists && isHittable
        case .notExists:
            return !exists
        case .hasKeyboardFocus:
            return keyboards.element.hasFocus
        case .isExpanded:
            return value as? String == "expanded"
        case .isCollapsed:
            return value as? String == "collapsed"
        }
    }
    
}

// MARK: - Text Entry

/// Provides text input utilities for text fields and editable elements.
///
/// These methods handle text entry with automatic clearing and keyboard interaction,
/// supporting both English and Chinese locales.
extension XCUIElement {

    /// Enters text into a text field character by character.
    ///
    /// Waits for the element to become hittable, optionally clears existing text,
    /// then types the new text one character at a time for reliable input.
    ///
    /// Example:
    /// ```swift
    /// let emailField = app.textFields["email"]
    /// emailField.enterText("user@example.com")
    ///
    /// // Keep existing text and append
    /// passwordField.enterText("secret", clear: false)
    /// ```
    ///
    /// - Parameters:
    ///   - text: The text to enter
    ///   - clear: If `true`, clears existing text before entering new text. Default is `true`.
    /// - Returns: `true` if text entry was successful, `false` if element is not hittable
    @discardableResult
    public func enterText(_ text: String, clear: Bool = true) -> Bool {
        guard waitForHittable() else {
            XCTFail("UI Test: Unable to type because element is not hittable.")
            return false
        }

        if clear {
            clearText()
        }
        self.tap()
        for character in text {
            typeText(String(character))
        }
        return true
    }

    /// Clears text from a text field using menu actions and keyboard.
    ///
    /// Attempts multiple strategies for clearing text:
    /// 1. Double-tap and use "Select All" menu item (supports Chinese locale)
    /// 2. Double-tap and press delete key
    ///
    /// This method handles both English and Chinese system languages.
    func clearText() {
        let app = XCUIApplication()
        guard let stringValue = value as? String, !stringValue.isEmpty else { return }

        /// Menu Items route
        self.doubleTap()
        let selectAll = app.menuItems["Select All"].exists ? "Select All" : "拷贝"
        if app.menuItems[selectAll].exists {
            app.menuItems[selectAll].tap()
            typeText(XCUIKeyboardKey.delete.rawValue)
        }

        /// Double tap fallback
        self.tap(withNumberOfTaps: 2, numberOfTouches: 1)
        typeText(XCUIKeyboardKey.delete.rawValue)
    }

}

// MARK: - Scrolling Utilities

/// Provides scrolling utilities for bringing elements into view.
///
/// These methods handle smart scrolling with safe area awareness and boundary detection.
extension XCUIElement {

    /// Scrolls within this element until the target element is visible on screen.
    ///
    /// Performs intelligent scrolling with:
    /// - Safe area adjustment (avoids scrolling under notches/toolbars)
    /// - Boundary detection (stops when reaching scroll limits)
    /// - Visibility tracking (resets scroll count when progress is made)
    ///
    /// Example:
    /// ```swift
    /// let tableView = app.tables.firstMatch
    /// let targetCell = app.cells["hotelDetails"]
    ///
    /// // Scroll down to find the cell
    /// tableView.scrollTo(
    ///     element: targetCell,
    ///     direction: .down,
    ///     safeArea: true
    /// )
    /// ```
    ///
    /// - Parameters:
    ///   - element: The target element to scroll into view
    ///   - direction: The scroll direction (up, down, left, right)
    ///   - safeArea: If `true`, adjusts scrolling to avoid safe area insets. Default is `true`.
    ///   - velocity: The scroll gesture velocity. Default is `.fast`.
    ///   - maxScroll: Maximum number of scroll attempts. Default is 10.
    /// - Returns: `true` if the element became visible and hittable, `false` if scroll boundary was reached
    @discardableResult
    public func scrollTo(
        element: XCUIElement,
        direction: ScrollDirection,
        safeArea: Bool = true,
        velocity: XCUIGestureVelocity = .fast,
        maxScroll: Int = 10) -> Bool {
            var currentScroll = 0
            var lastFrame: CGRect?
            var lastVisible = element.isOnScreen

            while !element.isOnScreen && currentScroll < maxScroll {
                lastFrame = self.frame

                // Get vectors with safe area
                let vectors = direction.getVectors(adjustedForSafeArea: safeArea)
                let startCoord = coordinate(withNormalizedOffset: vectors.start)
                let endCoord = coordinate(withNormalizedOffset: vectors.end)

                // Scroll using drag
                startCoord.press(forDuration: 0.1, thenDragTo: endCoord, withVelocity: velocity, thenHoldForDuration: 0.1)

                let currentlyOnscreen = element.isOnScreen
                if currentlyOnscreen {
                    return true
                }

                // Check if visibility has changed
                if currentlyOnscreen != lastVisible {
                    lastVisible = currentlyOnscreen
                    currentScroll = 0
                    continue
                }

                // Check if boundary is hit
                let currentFrame = self.frame
                if lastFrame == currentFrame {
                    return false
                }

                lastFrame = currentFrame

                currentScroll += 1
            }

            return element.waitForState(.hittable)
        }

    /// Checks if the element is currently visible on screen.
    ///
    /// An element is considered on-screen if it is visible (non-empty frame,
    /// exists, and hittable) within a 4-second timeout.
    ///
    /// - Returns: `true` if the element is visible on screen
    var isOnScreen: Bool {
        return waitForState(.visible, timeout: 4) && !frame.isEmpty
    }

}
