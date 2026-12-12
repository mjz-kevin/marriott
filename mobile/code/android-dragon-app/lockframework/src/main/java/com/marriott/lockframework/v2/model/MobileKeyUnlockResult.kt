package com.marriott.lockframework.v2.model

import com.marriott.lockframework.v2.util.MobileKeyError

/**
 * The mobile key unlocking result
 */
sealed interface MobileKeyUnlockResult {
    data object KeyNotFound : MobileKeyUnlockResult
    data object Timeout : MobileKeyUnlockResult
    data class Success(val lockInfo: LockInfo?) : MobileKeyUnlockResult
    data class UnlockFailed(val error: MobileKeyError?) : MobileKeyUnlockResult
}

fun MobileKeyUnlockResult.description(): String = when (this) {
    MobileKeyUnlockResult.KeyNotFound -> "Unlock - KeyNotFound"
    MobileKeyUnlockResult.Timeout -> "Unlock - Timeout"
    is MobileKeyUnlockResult.Success -> "Unlock - Success"
    is MobileKeyUnlockResult.UnlockFailed -> "Unlock - Failed: ${this.error?.errorMessage()}"
}
