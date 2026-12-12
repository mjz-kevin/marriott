package com.marriott.lockframework.v2.extension

import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.logging.TLogger
import com.utc.fs.trframework.TRError

/**
 * Maps a TRError to [Either]
 */
fun TRError?.mapToEither(): Either<Unit, MobileKeyError> =
        if (this != null) {
            TLogger.d("TR_Error", this.errorMessage.orEmpty())
            Either.Failure(this.toMobileKeyError())
        } else {
            Either.Success(Unit)
        }

/**
 * Converts a TRError to a [MobileKeyError] which includes the vendor code and message,
 * "normalized" error code and message, and lock info
 */
fun TRError.toMobileKeyError(lockInfo: LockInfo? = null): MobileKeyError = MobileKeyError(
        vendorCode = this.errorCode.intVal(),
        vendorMessage = this.errorMessage.orEmpty(),
        mobileKeyException = this.errorCode.toMobileKeyException(),
        lockInfo = lockInfo
)
