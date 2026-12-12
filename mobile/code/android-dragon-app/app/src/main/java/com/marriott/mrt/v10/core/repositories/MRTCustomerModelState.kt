@file:OptIn(ExperimentalCoroutinesApi::class)

package com.marriott.mrt.v10.core.repositories

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.util.AuthManager
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf

/**
 * Class meant to be the next Iteration of CustomerModelState currently found within ModelObserver.
 * MRTCustomerModelState takes in functions to get cached data, retrieve new data, and persist data to the
 * cache all while managing refreshes during a user's session. This way when user log in or log out,
 * new refreshes run. This class manages orchestrating calls between multiple callers, so that if
 * multiple locations in the app are referencing the same data that we only have one MRTModelState
 * representing that same data. As such, the data should stay in sync and should be sure that
 * multiple API calls and Room Collections are not made to the same set of data.
 */
class MRTCustomerModelState<T>(
        private val model: (customerId: String) -> Flow<T?>,
        private val authManager: AuthManager,
        private val modelBuilder: suspend (existingModel: T?, customerId: String) -> Either<T, ApiError>,
        persist: suspend (T) -> Unit
) : MRTModelState<T>(
        { model(authManager.customerIdOrEmpty) },
        { existingModel -> modelBuilder(existingModel, authManager.customerIdOrEmpty) },
        persist
) {

    private var lastObservedCustomerId: String? = null

    override fun roomFlow() = authManager.customerIdFlow
            //filter empty because we don't want or need room to run without auth id.
            .filter { it.isNotEmpty() }
            //flatmap back the room flow
            .flatMapLatest {
                super.roomFlow()
            }

    override fun observe(
            hasExpired: ExpiryPolicy<T>,
        shouldRefresh: ExpiryPolicy<T>
    ): Flow<LoadingState<T>> {
        return authManager.customerIdFlow
                //flatmap the latest content. This will ensure base "onSubscribe" is re-hit after signing in and out
                .flatMapLatest {
                    //gets hit any time customerId is changed
                    if (it != lastObservedCustomerId) {
                        // user has changed - cancel any jobs that were running for any previous user
                        lastObservedCustomerId = it
                        networkJob?.cancel()
                        roomJob?.cancel()
                    }

                    if (it.isEmpty()) {
                        localState.value = LoadingState.Loading(null)
                        //default to error when the user isn't logged in.
                        flowOf(LoadingState.Error(null))
                    } else {
                        super.observe(hasExpired, shouldRefresh)
                    }
                }
    }

    override fun triggerNetworkJob(existingModel: T?, forceRefresh: Boolean) {
        //we don't trigger network jobs if we aren't signed in. Should never happen, but extra protection.
        authManager.customerId?.let {
            super.triggerNetworkJob(existingModel, forceRefresh)
        }
    }
}
