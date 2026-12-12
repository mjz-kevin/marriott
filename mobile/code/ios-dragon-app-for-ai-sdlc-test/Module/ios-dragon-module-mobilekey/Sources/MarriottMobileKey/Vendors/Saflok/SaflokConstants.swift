//
//  SaflokConstants.swift
//  MarriottMobileKey
//
//  Created by Bain Kennedy on 2025-12-24.
//

import Foundation
import OSLog

// MARK: - Logging

/// Shared logger for all Saflok plugin components
let saflokLog = Logger(subsystem: "com.marriott.mobilekey", category: "Saflok")

// MARK: - SDK Configuration Constants

public enum SaflokConstants {
    public static let appIdString = "10007"
    public static let appId: UInt = 10_007
    public static let techUser = "WalletMarriottTechUser"
    public static let metaDataKeyCheckoutDate = "CheckoutDateUTC"
    public static let metaDataKeyReservationNumber = "ReservationNumber"
    public static let metaDataKeyTimestamp = "TimeStampUTC"
    public static let minPhoneRSSI: Int = -65
    public static let minWatchRSSI: Int = -85
    public static let maxRegistrationAttempts: UInt = 3
    public static let unlockTimeoutSeconds: Double = 30
    public static let readerConnectTimeoutMs: Int32 = 10_000
}

// MARK: - Lock Error Codes

/// Error codes returned by Saflok locks during unlock attempts
public enum SaflokLockErrorCode: Int {
    case keyShutdown = 117
    case expirationInvalidValues = 120
    case lockLevelNonOperating = 122
    case keyNotMastered = 123
    case noPassNumber = 127
    case keyDateEarlierThanLock = 128
    case keyTimeEarlierThanLock = 129
    case sequenceNumberInvalid = 130
    case sequenceNumberUsed = 131
    case keyDateTimeEarlierThanLock = 132
    case keySequenceNumberOlderThanLock = 133
    case keyLimitedSequence = 134
    case doorDeadBolted = 137
    case keyExpired = 141
    case keyInhibited = 149
    case lockNotOperational = 148
    case electronicLockout = 152
    case lockDeadBolted = 154
    case lowBatteryNoSpecialFunction = 157
    case lowBatterySpecialFunction = 158
    case lowBatteryHassleNoSpecialFunction = 161
    case lowBatteryHassleSpecialFunction = 162
    case mainFunctionInvalid = 165
    case registrationOutOfSync = 49_001

    public var userMessage: String {
        switch self {
        case .keyShutdown:
            return "The lock is in shutdown mode. Please contact the front desk."
        case .expirationInvalidValues:
            return "Key configuration error. Please contact support."
        case .lockLevelNonOperating, .keyNotMastered:
            return "Your key is not configured for this lock."
        case .noPassNumber:
            return "Invalid key configuration. Please request a new key."
        case .keyDateEarlierThanLock, .keyTimeEarlierThanLock, .keyDateTimeEarlierThanLock,
             .keySequenceNumberOlderThanLock, .keyLimitedSequence, .sequenceNumberUsed:
            return "Your key is outdated. Please request a new key."
        case .sequenceNumberInvalid, .mainFunctionInvalid:
            return "Key configuration error. Please contact support."
        case .doorDeadBolted, .lockDeadBolted:
            return "The door is deadbolted from inside. Please contact the front desk."
        case .keyExpired:
            return "Your mobile key has expired. Please request a new key."
        case .keyInhibited:
            return "Your key has been deactivated. Please request a new key."
        case .lockNotOperational:
            return "This lock is not operational at this time."
        case .electronicLockout:
            return "The lock is in electronic lockout. Please contact the front desk."
        case .lowBatteryNoSpecialFunction, .lowBatterySpecialFunction,
             .lowBatteryHassleNoSpecialFunction, .lowBatteryHassleSpecialFunction:
            return "The lock battery is low. The door may not open."
        case .registrationOutOfSync:
            return "Device registration is out of sync. Please re-register."
        }
    }

    public var canRetry: Bool {
        switch self {
        case .lowBatteryNoSpecialFunction, .lowBatterySpecialFunction,
             .lowBatteryHassleNoSpecialFunction, .lowBatteryHassleSpecialFunction:
            return true
        default:
            return false
        }
    }
}
