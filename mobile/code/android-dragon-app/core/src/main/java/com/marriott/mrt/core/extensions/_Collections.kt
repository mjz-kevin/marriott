package com.marriott.mrt.core.extensions

/**
 * Joins all elements of the iterable into a single String using a specified number of newline characters as the separator.
 *
 * @param numNewLines the number of newline characters to use as the separator between each element. Defaults to 1.
 * @return A string of all elements in the iterable, separated by the specified number of newline characters.
 */
fun <T> Iterable<T>.joinWithNewLines(numNewLines: Int = 1): String = this.joinToString(
        separator = "\n".repeat(numNewLines)
)
