//
//  MobileKeyError.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 12/3/25.
//

import Foundation

/// Common error types for mobile key operations
/// UI layer only deals with these - vendor errors are translated via ErrorDetails
public enum MobileKeyError: Error, LocalizedError, Sendable {
    case initializationFailed(reason: String)
    case registrationFailed(reason: String)
    case keysSyncFailed(reason: String)
    case unlockFailed(reason: String)
    case bluetoothUnavailable
    case noKeysAvailable
    case scanningFailed(reason: String)

    public var errorDescription: String? {
        switch self {
        case .initializationFailed(let reason):
            return "Failed to initialize: \(reason)"
        case .registrationFailed(let reason):
            return "Failed to register device: \(reason)"
        case .keysSyncFailed(let reason):
            return "Failed to sync keys: \(reason)"
        case .unlockFailed(let reason):
            return "Failed to unlock: \(reason)"
        case .bluetoothUnavailable:
            return "Bluetooth is unavailable"
        case .noKeysAvailable:
            return "No mobile keys available"
        case .scanningFailed(let reason):
            return "Failed to scan for locks: \(reason)"
        }
    }
}

/// Detailed error information for logging and debugging
/// Plugins provide this via translateError() method
public struct ErrorDetails: Sendable {
    public let vendorErrorCode: Int
    public let vendorErrorDescription: String
    public let suggestedUserMessage: String
    public let canRetry: Bool

    public init(
        vendorErrorCode: Int,
        vendorErrorDescription: String,
        suggestedUserMessage: String,
        canRetry: Bool = true
    ) {
        self.vendorErrorCode = vendorErrorCode
        self.vendorErrorDescription = vendorErrorDescription
        self.suggestedUserMessage = suggestedUserMessage
        self.canRetry = canRetry
    }
}
