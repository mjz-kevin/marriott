import Apollo
import ApolloAPI
import Foundation
import UXL

/// Protocol for Mobile Key service operations
@MainActor
public protocol MobileKeyService: Sendable {
    /// Fetch registration token for a specific vendor and property
    func fetchRegistrationToken(
        deviceId: String,
        vendorId: String,
        propertyCode: String
    ) async throws -> DeviceRegistrationTokenResult

    /// Confirm device registration status with the backend after vendor registration completes
    func confirmDeviceRegistration(
        confirmationNumber: String,
        propertyCode: String,
        arrivalDate: Date,
        deviceId: String,
        vendorId: String,
        vendorSdkVersion: String,
        customerId: String,
        isDeviceRegistered: Bool,
        registrationStatus: String
    ) async throws -> Bool

    // TODO: These mutations require complex nested input structures with device details, app info, etc.
    // Plugins should call these methods with full context when events occur.
    // For now, implementations are stubbed to define the interface.

    /// Create/initiate a digital key for a guest during their stay
    func createDigitalKey(
        confirmationNumber: String,
        propertyCode: String,
        arrivalDate: Date,
        deviceId: String,
        vendorId: String,
        vendorSdkVersion: String,
        termsAccepted: Bool
    ) async throws

    /// Update digital key download event (when key is synced/downloaded)
    /// TODO: Complete implementation with full nested input structures
    func updateDigitalKeyDownload(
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
    ) async throws

    /// Update digital key usage event (when key is used to unlock a door)
    /// TODO: Complete implementation with full nested input structures
    func updateDigitalKeyUsed(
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
    ) async throws
}

/// Result from token fetch operation
public struct DeviceRegistrationTokenResult: Sendable {
    public let token: String
    public let vendorName: String
    public let issuedAt: Date?
    public let expiresAt: Date?

    public init(token: String, vendorName: String, issuedAt: Date?, expiresAt: Date?) {
        self.token = token
        self.vendorName = vendorName
        self.issuedAt = issuedAt
        self.expiresAt = expiresAt
    }
}

/// Error types for Mobile Key service operations
public enum MobileKeyServiceError: Error, LocalizedError {
    case noData
    case noVendorToken
    case missingToken
    case vendorError(code: String, httpStatus: Int?)
    case graphQLErrors(codes: String)
    case unknownResponse
    case serviceNotAvailable

    public var errorDescription: String? {
        switch self {
        case .noData:
            return "No data received from server"
        case .noVendorToken:
            return "No vendor registration token found in response"
        case .missingToken:
            return "Token value is missing"
        case .vendorError(let code, let httpStatus):
            if let status = httpStatus {
                return "Vendor error: \(code) (HTTP \(status))"
            }
            return "Vendor error: \(code)"
        case .graphQLErrors(let codes):
            return "GraphQL errors: \(codes)"
        case .unknownResponse:
            return "Unknown response format"
        case .serviceNotAvailable:
            return "Mobile Key service is not available"
        }
    }
}

// MARK: - UXL Implementation

/// UXL/GraphQL implementation of MobileKeyService
@MainActor
public class UXLMobileKeyService: MobileKeyService {
    private let fetcher: FetcherAsync

    public init(fetcher: FetcherAsync) {
        self.fetcher = fetcher
    }

    /// Fetch registration token using GraphQL
    public func fetchRegistrationToken(
        deviceId: String,
        vendorId: String,
        propertyCode: String
    ) async throws -> DeviceRegistrationTokenResult {
        // Map vendorId string to vendor type
        let vendorType: VendorType
        switch vendorId.lowercased() {
        case "onity":
            vendorType = .onity
        case "ving":
            vendorType = .ving
        case "mock":
            vendorType = .ving // Mock uses Ving for testing
        default:
            vendorType = .ving
        }

        return try await fetchToken(deviceId: deviceId, vendor: vendorType, propertyCode: propertyCode)
    }

    // MARK: - Internal Implementation

    /// Internal method that uses VendorType enum
    private func fetchToken(
        deviceId: String,
        vendor: VendorType,
        propertyCode: String
    ) async throws -> DeviceRegistrationTokenResult {

        // Map vendor type to GraphQL vendor array
        let vendors: [GraphQLEnum<MobileKeyUXLGraph.HotelOpsDigitalKeyVendorType>]
        switch vendor {
        case .onity:
            vendors = [.case(.onity)]
        case .ving:
            vendors = [.case(.ving)]
        }

        // Build GraphQL input
        let input = MobileKeyUXLGraph.HotelOpsDeviceRegistrationTokenInput(
            deviceId: deviceId,
            vendors: vendors,
            propertyCode: propertyCode,
            source: .case(.mobile)
        )

        // Execute query
        let query = MobileKeyUXLGraph.IOSChinaMobileKeyDeviceRegistrationTokenQuery(input: input)
        let response = try await fetcher.fetch(query: query, cachePolicy: nil, requestConfiguration: nil)

        // Parse response
        guard let data = response.data else {
            throw MobileKeyServiceError.noData
        }

        let tokenResponse = data.hotelOperations.guestServices.deviceRegistrationToken

        // Check for success response
        if let success = tokenResponse.asHotelOpsDeviceRegistrationToken {
            guard let vendorTokens = success.vendorRegistrationTokens,
                  let firstToken = vendorTokens.first else {
                throw MobileKeyServiceError.noVendorToken
            }

            // Check for vendor-specific error
            if let error = firstToken.error {
                throw MobileKeyServiceError.vendorError(code: error.code, httpStatus: error.httpStatus)
            }

            guard let token = firstToken.token else {
                throw MobileKeyServiceError.missingToken
            }

            return DeviceRegistrationTokenResult(
                token: token,
                vendorName: firstToken.name ?? vendor.rawValue,
                issuedAt: firstToken.issuedAt?.date,
                expiresAt: firstToken.expiresAt?.date
            )
        }

        // Check for error response
        if let errors = tokenResponse.asHotelOpsDeviceRegistrationTokenErrors {
            let errorCodes = errors.errors.map { $0.code }.joined(separator: ", ")
            throw MobileKeyServiceError.graphQLErrors(codes: errorCodes)
        }

        throw MobileKeyServiceError.unknownResponse
    }

    /// Confirm device registration status with backend
    public func confirmDeviceRegistration(
        confirmationNumber: String,
        propertyCode: String,
        arrivalDate: Date,
        deviceId: String,
        vendorId: String,
        vendorSdkVersion: String,
        customerId: String,
        isDeviceRegistered: Bool,
        registrationStatus: String
    ) async throws -> Bool {
        // Build reservation input
        let reservationInput = MobileKeyUXLGraph.HotelOpsActiveStayReservationInput(
            confirmationNumber: confirmationNumber,
            propertyCode: propertyCode,
            arrivalDate: .init(date: arrivalDate)
        )

        // Build vendor input
        let vendorType = mapVendorIdToGraphQL(vendorId)
        let vendorInput = MobileKeyUXLGraph.HotelOpsDigitalAccessVendorInput(
            name: vendorType,
            sdkVersion: .some(vendorSdkVersion)
        )

        // Build device input with system details
        let deviceInput = MobileKeyUXLGraph.HotelOpsDeviceInput(
            id: deviceId,
            detail: .some(.init(
                type: "iOS",
                operatingSystem: .some(.case(.ios)),
                osVersion: .some(deviceOSVersion)
            )),
            app: .some(.init(
                name: .some(appName),
                version: .some(appVersion)
            ))
        )

        // Build customer/profile input
        let profileInput = MobileKeyUXLGraph.HotelOpsProfileInput(id: customerId)

        // Build registration status input
        let registrationInput = MobileKeyUXLGraph.HotelOpsConfirmRegistrationStatusInput(
            isDeviceRegistered: isDeviceRegistered,
            type: .some(.case(.is)),
            status: .init(status: registrationStatus)
        )

        // Build the full confirmation input
        let confirmDeviceInput = MobileKeyUXLGraph.HotelOpsConfirmDeviceRegistrationInput(
            reservation: reservationInput,
            vendor: vendorInput,
            device: deviceInput,
            customer: profileInput,
            registration: registrationInput,
            source: .case(.mobile)
        )

        // Execute mutation
        let mutation = MobileKeyUXLGraph.IOSChinaMobileKeyConfirmDeviceRegistrationMutation(input: confirmDeviceInput)
        let response = try await fetcher.perform(mutation: mutation, requestConfiguration: nil)

        // Check response
        guard let data = response.data else {
            throw MobileKeyServiceError.noData
        }

        let result = data.hotelOperations.guestServices.confirmDeviceRegistration

        if result.asHotelOpsConfirmDeviceRegistration != nil {
            return true
        }

        if let errors = result.asHotelOpsConfirmDeviceRegistrationErrors {
            let errorCodes = errors.errors.map { $0.code }.joined(separator: ", ")
            throw MobileKeyServiceError.graphQLErrors(codes: errorCodes)
        }

        throw MobileKeyServiceError.unknownResponse
    }

    // MARK: - Digital Key Mutations

    /// Create a digital key for a guest during their stay
    public func createDigitalKey(
        confirmationNumber: String,
        propertyCode: String,
        arrivalDate: Date,
        deviceId: String,
        vendorId: String,
        vendorSdkVersion: String,
        termsAccepted: Bool
    ) async throws {
        // Build vendor input
        let vendorType = mapVendorIdToGraphQL(vendorId)
        let vendorInput = MobileKeyUXLGraph.HotelOpsCreateDigitalKeyDigitalAccessVendorInput(
            name: vendorType,
            sdkVersion: vendorSdkVersion
        )

        // Build device input
        let deviceInput = MobileKeyUXLGraph.HotelOpsCreateDigitalKeyDeviceInput(
            id: deviceId,
            detail: .init(
                type: "iOS",
                operatingSystem: .case(.ios),
                osVersion: deviceOSVersion
            ),
            app: .init(
                name: appName,
                version: appVersion
            )
        )

        // Build reservation input
        let reservationInput = MobileKeyUXLGraph.HotelOpsActiveStayReservationInput(
            confirmationNumber: confirmationNumber,
            propertyCode: propertyCode,
            arrivalDate: .init(date: arrivalDate)
        )

        // Build customer input
        let customerInput = MobileKeyUXLGraph.HotelOpsCreateDigitalKeyProfileInput(
            rewardsLevel: "MRD"
        )

        // Build mutation input
        let input = MobileKeyUXLGraph.HotelOpsCreateDigitalKeyInput(
            reservation: reservationInput,
            customer: customerInput,
            vendor: vendorInput,
            device: deviceInput,
            isTermsAndConditionsAccepted: termsAccepted,
            source: .case(.mobile)
        )

        // Execute mutation
        let mutation = MobileKeyUXLGraph.IOSChinaMobileKeyCreateMutation(input: input)
        let response = try await fetcher.perform(mutation: mutation, requestConfiguration: nil)

        // Check response
        guard let data = response.data else {
            throw MobileKeyServiceError.noData
        }

        let result = data.hotelOperations.guestServices.createDigitalKey

        if result.asResponseStatus != nil {
            return // Success
        }

        if let errors = result.asHotelOpsCreateDigitalKeyErrors {
            let errorCodes = errors.digitalKeyErrors.map { $0.code }.joined(separator: ", ")
            throw MobileKeyServiceError.graphQLErrors(codes: errorCodes)
        }

        throw MobileKeyServiceError.unknownResponse
    }

    /// Update digital key download event
    /// TODO: Complete implementation - requires nested input structures for device detail, transaction info, etc.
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
        // TODO: Implement with full nested input structures
        throw MobileKeyServiceError.unknownResponse
    }

    /// Update digital key usage event
    /// TODO: Complete implementation - requires nested input structures for device detail, transaction info, lock info, etc.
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
        // TODO: Implement with full nested input structures
        throw MobileKeyServiceError.unknownResponse
    }

    // MARK: - Helper Properties

    private var deviceOSVersion: String {
        let version = ProcessInfo.processInfo.operatingSystemVersion
        return "\(version.majorVersion).\(version.minorVersion).\(version.patchVersion)"
    }

    private var appName: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleDisplayName") as? String
            ?? Bundle.main.object(forInfoDictionaryKey: "CFBundleName") as? String
            ?? "Mobile Key"
    }

    private var appVersion: String {
        Bundle.main.object(forInfoDictionaryKey: "CFBundleShortVersionString") as? String ?? "1.0"
    }

    // MARK: - Helper Methods

    private func mapVendorIdToGraphQL(_ vendorId: String) -> GraphQLEnum<MobileKeyUXLGraph.HotelOpsDigitalKeyVendorType> {
        switch vendorId.lowercased() {
        case "onity":
            return .case(.onity)
        case "ving":
            return .case(.ving)
        default:
            return .case(.ving)
        }
    }

    // MARK: - Helper Types

    private enum VendorType {
        case onity
        case ving

        var rawValue: String {
            switch self {
            case .onity: return "Onity"
            case .ving: return "Ving"
            }
        }
    }
}
