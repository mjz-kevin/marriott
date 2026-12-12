//
//  MMKErrorCodex.h
//  MRTLock
//
//  Created by rwalker on 1/22/17.
//  Swifted by rspea042 on 07/28/23.
//  Copyright © 2023 Marriott International Inc. All rights reserved.
//

public enum MMKErrorCodex {

    public enum MMKDigitalKeyOperationErrorCode: Int {
        case bleNotAvailable = 1
        case failedServerTimeout
        case failedFetchVendorInstance
        case failedFetchDeviceID
        case failedSDKStartup
        case failedVendorNotSetup
        case genericUnknown
        case generic
        case sdkBusy

        case registrationInvalidCode = 100
        case registrationFailedObtainVerificationCode
        case registrationFailedVendorRequest
        case registrationFailedVendorSetup
        case registrationFailedMPGLink
        case registrationFailedMPGConfirmation
        case registrationDeviceAlreadyRegistered
        case registrationDeviceRegistrationRevoked
        case registrationPreRegTokenNotAcquired
        case registrationContactVendor
        case registrationUnknown

        case downloadInProgress = 200
        case downloadFailedNoKeyFound
        case downloadFailedSyncTimeout
        case downloadFailedSyncFailed
        case downloadVerificationConfirmationNumberFailed
        case downloadVerificationTimestampFailed
        case downloadMetaDataInvalid
        case downloadContactVendor
        case downloadUnknown

        case unlockRequestTimedOut = 300
        case unlockRequestNoFeedback
        case unlockRequestIncorrectLock
        case unlockRequestKeyExpired
        case unlockRequestBoltLatched
        case unlockRequestScanInProgress
        case unlockRequestScanCancelled
        case unlockRequestLockIsOffline
        case unlockRequestLockHasRestrictedHours
        case unlockRequestLowBattery
        case unlockRequestContactVendor
        case unlockRequestInvalidKey
        case unlockRequestLockPairing
        case unlockRequestNoLockConnection
        case unlockRequestUnknown
        case unlockRequestAttemptTimedOut
    }

    static func asInt(_ errorCode: MMKDigitalKeyOperationErrorCode) -> Int {
        errorCode.rawValue
    }
}
