//
//  MMKKeyConstants.swift
//  Marriott
//
//  Created by rwalker on 2/7/16.
//  Swifted by Rod Spears on 7/28/23.
//  Copyright © 2023 Marriott International Inc. All rights reserved.
//

import Foundation

/**
 * Known Vendor Requests
 */
public enum MMKKeyLockVendorRequest: Int {
    case initialize
    case registerDevice
    case unregisterDevice
    case sychronizeKeyData
    case releaseLock
    case releaseLockCancel
    case shutdown
}

public enum MMKKeyManagerRegistrationStatus: Int {
    case success
    case vendorReady
    case vendorNotReady
    case vendorNotLinked
    case notRegistered
    case failedNoConnection
    case failedMaxAttempts
    case bleNotEnabled
    case locationServicesNotEnabled
    case unregisterSuccess
}

public enum MMKLockDeviceInfoKey: String {
    case accessErrorCodeKey = "AccessErrorCode"
    case accessFlagsKey = "AccessFlags"
    case batteryStatusKey = "BatteryStatus"
    case batteryVoltageKey = "BatteryVoltage"
    case firmwareVersionKey = "FirmwareVersion"
    case lockNameKey = "LockName"
    case serialNumberKey = "SerialNumber"
}

/*!
 *  @typedef    MRTKeyPrinterInitStatus
 *
 *  @discussion Enumeration that defines the status codes returned by the key printer during/after a print attempt.
 */
public enum MMKKeyPrinterInitStatus: Int {
    case invalidArgument = -1
    case scanTimedOut = -2
    case invalidProperty = -3
}

let MMKLockErrorKey = "MMKLockError"
let MMKLockErrorVendorDomain: NSErrorDomain = "MMKLockErrorVendorDomain"
let MMKLockErrorOperationalDomain: NSErrorDomain = "MMKLockErrorOperationalDomain"

public struct MMKKeyConstants
{
    static let lockVendorRegistrationSystemToken = "MRHLockVendorSystemTokenConstant"

    static let printerEpoch = "MRTKeyPrinter_TransactionEpoch"
    static let printerRequestStatus = "MRTKeyPrinter_RequestStatusCode"
    static let printerPrinterStatus = "MRTKeyPrinter_PrinterStatusCode"
    static let printerPrinterUID = "MRTKeyPrinter_PrinterUUID"

    static let cardUniqueId = "MMKKeyCardUniqueId"
    static let cardVendorId = "MMKKeyCardVendorId"
    static let cardVendorExternalId = "MMKKeyCardVendorExternalId"
    static let cardTag = "MMKKeyCardTag"
    static let cardConfirmationCode = "MMKKeyCardConfirmationCode"
    static let cardExpirationDate = "MMKKeyCardExpirationDate"
    static let cardActivationDate = "MRTKeyCardActivationDate"
    static let cardVendorCardType = "MMKKeyCardVendorCardType"
    static let cardVendorCardNumber = "MMKKeyCardVendorCardNumber"
    static let cardVendorCardStatus = "MMKKeyCardVendorCardStatus"

    static func errorDescription(_ errorCode: Int) -> String
    {
        guard let errCode = MMKErrorCodex.MMKDigitalKeyOperationErrorCode(rawValue: errorCode) else {
            return String(format: "Unknown error code:  %d", errorCode)
        }
        return errorDescription(errCode)
    }

    // swiftlint:disable cyclomatic_complexity
    static func errorDescription(_ errorCode: MMKErrorCodex.MMKDigitalKeyOperationErrorCode) -> String
    {
        let errorDescription: String
        switch errorCode {
        case .failedVendorNotSetup:
            errorDescription = "The vendor SDK endpoint is not yet initialized"
        case .registrationInvalidCode:
            errorDescription = "The verification code provided was rejected by the vendor"
        case .registrationFailedObtainVerificationCode:
            errorDescription = "Unable to retrieve a verification code from MPG"
        case .registrationFailedVendorRequest:
            errorDescription = "Unable to complete request with the vendor"
        case .registrationFailedVendorSetup:
            errorDescription = "The registration request was rejected by the vendor"
        case .registrationFailedMPGLink:
            errorDescription = "Unable to link device with MPG"
        case .registrationFailedMPGConfirmation:
            errorDescription = "MPG confirms that the device is not registered on the vendor side"
        case .registrationDeviceAlreadyRegistered:
            errorDescription = "The device is already registered with the vendor"
        case .registrationDeviceRegistrationRevoked:
            errorDescription = "The vendor has revoked this device's registration"
        case .registrationPreRegTokenNotAcquired:
            errorDescription = "Pre-registration not performed correctly from MPG side"
        case .registrationContactVendor:
            errorDescription = "Registration error requires contacting vendor for assistance"
        case .registrationUnknown:
            errorDescription = "This registration error hasn't been mapped, and it is currently unknown"
        case .downloadInProgress:
            errorDescription = "Another key sync request is already in progress"
        case .downloadFailedNoKeyFound:
            errorDescription = "After syncing with the vendor for the key information, no matching keys were found"
        case .downloadFailedSyncTimeout:
            errorDescription = "The key sync request with the vendor has timed out"
        case .downloadFailedSyncFailed:
            errorDescription = "The key sync request with the vendor has failed"
        case .downloadVerificationConfirmationNumberFailed:
            errorDescription = "The key sync request with the vendor was successful but none of the keys match the confirmation number for this reservation"
        case .downloadVerificationTimestampFailed:
            errorDescription = "The key sync request with the vendor was successful but none of the keys match the key issued timestamp for this reservation"
        case .downloadMetaDataInvalid:
            errorDescription = "The key sync request with the vendor was successful but the vendor's keys have invalid metadata"
        case .downloadContactVendor:
            errorDescription = "Download error requires contacting vendor for assistance"
        case .downloadUnknown:
            errorDescription = "This download error hasn't been mapped, and it is currently unknown"
        case .unlockRequestTimedOut:
            errorDescription = "The unlocking request has timed out"
        case .unlockRequestNoFeedback:
            errorDescription = "The unlocking request was successful but the lock didn't return feedback"
        case .unlockRequestIncorrectLock:
            errorDescription = "None of the keys on the user's device are a match for this lock"
        case .unlockRequestKeyExpired:
            errorDescription = "The key for this lock has expired"
        case .unlockRequestBoltLatched:
            errorDescription = "The key for this lock is valid but the bolt is latched from the inside"
        case .unlockRequestScanInProgress:
            errorDescription = "An unlocking request is already in progress"
        case .unlockRequestScanCancelled:
            errorDescription = "The unlocking request has been cancelled"
        case .unlockRequestLockIsOffline:
            errorDescription = "The lock is not operational at this point"
        case .unlockRequestLowBattery:
            errorDescription = "The lock has a low battery status"
        case .unlockRequestInvalidKey:
            errorDescription = "The key has invalid data"
        case .unlockRequestLockHasRestrictedHours:
            errorDescription = "The key is valid but the lock has time restrictions and is currently closed"
        case .unlockRequestLockPairing:
            errorDescription = "There has been an error in the lock communication's process"
        case .unlockRequestContactVendor:
            errorDescription = "Unlocking error requires contacting vendor for assistance"
        case .unlockRequestNoLockConnection:
            errorDescription = "The device failed to connect with the lock"
        case .unlockRequestUnknown:
            errorDescription = "This unlocking error hasn't been mapped, and it is currently unknown"
        case .failedServerTimeout:
            errorDescription = "There is a problem communicating with the server"
        case .unlockRequestAttemptTimedOut:
            errorDescription = "The unlocking request has timed out"
        default:
            errorDescription = String(format: "Unknown error code:  %d", errorCode.rawValue)
        }
        return errorDescription
    }
}
