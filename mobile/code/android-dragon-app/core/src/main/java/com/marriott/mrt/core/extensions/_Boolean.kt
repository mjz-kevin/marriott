package com.marriott.mrt.core.extensions

/**
 * Utility for safe null check and default return for a Boolean.
 *
 * Returns false if null default provided.
 */
fun Boolean?.getOrDefault(default: Boolean? = null): Boolean = this ?: (default == true)

/**
 * Utility for safe null check and default return for a Boolean.
 *
 * Returns true on null item.
 */
fun Boolean?.getOrTrue(): Boolean = this.getOrDefault(true)

/**
 * Utility for safe null check and default return for a Boolean.
 *
 * Returns false on null item.
 */
fun Boolean?.getOrFalse(): Boolean = this.getOrDefault(false)

/**
 * Utility for converting boolean to corresponding binary value
 */
fun Boolean.toBinary(): Int = if (this) 1 else 0
