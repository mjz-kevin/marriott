//
//  HasTooltip.swift
//  TripsHarnessApp
//
//  Created by Ryan Tan on 9/24/25.
//

/// Protocol for pages that display tooltips or info sheets.
///
/// Provides default implementations for common tooltip interactions like tapping to show,
/// dismissing, and swiping away.
///
/// Example:
/// ```swift
/// struct TripsPage: HasTooltip {
///     enum Elements: String, ElementMappable {
///         case tripsList = "trips.list"
///         // ...
///         var elementType: XCUIElement.ElementType { .table }
///     }
///
///     typealias PageElements = Elements
///     let app: XCUIApplication
///
///     func isTooltipSheetShowing() throws -> Bool {
///         return app.staticTexts["missingStayText"].exists
///     }
///
///     func verifyMissingTripTooltip() -> Self {
///         tapMissingTripTooltip()
///         assertTrue(try isTooltipSheetShowing(), "Tooltip should be visible")
///         tapDismisTooltip()
///         return self
///     }
/// }
/// ```
public protocol HasTooltip: BasePage {
    // MARK: - Verification

    /// Checks if a tooltip sheet is currently visible.
    ///
    /// - Returns: `true` if the tooltip is showing, `false` otherwise
    /// - Throws: An error if tooltip verification fails
    func isTooltipSheetShowing() throws -> Bool

    // MARK: - Interaction

    /// Taps the "missing trip" tooltip trigger element.
    ///
    /// - Returns: `self` for method chaining
    @discardableResult
    func tapMissingTripTooltip() -> Self

    /// Taps the dismiss button to close the tooltip.
    ///
    /// - Returns: `self` for method chaining
    @discardableResult
    func tapDismisTooltip() -> Self

    /// Swipes down on the tooltip to dismiss it.
    ///
    /// - Returns: `self` for method chaining
    @discardableResult
    func swipeTooltip() -> Self
}

/// Provides default implementations for common tooltip interactions.
///
/// These implementations assume standard element identifiers. Override these methods
/// if your page uses different element identifiers.
public extension HasTooltip {

    /// Default implementation that taps the missing stay tooltip button.
    ///
    /// Uses `forceTap()` to ensure interaction even if the element is partially obscured.
    ///
    /// - Returns: `self` for method chaining
    func tapMissingTripTooltip() -> Self {
        app.descendant(withType: .button, id: "missingStayTooltip").forceTap()
        return self
    }

    /// Default implementation that taps the dismiss button to close the tooltip.
    ///
    /// - Returns: `self` for method chaining
    func tapDismisTooltip() -> Self {
        app.descendant(withType: .image, id: "dismissButton").tap()
        return self
    }

    /// Default implementation that swipes down on the tooltip to dismiss it.
    ///
    /// Uses a fast swipe velocity for reliable dismissal.
    ///
    /// - Returns: `self` for method chaining
    func swipeTooltip() -> Self {
        app.descendant(withType: .staticText, id: "missingStayText").swipeDown(
            velocity: .fast
        )
        return self
    }

}
