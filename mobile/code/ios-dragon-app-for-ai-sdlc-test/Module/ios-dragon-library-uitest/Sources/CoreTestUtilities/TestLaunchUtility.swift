//
//  TestLaunchUtility.swift
//  UITestUtilities
//
//  Created by Ryan Tan on 3/24/25.
//

import Foundation
import SwiftUI

/// Launch arguments for controlling app behavior during UI tests.
///
/// These arguments are passed from XCUITest to the app being tested, allowing
/// configuration of test-specific behavior like disabling animations or enabling mocks.
///
/// Example:
/// ```swift
/// let app = XCUIApplication()
/// app.launchArguments = [
///     LaunchArgument.disableAnimation.rawValue,
///     LaunchArgument.mockData.rawValue
/// ]
/// app.launch()
/// ```
public enum LaunchArgument: String {
    /// Enables mocked date functionality for time-based testing
    case enableMockedDate = "DATE_MOCKED"

    /// Disables animations for faster and more reliable test execution
    case disableAnimation = "DISABLE_ANIMATION"

    /// Resets app state (UserDefaults, etc.) on launch
    case resetApp = "RESET_APP_STATE"

    /// Enables mock data mode for network requests
    case mockData = "MOCK_DATA"

    /// Switches app locale to Chinese for localization testing
    case chineseLocale = "CHINESE"
    
    /// Checks if a specific launch argument is set.
    ///
    /// - Parameter launch: The launch argument to check
    /// - Returns: `true` if the argument is present, `false` otherwise
    public static func isSetFor(_ launch: LaunchArgument) -> Bool {
        return ProcessInfo.processInfo.arguments.contains(launch.rawValue)
    }

    /// Resets app state for UI tests by clearing UserDefaults.
    ///
    /// Call this method in your app delegate during testing to ensure a clean state.
    /// Only takes effect if the `resetApp` launch argument is set.
    ///
    /// Example:
    /// ```swift
    /// // In your AppDelegate or App struct
    /// LaunchArgument.setUpForUITests()
    /// ```
    public static func setUpForUITests() {
        if self.isSetFor(.resetApp) {
            if let bundleId = Bundle.main.bundleIdentifier {
                UserDefaults.standard.removePersistentDomain(forName: bundleId)
            }
        }
    }

    /// Returns the mock GraphQL server URL if mock data is enabled, otherwise returns the default URL.
    ///
    /// Use this in your app's network configuration to switch between real and mock servers.
    ///
    /// - Parameter defaultURL: The production or staging GraphQL server URL
    /// - Returns: The mock server URL if testing with mocks, otherwise the default URL
    public static func setUpMockGraphQL(defaultURL: String) -> String {
        if self.isSetFor(.mockData),
           let mockGraphQLServer = ProcessInfo.processInfo.environment[LaunchEnvironment.testGraphServer.rawValue] {
            return mockGraphQLServer
        }
        return defaultURL
    }

    /// Returns the mock REST server URL if mock data is enabled, otherwise returns the default URL.
    ///
    /// Use this in your app's network configuration to switch between real and mock servers.
    ///
    /// - Parameter defaultURL: The production or staging REST server URL
    /// - Returns: The mock server URL if testing with mocks, otherwise the default URL
    public static func setUpMockRest(defaultURL: String) -> String {
        if self.isSetFor(.mockData),
           let mockRestServer = ProcessInfo.processInfo.environment[LaunchEnvironment.testRestServer.rawValue] {
            return mockRestServer
        }
        return defaultURL
    }

    /// Configures the app to use Chinese localization if the Chinese locale argument is set.
    ///
    /// Call this early in your app's lifecycle (e.g., in AppDelegate) to support localization testing.
    public static func setChineseLocalization() {
        if ProcessInfo.processInfo.environment["XCTestConfigurationFilePath"] != nil {
            if self.isSetFor(.chineseLocale) {
                UserDefaults.standard.set(["zh-Hans"], forKey: "AppleLanguages")
                UserDefaults.standard.synchronize()
            }
        }
    }

    /// Disables UIView animations for faster and more reliable test execution.
    ///
    /// Call this method in your app delegate if the `disableAnimation` argument is set.
    ///
    /// Example:
    /// ```swift
    /// // In your AppDelegate or App struct
    /// LaunchArgument.disableAnimationForTests()
    /// ```
    @MainActor
    public static func disableAnimationForTests() {
        if self.isSetFor(.disableAnimation) {
            UIView.setAnimationsEnabled(false)
        }
    }
    
    private static func clearDocs() {
        guard let docURL = FileManager.default.urls(for: .documentDirectory,
                                                    in: .userDomainMask).first else { return }
        clearDirectory(at: docURL)
    }
    
    private static func clearAppSupport() {
        guard let appSupportURL = FileManager.default.urls(for: .applicationSupportDirectory,
                                                    in: .userDomainMask).first else { return }
        clearDirectory(at: appSupportURL)
    }
    
    private static func clearLibraryDirectory() {
        guard let libraryURL = FileManager.default.urls(for: .libraryDirectory,
                                                    in: .userDomainMask).first else { return }
        clearDirectory(at: libraryURL)
    }
    
    private static func clearCache() {
        guard let cachesURL = FileManager.default.urls(for: .cachesDirectory,
                                                    in: .userDomainMask).first else { return }
        clearDirectory(at: cachesURL)
    }
    
    private static func clearDirectory(at url: URL) {
        let fileManager = FileManager.default
        
        do {
            let contents = try fileManager.contentsOfDirectory(at: url, includingPropertiesForKeys: nil, options: [])
            for fileURL in contents {
                try fileManager.removeItem(at: fileURL)                
            }
        } catch {
            print("Failed to clear directory \(url): \(error)")
        }
    }
    
}

/// Environment variables for passing configuration from tests to the app.
///
/// These environment variables are set by the test suite and read by the app
/// to configure runtime behavior during testing.
///
/// Example:
/// ```swift
/// let app = XCUIApplication()
/// app.launchEnvironment = [
///     LaunchEnvironment.testGraphServer.rawValue: "http://localhost:8080/v1/graph/ci"
/// ]
/// ```
public enum LaunchEnvironment: String {
    /// The test environment to use (dev, staging, prod)
    case testEnvironment = "TEST_ENVIRONMENT"

    /// The app locale for localization testing
    case locale = "APP_LOCALE"

    /// The device type identifier
    case deviceType = "DEVICE_TYPE"

    /// The GraphQL mock server URL
    case testGraphServer = "GRAPHQL_START_SERVER"

    /// The REST mock server URL
    case testRestServer = "START_SERVER"
}

/// Test environment options for configuring the app's backend.
public enum TestEnvironment: String {
    /// Development environment
    case dev = "dev"

    /// Staging environment
    case staging = "staging"

    /// Production environment
    case production = "prod"
}

/// Localization options for testing different languages.
public enum Localization: String {
    /// Chinese (Simplified) localization
    case chinese

    /// English localization
    case english
}
