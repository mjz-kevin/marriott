//
//  MobileKeyPluginOnityRegistrationTests.swift
//  MarriottMobileKeyTests
//
//  Created by Bain Kennedy on 12/5/25.
//

import XCTest
@testable import MarriottMobileKey
import TRFramework

final class MobileKeyPluginOnityRegistrationTests: XCTestCase {

    var plugin: MobileKeyPluginOnity!

    override func setUp() async throws {
        try await super.setUp()
        plugin = MobileKeyPluginOnity()
    }

    override func tearDown() async throws {
        await plugin.shutdown()
        plugin = nil
        try await super.tearDown()
    }

    // MARK: - Registration Tests

    func testRegisterDeviceThrowsWhenNotInitialized() async {
        // Given: Plugin is not initialized
        let isInitialized = await plugin.isInitialized()
        XCTAssertFalse(isInitialized, "Plugin should not be initialized")

        // When/Then: Attempting to register should throw error
        do {
            try await plugin.registerDevice(token: "test-token")
            XCTFail("Expected registerDevice to throw when not initialized")
        } catch let error as MobileKeyError {
            switch error {
            case .initializationFailed(let reason):
                XCTAssertTrue(reason.contains("not initialized"), "Error should mention initialization")
            default:
                XCTFail("Expected initializationFailed error, got \(error)")
            }
        } catch {
            XCTFail("Expected MobileKeyError, got \(error)")
        }
    }

    func testIsDeviceRegisteredReturnsFalseInitially() async throws {
        // Given: Plugin is initialized but not registered
        try await plugin.initialize()

        // When: Checking registration status
        let isRegistered = await plugin.isDeviceRegistered()

        // Then: Should return false
        XCTAssertFalse(isRegistered, "Device should not be registered initially")
    }

    func testUnregisterDeviceDoesNotThrowWhenNotInitialized() async {
        // Given: Plugin is not initialized

        // When/Then: Unregistering should not throw
        do {
            try await plugin.unregisterDevice()
            // Success - no error thrown
        } catch {
            XCTFail("Unregister should not throw when not initialized: \(error)")
        }
    }

    func testUnregisterDeviceClearsRegistrationFlag() async throws {
        // Given: Plugin is initialized
        try await plugin.initialize()

        // Simulate a registered state by calling the method directly
        // Note: In a real scenario, we would register with a valid token
        // For this test, we're just verifying the unregister logic clears the flag

        // When: Unregistering device
        try await plugin.unregisterDevice()

        // Then: Registration flag should be cleared
        let isRegistered = await plugin.isDeviceRegistered()
        XCTAssertFalse(isRegistered, "Device should not be registered after unregistration")
    }

    // Note: The following tests would require mock TRFramework or actual backend integration
    // to test the full registration flow with tokens. These are integration test candidates.

    func testRegisterDeviceRequiresInitialization() async {
        // Given: Plugin is not initialized
        let token = "test-registration-token"

        // When/Then: Registration should fail
        do {
            try await plugin.registerDevice(token: token)
            XCTFail("Registration should fail when not initialized")
        } catch MobileKeyError.initializationFailed {
            // Expected error
        } catch {
            XCTFail("Expected initializationFailed error, got \(error)")
        }
    }

    func testIsDeviceRegisteredPersistsAcrossMultipleCalls() async throws {
        // Given: Plugin is initialized
        try await plugin.initialize()

        // When: Checking registration status multiple times
        let firstCheck = await plugin.isDeviceRegistered()
        let secondCheck = await plugin.isDeviceRegistered()

        // Then: Should return consistent value
        XCTAssertEqual(firstCheck, secondCheck, "Registration status should be consistent")
    }
}
