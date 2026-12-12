//
//  Page.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 2/28/25.
//

import XCTest

/// Core protocol for page object pattern implementation.
///
/// Defines the fundamental contract for all page objects in UI tests. Page objects
/// encapsulate the structure and behavior of app screens, providing a clean API
/// for test interactions.
///
/// Example:
/// ```swift
/// struct LoginPage: Page {
///     let app: XCUIApplication
///
///     func isShowing() throws -> Bool {
///         return app.buttons["loginButton"].exists
///     }
/// }
/// ```
@MainActor
public protocol Page {
    /// The XCUIApplication instance being tested
    var app: XCUIApplication { get }

    /// Determines whether this page is currently visible on screen.
    ///
    /// Implement this method to check for key UI elements that uniquely identify the page.
    ///
    /// - Returns: `true` if the page is showing, `false` otherwise
    /// - Throws: An error if page verification fails
    func isShowing() throws -> Bool
}

/// Provides fluent assertion methods for chainable test validation.
///
/// These default implementations allow page objects to perform assertions
/// in a readable, chainable style.
///
/// Example:
/// ```swift
/// loginPage
///     .assertIsShowing()
///     .assertTrue(email.isEnabled, "Email field should be enabled")
///     .assert(submitButton.label, equals: "Sign In")
/// ```
extension Page {
    // MARK: - Chainable (Fluent Interface) Assertions

    /// Asserts that the page is currently showing.
    ///
    /// - Returns: `self` for method chaining
    @discardableResult
    public func assertIsShowing() -> Self {
        XCTAssertTrue(try isShowing(), "\(type(of: self)) is not showing")
        return self
    }

    /// Asserts that two values are equal.
    ///
    /// - Parameters:
    ///   - actual: The actual value
    ///   - expected: The expected value
    ///   - message: Optional custom failure message
    /// - Returns: `self` for method chaining
    @discardableResult
    public func assert<T: Equatable>(_ actual: T, equals expected: T, _ message: String = "") -> Self {
        XCTAssertEqual(actual, expected, message.isEmpty ? "\(actual) is not matching \(expected)" : message)
        return self
    }

    /// Asserts that a condition is false.
    ///
    /// - Parameters:
    ///   - condition: The condition to evaluate
    ///   - message: Optional custom failure message
    /// - Returns: `self` for method chaining
    @discardableResult
    public func assertFalse(_ condition: Bool, _ message: String = "") -> Self {
        XCTAssertFalse(condition, message)
        return self
    }

    /// Asserts that a condition is true.
    ///
    /// - Parameters:
    ///   - condition: The condition to evaluate
    ///   - message: Optional custom failure message
    /// - Returns: `self` for method chaining
    @discardableResult
    public func assertTrue(_ condition: Bool, _ message: String = "") -> Self {
        XCTAssertTrue(condition, message)
        return self
    }

    /// Asserts that a value is not nil.
    ///
    /// - Parameters:
    ///   - value: The value to check
    ///   - message: Optional custom failure message
    /// - Returns: `self` for method chaining
    @discardableResult
    public func assertNotNil<T>(_ value: T?, _ message: String = "") -> Self {
        XCTAssertNotNil(value, message)
        return self
    }

    /// Asserts that a value is nil.
    ///
    /// - Parameters:
    ///   - value: The value to check
    ///   - message: Optional custom failure message
    /// - Returns: `self` for method chaining
    @discardableResult
    public func assertNil<T>(_ value: T?, _ message: String = "") -> Self {
        XCTAssertNil(value, message)
        return self
    }
}
