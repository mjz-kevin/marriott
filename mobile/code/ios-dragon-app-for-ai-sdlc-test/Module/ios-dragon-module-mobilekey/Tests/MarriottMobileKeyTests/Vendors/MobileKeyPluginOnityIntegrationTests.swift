//
//  MobileKeyPluginOnityIntegrationTests.swift
//  MarriottMobileKeyTests
//
//  Created by Bain Kennedy on 12/5/25.
//

import XCTest
@testable import MarriottMobileKey
import TRFramework

final class MobileKeyPluginOnityIntegrationTests: XCTestCase {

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

    // MARK: - End-to-End Integration Tests

    func testCompleteInitializationFlow() async throws {
        // Given: Fresh plugin instance

        // When: Performing complete initialization
        try await plugin.initialize()

        // Then: Plugin should be fully initialized
        let isInitialized = await plugin.isInitialized()
        XCTAssertTrue(isInitialized, "Plugin should be initialized")

        let deviceId = await plugin.deviceIdentifier
        XCTAssertNotNil(deviceId, "Device ID should be available")
        XCTAssertFalse(deviceId?.isEmpty ?? true, "Device ID should not be empty")

        let isRegistered = await plugin.isDeviceRegistered()
        XCTAssertFalse(isRegistered, "Should not be registered yet")

        // Verify framework is accessible
        XCTAssertNotNil(TRFramework.shared(), "TRFramework should be initialized")
    }

    func testInitializeShutdownReinitializeCycle() async throws {
        // Given: Plugin goes through complete lifecycle

        // When: Initialize
        try await plugin.initialize()
        let deviceIdFirst = await plugin.deviceIdentifier
        XCTAssertNotNil(deviceIdFirst)

        // Then: Shutdown
        await plugin.shutdown()
        let isInitializedAfterShutdown = await plugin.isInitialized()
        XCTAssertFalse(isInitializedAfterShutdown)

        // And: Reinitialize
        try await plugin.initialize()
        let deviceIdSecond = await plugin.deviceIdentifier
        XCTAssertNotNil(deviceIdSecond)

        // Device IDs should be consistent
        XCTAssertEqual(deviceIdFirst, deviceIdSecond, "Device ID should remain consistent across initialization cycles")
    }

    func testRegistrationStateTransitions() async throws {
        // Given: Initialized plugin
        try await plugin.initialize()

        // When: Checking initial state
        let initialRegistrationState = await plugin.isDeviceRegistered()
        XCTAssertFalse(initialRegistrationState, "Should start unregistered")

        // Note: Actual registration with token would happen here in a full integration test
        // For now, we test the state management

        // When: Unregistering (even though not registered)
        try await plugin.unregisterDevice()

        // Then: Should still be unregistered
        let afterUnregister = await plugin.isDeviceRegistered()
        XCTAssertFalse(afterUnregister, "Should remain unregistered")
    }

    func testDeviceIdentifierConsistencyAcrossOperations() async throws {
        // Given: Initialized plugin
        try await plugin.initialize()

        // When: Getting device identifier multiple times
        let id1 = await plugin.deviceIdentifier
        let id2 = await plugin.deviceIdentifier
        let id3 = await plugin.deviceIdentifier

        // Then: Should be consistent
        XCTAssertEqual(id1, id2, "Device ID should be consistent")
        XCTAssertEqual(id2, id3, "Device ID should be consistent")
    }

    func testConcurrentInitializationCallsAreSafe() async throws {
        // Given: Multiple concurrent initialization attempts

        // When: Calling initialize concurrently
        await withTaskGroup(of: Void.self) { group in
            for _ in 0..<5 {
                guard let plugin = self.plugin else { continue }
                
                group.addTask {
                    do {
                        try await plugin.initialize()
                    } catch {
                        XCTFail("Initialize should not throw on concurrent calls: \(error)")
                    }
                }
            }
        }

        // Then: Plugin should be initialized successfully
        let isInitialized = await plugin.isInitialized()
        XCTAssertTrue(isInitialized, "Plugin should be initialized after concurrent calls")

        let deviceId = await plugin.deviceIdentifier
        XCTAssertNotNil(deviceId, "Device ID should be available after concurrent initialization")
    }

    func testUnregisterWithoutInitializationDoesNotCrash() async {
        // Given: Plugin is not initialized

        // When/Then: Unregistering should not crash
        do {
            try await plugin.unregisterDevice()
            // Success - no crash
        } catch {
            // Error is acceptable, but should not crash
            print("Unregister without initialization threw: \(error)")
        }
    }

    func testShutdownClearsAllState() async throws {
        // Given: Initialized plugin
        try await plugin.initialize()

        let beforeShutdown = await plugin.isInitialized()
        XCTAssertTrue(beforeShutdown)

        // When: Shutting down
        await plugin.shutdown()

        // Then: All state should be cleared
        let isInitialized = await plugin.isInitialized()
        XCTAssertFalse(isInitialized, "Should not be initialized after shutdown")

        let deviceId = await plugin.deviceIdentifier
        XCTAssertNil(deviceId, "Device ID should be nil after shutdown")

        let isRegistered = await plugin.isDeviceRegistered()
        XCTAssertFalse(isRegistered, "Should not be registered after shutdown")
    }

    func testCapabilitiesAreAvailableWithoutInitialization() async {
        // Given: Plugin not initialized

        // When: Getting capabilities
        let capabilities = await plugin.capabilities()

        // Then: Should return valid capabilities
        XCTAssertTrue(capabilities.supportsProximityUnlock, "Should support proximity unlock")
        XCTAssertFalse(capabilities.supportsSeamlessUnlock, "Should not support seamless unlock")
        XCTAssertTrue(capabilities.supportsBLEBeacons, "Should support BLE beacons")
        XCTAssertTrue(capabilities.requiresNetworkForUnlock, "Should require network for unlock")
    }

    func testVendorIdIsConsistent() async {
        // Given: Plugin instance

        // When: Getting vendor ID
        let vendorId = await plugin.vendorId

        // Then: Should be "Onity"
        XCTAssertEqual(vendorId, "Onity", "Vendor ID should be 'Onity'")
    }

    func testErrorTranslationDoesNotRequireInitialization() async {
        // Given: Plugin not initialized
        let error = NSError(
            domain: kTRFrameworkErrorDomain,
            code: Int(TRFrameworkErrorSyncActive.rawValue),
            userInfo: [NSLocalizedDescriptionKey: "Test error"]
        )

        // When: Translating error
        let details = await plugin.translateError(error)

        // Then: Should successfully translate
        XCTAssertEqual(details.vendorErrorCode, Int(TRFrameworkErrorSyncActive.rawValue))
        XCTAssertFalse(details.suggestedUserMessage.isEmpty)
    }
}
