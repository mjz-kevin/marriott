package com.marriott.lockframework.v2.extension

import com.marriott.lockframework.v2.util.MobileKeyException
import com.utc.fs.trframework.TRFrameworkError

/**
 * Converts a TRFrameworkError to a "normalized" [MobileKeyException] enum
 * shared by all mobile key vendors.
 */
fun TRFrameworkError.toMobileKeyException(): MobileKeyException =
        when (this) {
            TRFrameworkError.TRFrameworkErrorIncorrectAccessCode -> MobileKeyException.INVALID_REGISTRATION_CODE
            TRFrameworkError.TRFrameworkErrorAlreadyAuthorized -> MobileKeyException.DEVICE_ALREADY_REGISTERED
            TRFrameworkError.TRFrameworkErrorAuthorizationInvalidated -> MobileKeyException.DEVICE_REGISTRATION_REVOKED
            TRFrameworkError.TRFrameworkErrorServerTimeout -> MobileKeyException.SERVER_TIME_OUT
            TRFrameworkError.TRFrameworkErrorSyncFailure,
            TRFrameworkError.TRFrameworkErrorDeviceCredentialsNotFound -> MobileKeyException.KEY_SYNC_FAILED
            TRFrameworkError.TRFrameworkErrorOpenDeviceCardDataNotAccepted,
            TRFrameworkError.TRFrameworkErrorTimeValidationFailed -> MobileKeyException.UNLOCK_FAILED_INVALID_KEY
            TRFrameworkError.TRFrameworkErrorDeviceCommunicationFailure,
            TRFrameworkError.TRFrameworkErrorDeviceConnectionFailure -> MobileKeyException.UNLOCK_FAILED_PAIRING
            TRFrameworkError.TRFrameworkErrorPrivacyModeEnabled -> MobileKeyException.UNLOCK_FAILED_BOLT_LATCHED
            //Generic Errors from v1. possibly make it for granular
            TRFrameworkError.TRFrameworkErrorApiNotInitialized,
            TRFrameworkError.TRFrameworkErrorSyncActive,
            TRFrameworkError.TRFrameworkErrorDeviceActive,
            TRFrameworkError.TRFrameworkErrorInsufficientDiscoveryPermissions,
            TRFrameworkError.TRFrameworkErrorDiscoveryCancelled,
            TRFrameworkError.TRFrameworkErrorInvalidParam,
            TRFrameworkError.TRFrameworkErrorSerialNumberDisabled,
            TRFrameworkError.TRFrameworkErrorInitFailureIncorrectPassword,
            TRFrameworkError.TRFrameworkErrorIncorrectPinCode,
            TRFrameworkError.TRFrameworkErrorBrokerLockout,
            TRFrameworkError.TRFrameworkErrorBrokerMaintenanceRequired,
            TRFrameworkError.TRFrameworkErrorRemoteRtcUpdateDownloadFailed,
            TRFrameworkError.TRFrameworkErrorInvalidApiCall,
            TRFrameworkError.TRFrameworkErrorUndefinedDeviceFailure,
                //Errors previously not categorized, consider creating new errors for these.
            TRFrameworkError.TRFrameworkErrorHostCommandNotSupported,
            TRFrameworkError.TRFrameworkErrorUserCancelled,
            TRFrameworkError.TRFrameworkErrorDeviceCommandPending,
            TRFrameworkError.TRFrameworkErrorPostFlashDiscoveryFailed,
            TRFrameworkError.TRFrameworkErrorPostFlashVersionCheckFailed,
            TRFrameworkError.TRFrameworkErrorScanningTooFrequently,
            TRFrameworkError.TRFrameworkErrorBadPin,
            TRFrameworkError.TRFrameworkErrorLocationServicesDisabled,
            TRFrameworkError.TRFrameworkErrorRequiresKeyDevicePermission,
            TRFrameworkError.TRFrameworkErrorTransferNotAllowed,
            TRFrameworkError.TRFrameworkErrorLicenseNotFound,
            TRFrameworkError.TRFrameworkErrorFlashScheduled,
            TRFrameworkError.TRFrameworkErrorServerLockout,
            TRFrameworkError.TRFrameworkErrorPrimaryLockDisengaged,
            TRFrameworkError.TRFrameworkErrorSecondaryLockDisengaged,
            TRFrameworkError.TRFrameworkErrorNetworkApiCallActive,
            TRFrameworkError.TRFrameworkErrorTemperatureOutOfRange,
            TRFrameworkError.TRFrameworkErrorRemoteCommandDownloadFailed,
            TRFrameworkError.TRFrameworkErrorFlashingInProgress,
            TRFrameworkError.TRFrameworkErrorAlreadyClaimed,
            TRFrameworkError.TRFrameworkErrorJamRecoveryFailure,
            TRFrameworkError.TRFrameworkErrorIncorrectModuleCode -> MobileKeyException.GENERIC
            TRFrameworkError.TRFrameworkErrorBTLENotSupported,
            TRFrameworkError.TRFrameworkErrorBTLEOff,
            TRFrameworkError.TRFrameworkErrorBTLEDisconnected -> MobileKeyException.BLE_NOT_AVAILABLE
            TRFrameworkError.TRFrameworkErrorAccessHourRestriction -> MobileKeyException.UNLOCK_FAILED_RESTRICTED_HOURS
            TRFrameworkError.TRFrameworkErrorUndefined -> MobileKeyException.UNKNOWN
        }
