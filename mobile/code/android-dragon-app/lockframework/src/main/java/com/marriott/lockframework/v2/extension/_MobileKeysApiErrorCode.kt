package com.marriott.lockframework.v2.extension

import com.assaabloy.mobilekeys.api.MobileKeysApiErrorCode
import com.marriott.lockframework.v2.util.MobileKeyException

fun MobileKeysApiErrorCode?.toMobileKeyException(): MobileKeyException =
        when (this) {
            MobileKeysApiErrorCode.INVALID_INVITATION_CODE -> MobileKeyException.INVALID_REGISTRATION_CODE
            MobileKeysApiErrorCode.SERVER_UNREACHABLE -> MobileKeyException.SERVER_TIME_OUT
            MobileKeysApiErrorCode.SDK_INCOMPATIBLE -> MobileKeyException.SDK_STARTUP_FAILED
            MobileKeysApiErrorCode.SDK_BUSY -> MobileKeyException.SDK_BUSY
            MobileKeysApiErrorCode.DEVICE_SETUP_FAILED,
            MobileKeysApiErrorCode.DEVICE_NOT_ELIGIBLE,
            MobileKeysApiErrorCode.ENDPOINT_NOT_SETUP -> MobileKeyException.VENDOR_REGISTRATION_SETUP_FAILED
            MobileKeysApiErrorCode.INTERNAL_ERROR,
            MobileKeysApiErrorCode.VAULT_CORRUPT,
            null -> MobileKeyException.UNKNOWN
        }
