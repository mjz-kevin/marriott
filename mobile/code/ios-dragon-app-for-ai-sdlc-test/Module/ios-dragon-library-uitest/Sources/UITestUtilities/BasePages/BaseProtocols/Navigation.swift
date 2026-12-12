//
//  Navigation.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/12/25.
//

import XCTest

/// Protocol for pages that can be dismissed (e.g., modals, sheets, popovers).
///
/// Implement this protocol on page objects representing dismissable UI elements.
///
/// Example:
/// ```swift
/// struct FilterSheet: Dismissable {
///     enum Elements: String, ElementMappable {
///         case closeButton = "filter.close"
///         // ...
///         var elementType: XCUIElement.ElementType { .button }
///     }
///
///     typealias PageElements = Elements
///     let app: XCUIApplication
///
///     func dismiss() -> HotelListPage {
///         app.buttons[Elements.closeButton.rawValue].tap()
///         return HotelListPage(app: app)
///     }
///
///     func isDismissable() -> Bool {
///         return app.buttons[Elements.closeButton.rawValue].exists
///     }
/// }
/// ```
public protocol Dismissable: BasePage {
    /// Dismisses the page and returns the destination page.
    ///
    /// - Returns: The page object that should be displayed after dismissal
    func dismiss() -> Any

    /// Checks whether the page can currently be dismissed.
    ///
    /// - Returns: `true` if the dismiss action is available, `false` otherwise
    func isDismissable() -> Bool
}

/// Protocol for pages with back navigation capability.
///
/// Implement this protocol on page objects that support navigating back to a previous screen.
///
/// Example:
/// ```swift
/// struct HotelDetailsPage: BackNavigation {
///     enum Elements: String, ElementMappable {
///         case backButton = "nav.back"
///         // ...
///         var elementType: XCUIElement.ElementType { .button }
///     }
///
///     typealias PageElements = Elements
///     let app: XCUIApplication
///
///     func navigateBack<T: BasePage>() -> T {
///         app.buttons[Elements.backButton.rawValue].tap()
///         return T(app: app)
///     }
///
///     func canNavigateBack() -> Bool {
///         return app.buttons[Elements.backButton.rawValue].exists
///     }
/// }
/// ```
public protocol BackNavigation: BasePage {
    /// Navigates back to the previous page.
    ///
    /// - Returns: The previous page object of the specified type
    func navigateBack<T: BasePage>() -> T

    /// Checks whether back navigation is currently available.
    ///
    /// - Returns: `true` if the back button/action is available, `false` otherwise
    func canNavigateBack() -> Bool
}
