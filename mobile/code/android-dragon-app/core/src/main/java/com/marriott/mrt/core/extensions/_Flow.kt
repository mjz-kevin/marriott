package com.marriott.mrt.core.extensions

import kotlinx.coroutines.flow.Flow

fun <T> Flow<T>.nullable() = this as Flow<T?>
