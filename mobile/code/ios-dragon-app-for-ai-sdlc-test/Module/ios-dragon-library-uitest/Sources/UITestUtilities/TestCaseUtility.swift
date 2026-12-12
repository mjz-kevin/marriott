//
//  TestCaseUtility.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 2/28/25.
//

import CoreTestUtilities
import XCTest

/// Base test case class with common setup, teardown, and utilities.
///
/// Provides:
/// - Automatic app launch with configurable arguments and environment
/// - Screenshot capture on test failure
/// - Launch configuration management
/// - Bug tracking utilities
/// - System alert handling
///
/// Subclass this for your UI test cases to inherit standard test lifecycle behavior.
///
/// Example:
/// ```swift
/// class LoginTests: TestCase {
///     override func setUpWithError() async throws {
///         try await super.setUpWithError()
///         // Additional setup
///     }
///
///     func testLoginWithGoldEliteMember() throws {
///         let loginPage = LoginPage(app: app)
///         loginPage
///             .assertIsShowing()
///             .loginWith(
///                 emailMember: TestUsers.goldElite.email,
///                 password: TestUsers.goldElite.password
///             )
///
///         let homePage = HomePage(app: app)
///         try homePage.assertIsShowing()
///     }
/// }
/// ```
@MainActor
open class TestCase: XCTestCase {

    /// The XCUIApplication instance for the app under test
    public var app = XCUIApplication()

    /// Sets up the test with default launch configuration.
    ///
    /// Default configuration:
    /// - English locale
    /// - Continues after failure disabled
    /// - App launched with standard arguments
    ///
    /// Override to customize setup for specific test classes.
    open func setUpWithError() async throws {
        try super.setUpWithError()
        setLaunchConfiguration(envVariable: [.locale: "en_US"])
        continueAfterFailure = false
        app.launch()
    }

    /// Tears down the test and captures screenshot on failure.
    ///
    /// Automatically takes a screenshot if any test failures occurred,
    /// making debugging easier.
    open func tearDownWithError() async throws {
        if testRun?.totalFailureCount ?? 0 >= 1 {
            takeScreenshot(name: "Failed test")
        }
        try super.tearDownWithError()
    }
}

// MARK: - Bug Tracking Utilities

/// Provides utilities for tracking known bugs and flaky tests.
extension TestCase {

    /// Marks a test section as containing a known bug.
    ///
    /// Uses `XCTExpectFailure` to document known issues while allowing the test
    /// to continue. Useful for tracking bugs that are being fixed or are acceptable
    /// for now.
    ///
    /// Example:
    /// ```swift
    /// func testBookingFlow() {
    ///     // Normal test steps...
    ///
    ///     foundBug("JIRA-1234", "Price calculation rounds incorrectly") {
    ///         XCTAssertEqual(priceLabel.label, "$99.99")
    ///     }
    ///
    ///     // Continue with rest of test...
    /// }
    /// ```
    ///
    /// - Parameters:
    ///   - bugId: The bug tracking ID (e.g., JIRA ticket number)
    ///   - description: Brief description of the known issue
    ///   - action: The test assertions that are expected to fail
    public func foundBug(
        _ bugId: String,
        _ description: String,
        _ action: () throws -> Void
    ) {
        let message = "Issue Found \(bugId): \(description)"
        XCTExpectFailure(message) {
            try? action()
        }
    }

    /// Skips a test that is known to be flaky.
    ///
    /// Throws `XCTSkip` to skip the test with a documented reason. Use this for
    /// tests that intermittently fail due to timing issues or environment factors.
    ///
    /// Example:
    /// ```swift
    /// func testFlakyAnimation() throws {
    ///     try skipFlakyTest(
    ///         "Animation timing causes intermittent failures",
    ///         ticket: "JIRA-5678"
    ///     )
    /// }
    /// ```
    ///
    /// - Parameters:
    ///   - reason: Explanation for why the test is being skipped
    ///   - ticket: Optional bug tracking ticket reference
    /// - Throws: `XCTSkip` with the formatted message
    public func skipFlakyTest(_ reason: String, ticket: String? = nil) throws {
        let message = ticket.map { "\(reason) - \($0)"} ?? reason
        throw XCTSkip(message)
    }
}

// MARK: - Launch Configuration Management

/// Provides methods for configuring app launch arguments and environment variables.
extension TestCase {

    // MARK: Launch Arguments

    /// Adds a single launch argument to the app.
    ///
    /// Example:
    /// ```swift
    /// addLaunchArgument(.disableAnimation)
    /// addLaunchArgument(.mockData)
    /// ```
    ///
    /// - Parameter argument: The launch argument to add
    public func addLaunchArgument(_ argument: LaunchArgument) {
        var currentArgs = app.launchArguments
        currentArgs.append(argument.rawValue)
        app.launchArguments = currentArgs
    }

    /// Removes a specific launch argument from the app.
    ///
    /// - Parameter argument: The launch argument to remove
    public func removeArgument(_ argument: LaunchArgument) {
        let app = XCUIApplication()
        var currentArgs = app.launchArguments
        currentArgs.removeAll { $0 == argument.rawValue }
        app.launchArguments = currentArgs
    }

    // MARK: Environment Variables

    /// Sets an environment variable for the app.
    ///
    /// Example:
    /// ```swift
    /// setEnvironment(key: .testGraphServer, value: "http://localhost:8080/v1/graph/ci")
    /// ```
    ///
    /// - Parameters:
    ///   - key: The environment variable key
    ///   - value: The environment variable value
    public func setEnvironment(key: LaunchEnvironment, value: String) {
        var env = app.launchEnvironment
        env[key.rawValue] = value
        app.launchEnvironment = env
    }

    /// Removes an environment variable from the app.
    ///
    /// - Parameter key: The environment variable key to remove
    public func removeEnvironment(key: LaunchEnvironment) {
        var env = app.launchEnvironment
        env.removeValue(forKey: key.rawValue)
        app.launchEnvironment = env
    }

    // MARK: Complete Launch Configuration

    /// Configures the app with launch arguments, environment variables, and locale.
    ///
    /// Default arguments include:
    /// - `.resetApp`: Clears app state
    /// - `.enableMockedDate`: Enables date mocking
    /// - `.disableAnimation`: Disables animations for faster tests
    /// - `.mockData`: Enables mock data mode
    /// - `.chineseLocale`: Sets Chinese locale
    ///
    /// Example:
    /// ```swift
    /// // Use defaults with custom environment
    /// setLaunchConfiguration(envVariable: [.locale: "en_US"])
    ///
    /// // Custom arguments for specific test
    /// setLaunchConfiguration(
    ///     arguments: [.disableAnimation, .mockData],
    ///     envVariable: [
    ///         .testGraphServer: mockServer.graphqlURL?.absoluteString ?? ""
    ///     ],
    ///     locale: .english
    /// )
    /// ```
    ///
    /// - Parameters:
    ///   - arguments: Launch arguments to set. Defaults to standard test arguments.
    ///   - envVariable: Dictionary of environment variables to set
    ///   - locale: The app locale. Default is `.chinese`.
    public func setLaunchConfiguration(
        arguments: [LaunchArgument] = [
            .resetApp, .enableMockedDate, .disableAnimation, .mockData,
            .chineseLocale,
        ],
        envVariable: [LaunchEnvironment: String],
        locale: Localization = .chinese
    ) {
        /// Launch arguments
        var args = arguments.map { $0.rawValue }
        let currentArgs = app.launchArguments
        if !currentArgs.isEmpty {
            args.append(contentsOf: currentArgs)
        }
        app.launchArguments = args

        /// Environments
        var env = app.launchEnvironment
        envVariable.forEach { key, value in
            env[key.rawValue] = value
        }
        app.launchEnvironment = env

        /// Locale
        switch locale {
        case .chinese:
            app.launchArguments += [
                "-AppleLanguages", "(zh_Hans)", "-AppleLocale", "zh_CN",
            ]
            return
        case .english:
            app.launchArguments += [
                "-AppleLanguages", "(en)", "-AppleLocale", "en_EN",
            ]
            return
        }
    }

}

// MARK: - Test Case Utilities

/// Provides screenshot capture and system alert management utilities.
extension TestCase {

    /// Captures a screenshot and attaches it to the test results.
    ///
    /// The screenshot is saved with "keep always" lifetime, making it available
    /// in test reports for debugging.
    ///
    /// Example:
    /// ```swift
    /// func testComplexFlow() {
    ///     // ... test steps ...
    ///     takeScreenshot(name: "Before submitting form")
    ///     submitButton.tap()
    ///     takeScreenshot(name: "After form submission")
    /// }
    /// ```
    ///
    /// - Parameter name: Descriptive name for the screenshot
    func takeScreenshot(name: String) {
        let screenshot = XCUIScreen.main.screenshot()
        let attachment = XCTAttachment(screenshot: screenshot)
        attachment.name = name
        attachment.lifetime = .keepAlways
        add(attachment)
    }

    /// Handles system permission alerts (location, notifications, etc.).
    ///
    /// Waits for the SpringBoard system alert to appear and either accepts
    /// or denies the permission request.
    ///
    /// Example:
    /// ```swift
    /// func testLocationFeature() {
    ///     // Trigger location permission request
    ///     app.buttons["useMyLocation"].tap()
    ///
    ///     // Accept the permission
    ///     manageSystemAlert(accept: true)
    ///
    ///     // Continue with test...
    /// }
    /// ```
    ///
    /// - Parameter accept: If `true`, taps "Allow". If `false`, taps "Don't Allow". Default is `true`.
    func manageSystemAlert(accept: Bool = true) {
        let alert = XCUIApplication(bundleIdentifier: "com.apple.springboard")
            .alerts.firstMatch
        if alert.waitForHittable() {
            if accept {
                alert.buttons["Allow"].forceTap()
            } else {
                alert.buttons["Don't Allow"].forceTap()
            }
        }
    }
}
