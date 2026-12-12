package com.marriott.lockframework.v2.extension

import com.assaabloy.mobilekeys.api.MobileKeysException
import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyException

fun MobileKeysException?.toMobileKeyError(lockInfo: LockInfo? = null): MobileKeyError = MobileKeyError(
        vendorCode = this?.errorCode?.ordinal,
        vendorMessage = this?.causeMessage,
        mobileKeyException = this?.errorCode.toMobileKeyException(),
        lockInfo = lockInfo
)

fun Throwable?.toMobileKeyError(
        lockInfo: LockInfo? = null,
        defaultException: MobileKeyException = MobileKeyException.UNKNOWN,
): MobileKeyError =
        if (this is MobileKeysException) {
            this.toMobileKeyError(lockInfo)
        } else {
            MobileKeyError(defaultException)
        }
