//
//  MobileKeyPluginOnityErrorTests.swift
//  MarriottMobileKeyTests
//
//  Created by Bain Kennedy on 12/5/25.
//

import XCTest
@testable import MarriottMobileKey
import TRFramework

final class MobileKeyPluginOnityErrorTests: XCTestCase {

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

    // MARK: - Error Translation Tests

    func testTranslateErrorForAlreadyAuthorized() async {
        // Given: TRFrameworkErrorAlreadyAuthorized error (0x18 = 24)
        let error = NSError(
            domain: kTRFrameworkErrorDomain,
            code: Int(TRFrameworkErrorAlreadyAuthorized.rawValue),
            userInfo: [NSLocalizedDescriptionKey: "Device already authorized"]
        )

        // When: Translating error
        let details = await plugin.translateError(error)

        // Then: Should map to correct message with canRetry = false
        XCTAssertEqual(details.vendorErrorCode, Int(TRFrameworkErrorAlreadyAuthorized.rawValue))
        XCTAssertTrue(details.suggestedUserMessage.contains("already registered"))
        XCTAssertFalse(details.canRetry, "Already authorized error should not be retryable")
    }

    func testTranslateErrorForAuthorizationInvalidated() async {
        // Given: TRFrameworkErrorAuthorizationInvalidated error (0x19 = 25)
        let error = NSError(
            domain: kTRFrameworkErrorDomain,
            code: Int(TRFrameworkErrorAuthorizationInvalidated.rawValue),
            userInfo: [NSLocalizedDescriptionKey: "Authorization invalidated"]
        )

        // When: Translating error
        let details = await plugin.translateError(error)

        // Then: Should map to correct message with canRetry = false
        XCTAssertEqual(details.vendorErrorCode, Int(TRFrameworkErrorAuthorizationInvalidated.rawValue))
        XCTAssertTrue(details.suggestedUserMessage.contains("invalidated"))
        XCTAssertFalse(details.canRetry, "Authorization invalidated error should not be retryable")
    }

    func testTranslateErrorForSyncActive() async {
        // Given: TRFrameworkErrorSyncActive error (0x07)
        let error = NSError(
            domain: kTRFrameworkErrorDomain,
            code: Int(TRFrameworkErrorSyncActive.rawValue),
            userInfo: [NSLocalizedDescriptionKey: "Sync active"]
        )

        // When: Translating error
        let details = await plugin.translateError(error)

        // Then: Should map to correct message with canRetry = true
        XCTAssertEqual(details.vendorErrorCode, Int(TRFrameworkErrorSyncActive.rawValue))
        XCTAssertTrue(details.suggestedUserMessage.contains("sync"))
        XCTAssertTrue(details.canRetry, "Sync active error should be retryable")
    }

    func testTranslateErrorForServerTimeout() async {
        // Given: TRFrameworkErrorServerTimeout error
        let error = NSError(
            domain: kTRFrameworkErrorDomain,
            code: Int(TRFrameworkErrorServerTimeout.rawValue),
            userInfo: [NSLocalizedDescriptionKey: "Server timeout"]
        )

        // When: Translating error
        let details = await plugin.translateError(error)

        // Then: Should map to correct message with canRetry = true
        XCTAssertEqual(details.vendorErrorCode, Int(TRFrameworkErrorServerTimeout.rawValue))
        XCTAssertTrue(details.suggestedUserMessage.contains("timeout"))
        XCTAssertTrue(details.canRetry, "Server timeout should be retryable")
    }

    func testTranslateErrorForBluetoothErrors() async {
        // Given: Bluetooth not available errors
        let bleOffError = NSError(
            domain: kTRFrameworkErrorDomain,
            code: Int(TRFrameworkErrorBTLEOff.rawValue),
            userInfo: [NSLocalizedDescriptionKey: "Bluetooth off"]
        )

        // When: Translating error
        let details = await plugin.translateError(bleOffError)

        // Then: Should map to correct message with canRetry = false
        XCTAssertEqual(details.vendorErrorCode, Int(TRFrameworkErrorBTLEOff.rawValue))
        XCTAssertTrue(details.suggestedUserMessage.contains("Bluetooth"))
        XCTAssertFalse(details.canRetry, "Bluetooth off should not be automatically retryable")
    }

    func testTranslateErrorIncludesVendorDetails() async {
        // Given: Any TRFramework error with description
        let vendorDescription = "Test vendor error description"
        let error = NSError(
            domain: kTRFrameworkErrorDomain,
            code: Int(TRFrameworkErrorSyncFailure.rawValue),
            userInfo: [NSLocalizedDescriptionKey: vendorDescription]
        )

        // When: Translating error
        let details = await plugin.translateError(error)

        // Then: Should include vendor error code and description
        XCTAssertEqual(details.vendorErrorCode, Int(TRFrameworkErrorSyncFailure.rawValue))
        XCTAssertEqual(details.vendorErrorDescription, vendorDescription)
        XCTAssertFalse(details.suggestedUserMessage.isEmpty)
    }

    func testTranslateErrorForUnknownError() async {
        // Given: Unknown error code (very high number unlikely to be mapped)
        let error = NSError(
            domain: kTRFrameworkErrorDomain,
            code: 99999,
            userInfo: [NSLocalizedDescriptionKey: "Unknown error"]
        )

        // When: Translating error
        let details = await plugin.translateError(error)

        // Then: Should return generic message
        XCTAssertEqual(details.vendorErrorCode, 99999)
        XCTAssertTrue(details.suggestedUserMessage.contains("unknown") || details.suggestedUserMessage.contains("error"))
        XCTAssertTrue(details.canRetry, "Unknown errors default to retryable")
    }

    func testTranslateErrorForNonTRFrameworkError() async {
        // Given: Error from different domain
        let error = NSError(
            domain: "com.test.error",
            code: 123,
            userInfo: [NSLocalizedDescriptionKey: "Custom error"]
        )

        // When: Translating error
        let details = await plugin.translateError(error)

        // Then: Should return generic Onity error message
        XCTAssertEqual(details.vendorErrorCode, 123)
        XCTAssertTrue(details.suggestedUserMessage.contains("Onity"))
        XCTAssertTrue(details.canRetry, "Non-TRFramework errors default to retryable")
    }
}
