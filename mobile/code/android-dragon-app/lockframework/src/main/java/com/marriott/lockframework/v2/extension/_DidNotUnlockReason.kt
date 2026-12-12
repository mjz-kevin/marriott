package com.marriott.lockframework.v2.extension

import com.marriott.lockframework.v2.util.MobileKeyException
import com.marriott.lockframework.v2.util.VingPayloadHelper.DidNotUnlockReason

fun DidNotUnlockReason?.toMobileKeyException(): MobileKeyException = when (this) {
        DidNotUnlockReason.KeyHasExpired,
        DidNotUnlockReason.KeyIsCancelled -> MobileKeyException.UNLOCK_FAILED_KEY_EXPIRED
        DidNotUnlockReason.KeyNotValidAtthisTimeOfDay -> MobileKeyException.UNLOCK_FAILED_RESTRICTED_HOURS
        DidNotUnlockReason.KeyBlockedBecauseOfDeadBolt,
        DidNotUnlockReason.KeyBlockedBecauseOfRoomPrivacySetting -> MobileKeyException.UNLOCK_FAILED_BOLT_LATCHED
        DidNotUnlockReason.KeyBlockedBecauseOfDoorBatteryLevel -> MobileKeyException.UNLOCK_FAILED_LOW_BATTERY
        DidNotUnlockReason.KeyIsOverridden,
        DidNotUnlockReason.KeyIsNotValidYet -> MobileKeyException.UNLOCK_FAILED_INVALID_KEY
        else -> MobileKeyException.UNKNOWN
    }
