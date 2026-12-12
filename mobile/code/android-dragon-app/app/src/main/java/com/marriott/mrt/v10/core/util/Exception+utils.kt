package com.marriott.mrt.v10.core.util

/**
 * Get a error string from an [Exception].
 */
fun getErrorMessage(e: Exception) = e.localizedMessage ?: e.message ?: e.toString()
