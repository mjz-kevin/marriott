package com.marriott.mrt.core.extensions

/**
 * function that takes any object and casts it to the type provided using an optional Cast. This
 * is no different than doing a myObj as? Type yourself but it eats unchecked cast lint warnings
 * Use this when those warnings can't be avoided.
 */
inline fun <reified T : Any> Any?.optionalCast(): T? = this as? T

/**
 * Helper extension function to return a hash string representing this object.
 */
fun Any?.hashString(): String = this.hashCode().toString()
