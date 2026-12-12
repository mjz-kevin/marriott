package com.marriott.mrt.core.extensions

/**
 * Utility for safe null check and default return for an int.
 *
 * Returns 0 if null default provided.
 */
fun Int?.getOrDefault(default: Int? = null): Int = this ?: default ?: 0

/**
 * Utility for null safe integer comparison.
 * Returns null if either value is null.
 */
fun Int?.isGreaterThan(other: Int?): Boolean? = if (this != null && other != null) this > other else null

/**
 * Utility for null safe integer comparison.
 * Returns null if either value is null.
 */
fun Int?.isGreaterThanOrEqual(other: Int?): Boolean? = if (this != null && other != null) this >= other else null

/**
 * Utility for null safe integer comparison.
 * Returns null if either value is null.
 */
fun Int?.isLessThan(other: Int?): Boolean? = if (this != null && other != null) this < other else null

/**
 * Utility for null safe integer comparison.
 * Returns null if either value is null.
 */
fun Int?.isLessThanOrEqual(other: Int?): Boolean? = if (this != null && other != null) this <= other else null

/**
 * Utility for null safe integer comparison within a range.
 * Returns null if any value is null.
 */
fun Int?.isWithinRange(min: Int?, max: Int?): Boolean? =
        if (this != null && min != null && max != null) {
            this in min..max
        } else {
            null
        }

/**
 * Utility for safe negative integer or zero check.
 * Returns null if value is not greater than 0.
 */
fun Int.zeroOrNegativeToNull(): Int? = if (this > 0) this else null
