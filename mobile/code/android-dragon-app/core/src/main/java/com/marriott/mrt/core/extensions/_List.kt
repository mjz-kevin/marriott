package com.marriott.mrt.core.extensions

/**
 * Converts a List<T?>? to List<T>
 */
fun <T> List<T?>?.getOrEmpty(): List<T> = this?.mapNotNull { it } ?: emptyList()

/**
 * Converts an empty list to null, otherwise returns the list.
 */
fun <T> List<T>.emptyToNull(): List<T>? = this.ifEmpty { null }

/**
 * Utility function to determine if list contains a string.
 *
 * @param s - string to match
 * @param ignoreCase - if casing should be ignored
 */
fun List<String>.contains(s: String, ignoreCase: Boolean = false): Boolean = any { it.equals(s, ignoreCase) }

/**
 * Utility function to determine if all items are equal. They are placed in a
 * set which can't have duplicates, then if the set list only has one item,
 * then we know they were all presumed equal.
 */

fun <T> List<T>.allEqual(): Boolean = this.toSet().size == 1

/**
 * Utility function that takes in an old item and if found in the list replaces it with the new item.
 */
fun <E> Iterable<E>.replace(old: E, new: E) = map { if (it == old) new else it }

fun <T> List<T>.indexOf(predicate: (T) -> Boolean): Int? = this.indexOfFirst(predicate).let {
    if (it < 0) {
        null
    } else {
        it
    }
}