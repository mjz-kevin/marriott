package com.marriott.lockframework.v2.extension

import com.legic.mobile.sdk.api.types.SdkError
import com.legic.mobile.sdk.api.types.SdkStatus
import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyException

/**
 * Converts a Legic SdkStatus to a [MobileKeyError] which includes the vendor code and message,
 * "normalized" error code and message, and lock info
 */
fun SdkStatus?.toMobileKeyError(lockInfo: LockInfo? = null): MobileKeyError = MobileKeyError(
        vendorCode = this?.reason?.errorCode,
        vendorMessage = this?.reason?.errorDescription,
        mobileKeyException = this?.error.toMobileKeyException(),
        lockInfo = lockInfo
)

fun SdkError?.toMobileKeyException(): MobileKeyException =
        when (this) {
            SdkError.GENERAL_ERROR,
            SdkError.LC_MESSAGE_TO_BACKEND_FAILED,
            SdkError.UNREGISTER_WITH_BACKEND_FAILED -> MobileKeyException.GENERIC
            SdkError.REGISTRATION_WITH_BACKEND_FAILED -> MobileKeyException.VENDOR_REGISTRATION_REQUEST_FAILED
            SdkError.PASSWORD_SEND_FAILED,
            SdkError.CONNECT_TO_READER_FAILED -> MobileKeyException.UNLOCK_FAILED_NO_CONNECTION
            SdkError.SET_RF_INTERFACE_ACTIVE_FAILED -> MobileKeyException.BLE_NOT_AVAILABLE
            SdkError.SYNCHRONIZE_WITH_BACKEND_FAILED -> MobileKeyException.KEY_SYNC_FAILED
            SdkError.SET_NEON_FILE_ACTIVE_FAILED,
            SdkError.LC_MESSAGE_SEND_FAILED -> MobileKeyException.UNLOCK_FAILED_PAIRING
            else -> MobileKeyException.UNKNOWN
        }
