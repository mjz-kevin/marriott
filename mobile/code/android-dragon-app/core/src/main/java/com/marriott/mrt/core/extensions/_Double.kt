package com.marriott.mrt.core.extensions

import kotlin.math.pow
import kotlin.math.round

/**
 * Utility for safe null check and default return for a Double.
 *
 * Returns 0.0 if null default provided.
 */
fun Double?.getOrDefault(default: Double? = null): Double = this ?: default ?: 0.0

/**
 * Utility for null safe double comparison.
 * Returns null if either value is null.
 */
fun Double?.isGreaterThan(other: Double?): Boolean? = if (this != null && other != null) this > other else null

/**
 * Utility for null safe double comparison.
 * Returns null if either value is null.
 */
fun Double?.isGreaterThanOrEqual(other: Double?): Boolean? = if (this != null && other != null) this >= other else null

/**
 * Utility for null safe double comparison.
 * Returns null if either value is null.
 */
fun Double?.isLessThan(other: Double?): Boolean? = if (this != null && other != null) this < other else null

/**
 * Utility for null safe double comparison.
 * Returns null if either value is null.
 */
fun Double?.isLessThanOrEqual(other: Double?): Boolean? = if (this != null && other != null) this <= other else null

/**
 * Utility to convert a double into a Int with all the digits intact.
 *
 * ex. 151.67 -> 15167
 *
 * @param places - the amount of decimal places
 */
fun Double?.getIntWithDecimalPlaces(places: Int = 2): Int? {
    val factor = 10.0.pow(places)
    return this?.let {
        (it * factor).toInt()
    }
}

/**
 * Null-safe utility for addition. Null values are ignored.
 */
fun Double?.plus(that: Double?): Double = this.getOrDefault().plus(that.getOrDefault())

/**
 * Utility for safe negative integer or zero check.
 * Returns null if value is not greater than 0.
 */
fun Double.zeroOrNegativeToNull(): Double? = if (this > 0) this else null

/**
 * Utility function to round a double value by the desired
 * decimal places.
 *
 * @param decimals - amount of decimal places to round
 */
fun Double.round(decimals: Int): Double {
    var multiplier = 1.0
    repeat(decimals) { multiplier *= 10 }
    return round(this * multiplier) / multiplier
}
