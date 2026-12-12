package com.marriott.mrt.core.extensions

/**
 * Utility for Pairs
 */

/**
 * Returns boolean if pair contains given [first] or [second] string.
 *
 * @param field string compared to the pair's first and second element
 * @param ignoreCase whether to ignore string case in comparison
 */
fun Pair<String, String>.containsEither(
    field: String,
    ignoreCase: Boolean = false
): Boolean = this.first.equals(field, ignoreCase = ignoreCase) ||
        this.second.equals(field, ignoreCase = ignoreCase)
