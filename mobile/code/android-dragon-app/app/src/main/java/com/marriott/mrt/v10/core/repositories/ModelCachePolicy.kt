package com.marriott.mrt.v10.core.repositories

import com.marriott.mrt.MainApplication
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.util.LocaleUtils

// Cache expiry values in seconds.
const val ONE_SECOND = 1000L
const val CACHE_EXP_NONE: Long = -1
const val CACHE_EXP_NOW: Long = 0
const val CACHE_EXP_TEN_SECONDS: Long = 10
const val CACHE_EXP_ONE_MINUTE: Long = 1 * 60
const val CACHE_EXP_FIVE_MINUTES: Long = 5 * 60
const val CACHE_EXP_TEN_MINUTES: Long = 10 * 60
const val CACHE_EXP_FIFTEEN_MINUTES: Long = 15 * 60
const val CACHE_EXP_THIRTY_MINUTES: Long = 30 * 60
const val CACHE_EXP_ONE_HOUR: Long = 60 * 60
const val CACHE_EXP_SIX_HOURS: Long = 6 * CACHE_EXP_ONE_HOUR
const val CACHE_EXP_EIGHT_HOURS: Long = 8 * CACHE_EXP_ONE_HOUR
const val CACHE_EXP_TWELVE_HOURS: Long = 12 * CACHE_EXP_ONE_HOUR
const val CACHE_EXP_TWENTY_FOUR_HOURS: Long = 24 * CACHE_EXP_ONE_HOUR
const val CACHE_EXP_ONE_WEEK: Long = 7 * CACHE_EXP_TWENTY_FOUR_HOURS
const val CACHE_EXP_THIRTY_DAYS: Long = 30 * CACHE_EXP_TWENTY_FOUR_HOURS

val cachePolicyNoExpire: CachePolicy = { model -> expiryCheckCachePolicy(model, CACHE_EXP_NONE) }
val cachePolicyNoCache: CachePolicy = { model -> expiryCheckCachePolicy(model, CACHE_EXP_NOW) }
val cachePolicyTenSeconds: CachePolicy =
        { model -> expiryCheckCachePolicy(model, CACHE_EXP_TEN_SECONDS) }
val cachePolicyOneMinute: CachePolicy =
        { model -> expiryCheckCachePolicy(model, CACHE_EXP_ONE_MINUTE) }
val cachePolicyFiveMinutes: CachePolicy =
        { model -> expiryCheckCachePolicy(model, CACHE_EXP_FIVE_MINUTES) }
val cachePolicyTenMinutes: CachePolicy =
        { model -> expiryCheckCachePolicy(model, CACHE_EXP_TEN_MINUTES) }
val cachePolicyFifteenMinutes: CachePolicy =
        { model -> expiryCheckCachePolicy(model, CACHE_EXP_FIFTEEN_MINUTES) }
val cachePolicyThirtyMinutes: CachePolicy =
        { model -> expiryCheckCachePolicy(model, CACHE_EXP_THIRTY_MINUTES) }
val cachePolicySixHours: CachePolicy =
        { model -> expiryCheckCachePolicy(model, CACHE_EXP_SIX_HOURS) }
val cachePolicyEightHours: CachePolicy =
        { model -> expiryCheckCachePolicy(model, CACHE_EXP_EIGHT_HOURS) }
val cachePolicyTwelveHours: CachePolicy =
        { model -> expiryCheckCachePolicy(model, CACHE_EXP_TWELVE_HOURS) }
val cachePolicyTwentyFourHours: CachePolicy =
        { model -> expiryCheckCachePolicy(model, CACHE_EXP_TWENTY_FOUR_HOURS) }
val cachePolicyOneWeek: CachePolicy = { model -> expiryCheckCachePolicy(model, CACHE_EXP_ONE_WEEK) }

fun dynamicCachePolicy(expiryTimeInSeconds: Long): CachePolicy = { model ->
    expiryCheckCachePolicy(model, expiryTimeInSeconds)
}

/**
 * Checks if given [model] has expired or is otherwise deemed unsuitable for use.
 * It's deemed expired if
 * - model version is smaller than currentModelVersion
 * - language doesn't match current language
 * - expiry time is NOW
 * - modelUpdateTime is missing
 * - modelUpdateTime is less than (current time - expiry time)
 */
fun expiryCheckCachePolicy(
        model: BaseModel,
        expiryTimeInSeconds: Long,
        requireLanguageCheck: Boolean = true
): Boolean {
    if (MainApplication.instance.debugRepository.isModelCachingDisabled) {
        return true
    }
    val modelUpdateTime = model.modelUpdateTime.time
    return modelUpdateTime == null ||
            model.modelVersion.version < model.currentModelVersion ||
            (requireLanguageCheck && model.modelLanguage != LocaleUtils.getDeviceLanguageOrTag()) ||
            expiryTimeInSeconds == CACHE_EXP_NOW ||
            (
                    expiryTimeInSeconds != CACHE_EXP_NONE &&
                            modelUpdateTime + expiryTimeInSeconds * ONE_SECOND < System.currentTimeMillis()
                    )
}

/**
 * Checks if given list of BaseModel subclasses has expired.
 * It's deemed expired if empty or if any model in the list has expired by [expiryCheckCachePolicy].
 */
fun expiryCheckCachePolicy(
        models: List<BaseModel?>?,
        expiryTimeInSeconds: Long,
        requireLanguageCheck: Boolean = true
): Boolean {
    if (models.isNullOrEmpty()) {
        return true
    }

    var isExpired = false

    for (model in models) {
        if (model == null ||
                expiryCheckCachePolicy(model, expiryTimeInSeconds, requireLanguageCheck)
        ) {
            isExpired = true
            break
        }
    }

    return isExpired
}

typealias CachePolicy = (BaseModel) -> Boolean
typealias ExpiryPolicy<T> = (T) -> Boolean
