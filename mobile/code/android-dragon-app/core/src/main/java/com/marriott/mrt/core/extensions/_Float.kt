package com.marriott.mrt.core.extensions

import kotlin.math.abs
import kotlin.math.max

private const val EPSILON = 1e-6f

/**
 * Utility for safe null check and default return for a Float.
 *
 * Returns 0f if null default provided.
 */
fun Float?.getOrDefault(default: Float? = null): Float = this ?: default ?: 0f

/**
 * Utility for safe null or negative checking.
 * Returns 0f for null or negative values.
 * */
fun Float?.nullOrNegativeToZero(): Float = max(0f, this.getOrDefault())

/**
 * Utility for safe negative or zero check.
 * Returns null if value is not greater than 0.
 */
fun Float.zeroOrNegativeToNull(): Float? = if (this > 0) this else null

fun Float.equalsWith(other: Float, tolerance: Float = EPSILON): Boolean = abs(this - other) < tolerance

fun Float.isZero() = equalsWith(0f)
