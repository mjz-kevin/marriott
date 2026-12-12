//
//  MobileKeyPluginOnityInitializationTests.swift
//  MarriottMobileKeyTests
//
//  Created by Bain Kennedy on 12/5/25.
//

import XCTest
@testable import MarriottMobileKey
import TRFramework

final class MobileKeyPluginOnityInitializationTests: XCTestCase {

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

    // MARK: - Initialization Tests

    func testInitializeSucceeds() async throws {
        // Given: Plugin is not initialized
        let isInitializedBefore = await plugin.isInitialized()
        XCTAssertFalse(isInitializedBefore, "Plugin should not be initialized before calling initialize()")

        // When: Initializing the plugin
        try await plugin.initialize()

        // Then: Plugin should be initialized and framework should be available
        let isInitializedAfter = await plugin.isInitialized()
        XCTAssertTrue(isInitializedAfter, "Plugin should be initialized after calling initialize()")

        // Verify TRFramework.shared() is not nil
        XCTAssertNotNil(TRFramework.shared(), "TRFramework.shared() should return non-nil after initialization")
    }

    func testDeviceIdentifierReturnsValidUUID() async throws {
        // Given: Plugin is initialized
        try await plugin.initialize()

        // When: Getting device identifier
        let deviceId = await plugin.deviceIdentifier

        // Then: Device identifier should be a valid non-empty string
        XCTAssertNotNil(deviceId, "Device identifier should not be nil after initialization")
        XCTAssertFalse(deviceId?.isEmpty ?? true, "Device identifier should not be empty")
    }

    func testDeviceIdentifierReturnsNilWhenNotInitialized() async {
        // Given: Plugin is not initialized

        // When: Getting device identifier
        let deviceId = await plugin.deviceIdentifier

        // Then: Device identifier should be nil
        XCTAssertNil(deviceId, "Device identifier should be nil before initialization")
    }

    func testDuplicateInitializeCallsAreSafe() async throws {
        // Given: Plugin is already initialized
        try await plugin.initialize()
        let firstDeviceId = await plugin.deviceIdentifier

        // When: Calling initialize again
        try await plugin.initialize()

        // Then: Should not throw and device identifier should remain the same
        let secondDeviceId = await plugin.deviceIdentifier
        XCTAssertEqual(firstDeviceId, secondDeviceId, "Device identifier should remain consistent after duplicate initialize calls")

        let isInitialized = await plugin.isInitialized()
        XCTAssertTrue(isInitialized, "Plugin should still be initialized")
    }

    func testShutdownClearsFrameworkReference() async throws {
        // Given: Plugin is initialized
        try await plugin.initialize()
        let deviceIdBefore = await plugin.deviceIdentifier
        XCTAssertNotNil(deviceIdBefore, "Device identifier should exist before shutdown")

        // When: Shutting down the plugin
        await plugin.shutdown()

        // Then: Plugin should no longer be initialized
        let isInitializedAfter = await plugin.isInitialized()
        XCTAssertFalse(isInitializedAfter, "Plugin should not be initialized after shutdown")

        // Device identifier should be nil after shutdown
        let deviceIdAfter = await plugin.deviceIdentifier
        XCTAssertNil(deviceIdAfter, "Device identifier should be nil after shutdown")
    }

    func testInitializeAfterShutdown() async throws {
        // Given: Plugin was initialized and then shut down
        try await plugin.initialize()
        await plugin.shutdown()

        // When: Initializing again
        try await plugin.initialize()

        // Then: Plugin should be initialized successfully
        let isInitialized = await plugin.isInitialized()
        XCTAssertTrue(isInitialized, "Plugin should be initialized after re-initialization")

        let deviceId = await plugin.deviceIdentifier
        XCTAssertNotNil(deviceId, "Device identifier should be available after re-initialization")
    }
}
