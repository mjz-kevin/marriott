//
//  BaseLoginPageObject.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 9/5/25.
//

import XCTest

/// Base page object for login/sign-in screens.
///
/// Provides common login functionality with predefined element identifiers.
/// Subclass this for your specific login implementation.
///
/// Standard element identifiers expected:
/// - `userNameField`: Text field for email/username
/// - `passwordField`: Secure text field for password
/// - `signInButton`: Button to submit login
/// - `forgotPasswordButton`: Optional forgot password link
/// - `passwordVisibilityButton`: Optional show/hide password button
///
/// Example:
/// ```swift
/// class LoginPage: BaseLoginPageObject {
///     override func isShowing() throws -> Bool {
///         return signInButton.exists
///     }
///
///     func loginAsGoldEliteMember() -> HomePage {
///         loginWith(
///             emailMember: TestUsers.goldElite.email,
///             password: TestUsers.goldElite.password
///         )
///         return HomePage(app: app)
///     }
/// }
/// ```
open class BaseLoginPageObject: PageObject {
    // MARK: - Page Elements

    /// Username or email text field
    private var userNameField: XCUIElement { return app.descendant(withType: .textField, id: "userNameField") }

    /// Password secure text field
    private var passwordField: XCUIElement { return app.descendant(withType: .secureTextField, id: "passwordField") }

    /// Forgot password button/link
    private var forgotPasswordButton: XCUIElement { return app.descendant(withType: .button, id: "forgotPasswordButton") }

    /// Password visibility toggle button
    private var passwordVisibilityButton: XCUIElement { return app.descendant(withType: .button, id: "passwordField") }

    /// Sign in submit button
    private var signInButton: XCUIElement { return app.descendant(withType: .button, id: "signInButton") }

    /// Close modal button (if login is in a modal)
    private var closeModalButton: XCUIElement { return app.elements(withType: .button, id: "xmark", label: "Close") }

    // MARK: - Actions

    /// Performs login with the specified credentials.
    ///
    /// Enters the email/username and password, then taps the sign-in button.
    ///
    /// Example:
    /// ```swift
    /// let loginPage = LoginPage(app: app)
    /// loginPage.loginWith(
    ///     emailMember: "user@marriott.com",
    ///     password: "secretPassword"
    /// )
    /// ```
    ///
    /// - Parameters:
    ///   - emailMember: The email address or member number
    ///   - password: The account password
    /// - Returns: `self` for method chaining
    @discardableResult
    public func loginWith(emailMember: String, password: String) -> Self {
        userNameField.enterText(emailMember)
        passwordField.enterText(password)
        signInButton.tap()
        return self
    }
}
