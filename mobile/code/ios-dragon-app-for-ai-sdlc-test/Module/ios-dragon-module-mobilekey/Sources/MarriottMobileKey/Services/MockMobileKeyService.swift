import Foundation

/// Mock implementation of MobileKeyService for SwiftUI previews and testing
/// Provides stub implementations that return mock data without requiring network calls
@MainActor
public class MockMobileKeyService: MobileKeyService {

    

    // MARK: - Configuration

    /// Whether mock operations should succeed or fail
    public var shouldSucceed: Bool

    /// Mock token to return
    public var mockToken: String

    /// Mock vendor name
    public var mockVendorName: String

    // MARK: - Initialization

    public init(
        shouldSucceed: Bool = true,
        mockToken: String = "mock-token-12345",
        mockVendorName: String = "Mock Vendor"
    ) {
        self.shouldSucceed = shouldSucceed
        self.mockToken = mockToken
        self.mockVendorName = mockVendorName
    }

    // MARK: - MobileKeyService Protocol

    public func fetchRegistrationToken(
        deviceId: String,
        vendorId: String,
        propertyCode: String
    ) async throws -> DeviceRegistrationTokenResult {
        guard shouldSucceed else {
            throw MobileKeyServiceError.serviceNotAvailable
        }

        // Return mock token result
        return DeviceRegistrationTokenResult(
            token: mockToken,
            vendorName: mockVendorName,
            issuedAt: Date(),
            expiresAt: Date().addingTimeInterval(86400 * 7) // 7 days from now
        )
    }

    public func confirmDeviceRegistration(confirmationNumber: String, propertyCode: String, arrivalDate: Date, deviceId: String, vendorId: String, vendorSdkVersion: String, customerId: String, isDeviceRegistered: Bool, registrationStatus: String) async throws -> Bool {
        guard shouldSucceed else {
            throw MobileKeyServiceError.serviceNotAvailable
        }

        // Mock successful confirmation
        return true
    }
    
    public func createDigitalKey(confirmationNumber: String, propertyCode: String, arrivalDate: Date, deviceId: String, vendorId: String, vendorSdkVersion: String, termsAccepted: Bool) async throws {
        guard shouldSucceed else {
            throw MobileKeyServiceError.serviceNotAvailable
        }
        
    }
    
    
    public func confirmDeviceRegistration(
        confirmationNumber: String,
        propertyCode: String,
        deviceId: String,
        vendorId: String,
        customerId: String,
        isDeviceRegistered: Bool,
        registrationStatus: String,
        registrationStatusCode: String?,
        registrationStatusMessage: String?,
        registeredAt: Date?,
        duration: Int?,
        token: String?,
        orderId: String?
    ) async throws -> Bool {
        guard shouldSucceed else {
            throw MobileKeyServiceError.serviceNotAvailable
        }

        // Mock successful confirmation
        return true
    }

    public func createDigitalKey(
        confirmationNumber: String,
        propertyCode: String,
        arrivalDate: Date,
        deviceId: String,
        vendorId: String,
        customerId: String,
        termsAccepted: Bool,
        orderId: String?
    ) async throws {
        guard shouldSucceed else {
            throw MobileKeyServiceError.serviceNotAvailable
        }

        // Mock success - no return value needed
    }

    public func updateDigitalKeyDownload(
        confirmationNumber: String,
        propertyCode: String,
        deviceId: String,
        vendorId: String,
        customerId: String,
        downloadType: String,
        transactionId: String,
        issuedAt: Date?,
        expiresAt: Date?,
        orderId: String?
    ) async throws {
        guard shouldSucceed else {
            throw MobileKeyServiceError.serviceNotAvailable
        }

        // Mock success - no return value needed
    }

    public func updateDigitalKeyUsed(
        confirmationNumber: String,
        propertyCode: String,
        deviceId: String,
        vendorId: String,
        customerId: String,
        transactionId: String,
        issuedAt: Date?,
        expiresAt: Date?,
        lockId: String?,
        orderId: String?
    ) async throws {
        guard shouldSucceed else {
            throw MobileKeyServiceError.serviceNotAvailable
        }

        // Mock success - no return value needed
    }
}

// MARK: - Convenience Initializers

extension MockMobileKeyService {
    /// Create a mock service that always succeeds
    public static var successful: MockMobileKeyService {
        MockMobileKeyService(shouldSucceed: true)
    }

    /// Create a mock service that always fails
    public static var failing: MockMobileKeyService {
        MockMobileKeyService(shouldSucceed: false)
    }
}

// MARK: - MobileKeyEnvironment Extension for Previews

extension MobileKeyEnvironment {
    /// Create a mock environment for SwiftUI previews
    /// Uses MockMobileKeyService with default settings
    public static func mock(
        isBluetoothEnabled: Bool = true,
        bluetoothAuthorized: Bool = true,
        hasPasscode: Bool = true,
        has2FA: Bool = false
    ) -> MobileKeyEnvironment {
        let mockService = MockMobileKeyService.successful
        let environment = MobileKeyEnvironment(mobileKeyService: mockService, isTestMode: true)

        // Set mock system state (test mode disables real system checks)
        environment.isBluetoothEnabled = isBluetoothEnabled
        environment.bluetoothAuthorizationState = bluetoothAuthorized ? .allowedAlways : .notDetermined
        environment.isPasscodeEnabled = hasPasscode
        environment.isTwoFactorAuthEnabled = has2FA

        return environment
    }

    /// Create a mock environment with custom service for testing
    public static func mock(
        service: MobileKeyService,
        isBluetoothEnabled: Bool = true,
        bluetoothAuthorized: Bool = true,
        hasPasscode: Bool = true,
        has2FA: Bool = false
    ) -> MobileKeyEnvironment {
        let environment = MobileKeyEnvironment(mobileKeyService: service, isTestMode: true)

        // Set mock system state (test mode disables real system checks)
        environment.isBluetoothEnabled = isBluetoothEnabled
        environment.bluetoothAuthorizationState = bluetoothAuthorized ? .allowedAlways : .notDetermined
        environment.isPasscodeEnabled = hasPasscode
        environment.isTwoFactorAuthEnabled = has2FA

        return environment
    }
}
