package com.marriott.mrt.v10.core.util

/**
 * Utilities for normalizing MARSHA / property codes that may arrive as comma-separated values
 * (for example from malformed deep links).
 */
object PropertyCodeUtils {

    /**
     * Splits a value that may contain one or more comma-separated property codes.
     */
    fun splitPropertyCodes(value: String): List<String> =
        value.split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }

    /**
     * Returns a single property code, using the first segment when comma-separated values are present.
     */
    fun normalizePropertyCode(value: String?): String? =
        value?.trim()
            ?.takeIf { it.isNotEmpty() }
            ?.let { splitPropertyCodes(it).firstOrNull() }

}
