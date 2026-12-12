package com.marriott.mrt.core.extensions

/**
 * Utility for safe null check and default return for a Long.
 *
 * Returns 0L if null default provided.
 */
fun Long?.getOrDefault(default: Long? = null): Long = this ?: default ?: 0L

/**
 * Utility for safe negative or zero check.
 * Returns null if value is NOT greater than 0.
 * [this] must be a non-zero positive number.
 */
fun Long.zeroOrNegativeToNull(): Long? = if (this > 0) this else null
