package com.marriott.lockframework.v2.model

import com.marriott.lockframework.v2.util.MobileKeyError

/**
 * The mobile key key sync result
 */
sealed interface MobileKeySyncResult {
    object NoKeyFound : MobileKeySyncResult
    data class KeySynced(val roomKey: RoomKey) : MobileKeySyncResult
    data class KeySyncFailed(val error: MobileKeyError?) : MobileKeySyncResult
}

fun MobileKeySyncResult.description(): String = this.javaClass.kotlin.simpleName.orEmpty()
