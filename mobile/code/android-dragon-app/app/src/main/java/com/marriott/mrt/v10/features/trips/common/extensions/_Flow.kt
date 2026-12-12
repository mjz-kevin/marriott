package com.marriott.mrt.v10.features.trips.common.extensions

import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.conflate
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.transform

/**
 * Throttles the latest value emitted by the [Flow] based on a specified delay.
 *
 * This extension function emits the most recent value from the [Flow] after a delay based on
 * the [shouldThrottle] condition. If multiple values are emitted during the delay period,
 * only the last value will be emitted.
 *
 * @param threshold The throttle threshold in milliseconds
 * @param shouldThrottle Determines whether the value should be throttled.
 * All values are throttled by default
 */
fun <T> Flow<T>.throttleLatest(
        threshold: Long,
        shouldThrottle: (T) -> Boolean = { true }
): Flow<T> = distinctUntilChanged().conflate().transform { value ->
    if (shouldThrottle(value)) {
        delay(threshold)
    }
    emit(value)
}
