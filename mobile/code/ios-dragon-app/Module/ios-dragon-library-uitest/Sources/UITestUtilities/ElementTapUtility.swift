//
//  ElementTapUtility.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 7/23/25.
//

import XCTest

// MARK: - Verified Tap Interactions

/// Provides advanced tap functionality with interaction verification.
///
/// The `forceTap` method provides reliable tap interactions by tracking app and element
/// state before and after the tap. It prioritizes detecting UI changes for strong verification,
/// but gracefully handles idempotent operations through fallback verification.
///
/// This makes it interchangeable with `tap()` while providing additional reliability for
/// flaky UI elements or situations where standard `tap()` may not consistently work.
///
/// ## When to use `tap()` instead of `forceTap()`:
/// - When state changes are not reliably detected within the timeout period
/// - Performance-critical scenarios where verification overhead is unnecessary
extension XCUIElement {

    /// Captures a snapshot of the app's current UI state.
    ///
    /// Tracks navigation bars, alerts, sheets, pickers, and text field focus
    /// to detect whether a tap interaction caused UI changes.
    private struct AppState {
        let navBarId: String?
        let alertsPresented: Bool
        let sheetsPresented: Bool
        let pickersPresented: Bool
        let textFieldsCount: Int
        
        @MainActor init(app: XCUIApplication) {
            let navBar = app.navigationBars.firstMatch
            navBarId = navBar.exists ? navBar.identifier : nil
            alertsPresented = !app.alerts.allElementsBoundByIndex.isEmpty
            sheetsPresented = !app.sheets.allElementsBoundByIndex.isEmpty
            pickersPresented = !app.pickerWheels.allElementsBoundByIndex.isEmpty
            textFieldsCount = app.textFields.matching(NSPredicate(format: "hasFocus == true")).count
        }
        
        static func == (lhs: AppState, rhs: AppState) -> Bool {
            return lhs.navBarId == rhs.navBarId &&
            lhs.alertsPresented == rhs.alertsPresented &&
            lhs.sheetsPresented == rhs.sheetsPresented &&
            lhs.pickersPresented == rhs.pickersPresented &&
            lhs.textFieldsCount == rhs.textFieldsCount
        }
    }
    
    /// Stores element identification attributes for re-querying after interaction.
    ///
    /// Since element references can become stale after UI changes, this struct
    /// stores the necessary attributes to find the element again.
    @MainActor
    private struct ElementIdentifier {
        let type: XCUIElement.ElementType
        let id: String?
        let label: String?
        let value: String?
        
        init(element: XCUIElement) {
            type = element.elementType
            id = element.identifier.isEmpty ? nil : element.identifier
            label = element.label.isEmpty ? nil : element.label
            value = element.value as? String
        }
        
        func findElement(in app: XCUIApplication) -> XCUIElement? {
            // Check Id
            if let elementId = id, !elementId.isEmpty {
                let element = app.descendants(matching: type)[elementId].firstMatch
                if element.exists {
                    return element
                }
            }
            
            // Check Label
            if let elementLabel = label, !elementLabel.isEmpty {
                let elements = app.descendants(matching: type).matching(NSPredicate(format: "label == %@", elementLabel))
                if elements.count > 0 {
                    return elements.firstMatch
                }
            }
            
            // Check value
            if let elementValue = value, !elementValue.isEmpty {
                let elements = app.descendants(matching: type).matching(NSPredicate(format: "value == %@", elementValue))
                if elements.count > 0 {
                    return elements.firstMatch
                }
            }
            return nil
        }
    }
    
    /// Captures the interaction state of an element.
    ///
    /// Tracks element properties that typically change in response to user interaction,
    /// allowing verification that a tap actually affected the element or app state.
    @MainActor
    private struct ElementInteractionState: Equatable {
        let exists: Bool
        let isEnabled: Bool
        let isSelected: Bool
        let isHittable: Bool
        let hasFocus: Bool
        let value: String?
        let label: String?
        
        init(element: XCUIElement) {
            if element.exists {
                exists = true
                isEnabled = element.isEnabled
                isSelected = element.isSelected
                isHittable = element.isHittable
                hasFocus = element.hasFocus
                value = element.value as? String
                label = element.label.isEmpty ? nil : element.label
            } else {
                exists = false
                isEnabled = false
                isSelected = false
                isHittable = false
                hasFocus = false
                value = nil
                label = nil
            }
        }
        
        static var nonExistent: ElementInteractionState {
            return ElementInteractionState(
                exists: false,
                isEnabled: false,
                isSelected: false,
                isHittable: false,
                hasFocus: false,
                value: nil,
                label: nil
            )
        }
        
        private init(exists: Bool, isEnabled: Bool, isSelected: Bool, isHittable: Bool, hasFocus: Bool, value: String?, label: String?) {
            self.exists = exists
            self.isEnabled = isEnabled
            self.isSelected = isSelected
            self.isHittable = isHittable
            self.hasFocus = hasFocus
            self.value = value
            self.label = label
        }
    }
    
    private func safeTap() -> (ElementIdentifier, AppState, ElementInteractionState) {
        let app = XCUIApplication()
        let elementId = ElementIdentifier(element: self)
        let previousAppState = AppState(app: app)
        let previousElementState = ElementInteractionState(element: self)
        
        // Tap
        let center = coordinate(withNormalizedOffset: CGVector(dx: 0.5, dy: 0.5))
        center.tap()
        
        return (elementId, previousAppState, previousElementState)
    }
    
    /// Taps the element with verification that the interaction succeeded.
    ///
    /// Unlike the standard `tap()` method, `forceTap` provides stronger verification by detecting
    /// UI changes after the tap. It prioritizes detecting state changes but gracefully handles
    /// idempotent operations where no change is expected.
    ///
    /// Verification strategies (in order of preference):
    /// 1. **App-level changes**: Navigation transitions, alerts/sheets appearing, picker presentation
    /// 2. **Element-level changes**: State changes (enabled/disabled, selected/unselected), focus changes, value/label updates
    /// 3. **Fallback verification**: If no change detected, verifies element is still responsive (exists and enabled/hittable)
    /// 4. **Element disappearance**: If element no longer exists, assumes successful navigation/dismissal
    ///
    /// The method waits for the element to be hittable before attempting the tap, then checks
    /// for changes every 0.1 seconds for up to the specified timeout. This makes it interchangeable
    /// with `tap()` for most use cases while providing additional reliability.
    ///
    /// Example:
    /// ```swift
    /// // Tap a button and verify it triggered navigation or state change
    /// let bookButton = app.buttons["bookHotel"]
    /// bookButton.forceTap(timeout: 5, attempts: 3)
    ///
    /// // Tap a textfield (works even if already focused)
    /// let emailField = app.textFields["email"]
    /// emailField.forceTap()
    /// ```
    ///
    /// - Parameters:
    ///   - timeout: Maximum time to wait for the element to be hittable and verify tap completion. Default is 2 seconds.
    ///   - attempts: Number of tap attempts if verification fails. Default is 2.
    ///   - verify: Whether to verify the tap succeeded by detecting state changes. Default is true.
    ///              Set to false when state changes aren't reliably detected (e.g., custom modals, dismiss regions).
    /// - Returns: `true` if tap was verified successful, `false` otherwise
    @discardableResult
    public func forceTap(timeout: TimeInterval = 2, attempts: Int = 2, verify: Bool = true) -> Bool {
        /// Wait for element to be hittable, fallback to exists for transparent overlays
        if !waitForState(.hittable, timeout: timeout) {
            // Fallback: check if element exists (for transparent dismiss regions)
            guard waitForState(.exists, timeout: timeout) else {
                XCTFail("UI Test: Element not found after \(timeout) seconds.")
                return false
            }
        }

        var tries = 0
        /// Retry if needed while verifying interaction
        while tries < attempts {
            let (elementId, previousState, previousElementState) = safeTap()

            // Skip verification if requested
            if !verify {
                return true
            }

            if verifyTap(elementId: elementId, previousState: previousState, previousElementState: previousElementState) {
                return true
            }

            tries += 1
            if tries < attempts {
                print("UI Test: Retrying tap (attempt \(tries + 1) of \(attempts)).")
            }
        }
        XCTFail("UI Test: Failed to tap element after \(attempts) attempts.")
        return false
    }
    
    /// Verify tap interaction
    private func verifyTap(
        elementId: ElementIdentifier,
        previousState: AppState,
        previousElementState: ElementInteractionState,
        timeout: TimeInterval = 3
    ) -> Bool {
        let start = Date()
        let app = XCUIApplication()
        let checkInterval: TimeInterval = 0.1

        // Wait for UI to update
        while Date().timeIntervalSince(start) < timeout {
            let currentState = AppState(app: app)

            let currentElementState: ElementInteractionState
            if let elementCheck = elementId.findElement(in: app) {
                currentElementState = ElementInteractionState(element: elementCheck)
            } else {
                // Element disappeared after tap - likely navigated away
                if elementId.type == .link ||
                    (elementId.type == .button && previousElementState.exists) {
                    return true
                }
                currentElementState = ElementInteractionState.nonExistent
            }

            if hasUIChanged(previous: previousState, current: currentState) {
                return true
            }

            if hasElementChanged(elementType: elementId.type,
                                 previous: previousElementState,
                                 current: currentElementState) {
                return true
            }

            // Small delay to avoid excessive CPU usage and allow UI to settle
            Thread.sleep(forTimeInterval: checkInterval)
        }

        // Fallback verification: No change detected, but verify tap completed successfully
        // This handles idempotent operations (e.g., tapping already-focused textfield)
        if let element = elementId.findElement(in: app) {
            // Element still exists - verify it's in a valid, responsive state
            return element.exists && (element.isHittable || element.isEnabled)
        }

        // Element disappeared - likely successful navigation or dismissal
        return true
    }
    
    /// Check for UI Changes
    private func hasUIChanged(previous: AppState, current: AppState) -> Bool {
        // Compare navigation
        if let previousNav = previous.navBarId,
           let currentNav = current.navBarId,
           previousNav != currentNav {
            return true
        }
        
        if (previous.navBarId == nil) !=  (current.navBarId == nil) {
            return true
        }
        
        // New UI
        if (previous.alertsPresented != current.alertsPresented) ||
            (previous.sheetsPresented != current.sheetsPresented) ||
            (previous.pickersPresented != current.pickersPresented) {
            return true
        }
        
        // Textfield focus change
        if previous.textFieldsCount != current.textFieldsCount {
            return true
        }
            
        return false
    }
    
    /// Check Element Changes
    private func hasElementChanged(
        elementType: XCUIElement.ElementType,
        previous: ElementInteractionState,
        current: ElementInteractionState
    ) -> Bool {
        switch elementType {
        case .button:
            // Button state changed
            if previous.isEnabled != current.isEnabled {
                return true
            }

            // Button label or value changed
            if previous.value != current.value || previous.label != current.label {
                return true
            }

            // Button no longer exists (navigated away)
            if previous.exists && !current.exists {
                return true
            }

            // For buttons that don't change state, consider tap successful
            // if button is still hittable (didn't break anything)
            return current.isHittable

        case .textField, .secureTextField:
            // Textfield focus changed
            return current.hasFocus || (previous.hasFocus != current.hasFocus)

        case .cell:
            // Cell selection changed
            if previous.isSelected != current.isSelected {
                return true
            }

            return current.exists && current.isHittable

        case .switch:
            // Switch value changed
            if previous.value != current.value {
                return true
            }

            return current.exists

        case .picker, .datePicker:
            // Picker became selected or picker wheels appeared
            let app = XCUIApplication()
            return current.isSelected || app.pickerWheels.count > 0

        case .tab:
            // Tab selection changed
            return previous.isSelected != current.isSelected

        case .link:
            // Link tapped - element should disappear or become non-hittable
            return !current.exists || !current.isHittable

        default:
            // For unknown types, verify element is still responsive
            return current.exists && current.isHittable

        }
    }
}
