package com.marriott.mrt.v10.core.util

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.core.util.AuthStatus
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.launch

/**
 * Throttles incoming values for [waitMillis] before emitting [List] of all values collected during that time.
 * All incoming values, including first, are aggregated to a [List], which is then emitted after [waitMillis] has elapsed.
 *
 * After emitting a list, the [Flow] will wait for the next value, which will then start a new
 * aggregation window of [waitMillis].
 */
fun <T> Flow<T>.aggregateAndThrottle(waitMillis: Int): Flow<List<T>> = channelFlow {
    val aggregated = ArrayList<T>()
    var delayedSend: Job? = null

    collect {
        synchronized(this) {
            aggregated.add(it)

            if (delayedSend == null) {
                // Launch new job to wait for [waitMillis] and then send all aggregated values
                delayedSend = launch {
                    delay(waitMillis.toLong())

                    val list = synchronized(this) {
                        delayedSend = null

                        val list = aggregated.toList()
                        aggregated.clear()

                        list
                    }

                    if (list.isNotEmpty()) {
                        send(list)
                    }
                }
            }
        }
    }
}

/**
 * Only returns successful values from flow that are different from previous successes.
 */
fun <T : Any> Flow<LoadingState<T>>.filterSuccessfulValues() =
        this.filter {
            it.isSuccess
        }.mapNotNull {
            it.value()
        }.distinctUntilChanged()

/**
 * current roomFlow will be triggered multiple time when xxxModel being updated
 * this might lead to some collectors(collect by first()) get empty result as the 1st result
 */
fun <T : List<*>> Flow<LoadingState<T>>.filterTerminalListValues(): Flow<LoadingState<T>> =
    this.filter { (it.isSuccess && !it.value().isNullOrEmpty()) || it.isError }.distinctUntilChanged()

/**
 * Only returns successes or failures
 *
 * @param filterDuplicates - filter out subsequent duplicate values from being emitted, defaults to true.
 * Note: false can be used in scenario like forceupdate to receive the response without applying distinctUntilChanged
 */
fun <T : Any> Flow<LoadingState<T>>.filterTerminalValues(
        filterDuplicates: Boolean = true
): Flow<LoadingState<T>> =
        this.filter { it.isSuccess || it.isError }
                .let { if (filterDuplicates) it.distinctUntilChanged() else it }

/**
 * Only returns when a user is signed in
 */
fun <T : Any> Flow<LoadingState<T>>.filterSignedIn(authManager: AuthManager) =
        this.filter {
            authManager.customerIdOrEmpty.isNotEmpty()
        }.distinctUntilChanged()

/**
 * In case, unsigned -> signed in, customerId changes can happen before guest db clear-up.
 * AuthStatus.UserSignedIn happens after db clear-up.
 */
fun <T : Any> Flow<LoadingState<T>>.filterSignedInStatus(authManager: AuthManager) =
    this.filter {
        authManager.signInStatusFlow.value == AuthStatus.UserSignedIn
    }.distinctUntilChanged()

/**
 * Only returns when a user is unsigned
 */
fun <T : Any> Flow<LoadingState<T>>.filterUnsigned(authManager: AuthManager) =
    this.filter {
        authManager.customerIdOrEmpty.isEmpty()
    }.distinctUntilChanged()
