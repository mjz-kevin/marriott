//
//  WebView.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 8/16/25.
//

import XCTest

/// Protocol for pages that contain or display web views.
///
/// Implement this protocol on page objects that need to interact with and verify web content.
///
/// Example:
/// ```swift
/// struct TermsOfServicePage: WebViewPage {
///     enum Elements: String, ElementMappable {
///         case closeButton = "webview.close"
///         // ...
///         var elementType: XCUIElement.ElementType { .button }
///     }
///
///     typealias PageElements = Elements
///     let app: XCUIApplication
///
///     func dismissWebView() -> Self {
///         app.buttons[Elements.closeButton.rawValue].tap()
///         return self
///     }
///
///     func verifyTermsURL() -> Self {
///         verifyWebViewURL("https://marriott.com/terms")
///     }
/// }
/// ```
public protocol WebViewPage: BasePage {
    /// Dismisses the web view.
    ///
    /// - Returns: `self` for method chaining
    @discardableResult
    func dismissWebView() -> Self
}

/// Provides default web view verification methods.
@MainActor
extension WebViewPage {
    /// Verifies that a web view is displaying a specific URL.
    ///
    /// Waits for the web view to appear and checks that an element with the URL identifier exists.
    ///
    /// Example:
    /// ```swift
    /// termsPage.verifyWebViewURL("https://marriott.com/terms")
    /// ```
    ///
    /// - Parameter url: The URL string to verify
    /// - Returns: `self` for method chaining
    @discardableResult
    public func verifyWebViewURL(_ url: String) -> Self {
        assertTrue(app.webViews.firstMatch.waitForState(.exists, timeout: 5))
        assertTrue(app.descendant(withType: .other, id: url).exists)
        return self
    }
}
