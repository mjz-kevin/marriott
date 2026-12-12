package com.marriott.mrt.v10.core.repositories

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onSubscription
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * Class meant to be the next Iteration of ModelState currently found within ModelObserver.
 * MRTModelState takes in functions to get cached data, retrieve new data, and persist data to the
 * cache. This class manages orchestrating calls between multiple callers, so that if
 * multiple locations in the app are referencing the same data that we only have one MRTModelState
 * representing that same data. As such, the data should stay in sync and should be sure that
 * multiple API calls and Room Collections are not made to the same set of data.
 *
 * This is the Base Representation of this class for the most basic implementations and is extend for
 * additional features such as MRTCustomerModelState and more.
 */
open class MRTModelState<T>(
        private val model: () -> Flow<T?>,
        private val modelBuilder: suspend (existingModel: T?) -> Either<T, ApiError>,
        private val persist: suspend (T) -> Unit
) {
    /**
     * Managed jobs to ensure that if the network or room collections are active
     * that we don't trigger any new ones and rather rely on the existing ones.
     */
    protected var roomJob: Job? = null
    protected var networkJob: Job? = null
    private var scopeManager: Job? = null

    //do not access directly. Use scope() function to ensure scope provided is active.
    private var _scope: CoroutineScope? = null

    protected val localState = MutableStateFlow<LoadingState<T>>(LoadingState.Loading(null))

    /**
     * Provides direct access to what the current value is without triggering any new work.
     */
    val currentValue: LoadingState<T>
        get() = localState.value

    companion object {
        private const val SCOPE_TIME_OUT = 5000L
    }

    /**
     * Trigger the ModelState work to happen. If an API call or Data collection is needed,
     * it will start here. Function returns instantly with the active StateFlow object that
     * can be observed for updates from model and network providers.
     */
    open fun observe(
            hasExpired: ExpiryPolicy<T>,
            shouldRefresh: ExpiryPolicy<T>
    ): Flow<LoadingState<T>> {
        //Skip local filtering if the initial value is in loading state
        var hasLocalFilter = localState.value.isLoading

        return localState.onSubscription {
            manageScope()
            observeInternal(hasExpired, shouldRefresh)
        }.filter { loadingState ->
            /*
             * This filter here ensures that the first element out of the collection
             * won't be expired based on the observation expiration function provided. This can
             * happen since the StateFlow that the caller will be collecting on may already be hot.
             * If the caller were to collect on the hot flow, it could mean they see data that their
             * expiration policy deems as expired. As such, we want to prevent that by filtering out
             * hot data that may be considered expired by the newly added collector. We only need
             * to filter this one time per new collector
             *
             * If the data is expired, the trigger for new network calls will happen in the
             * onSubscription function.
             */
            val doNotFilter: Boolean
            /*
             * We do not want to filter for expired as the value from loading state could
             * still be valid based on the passed in expiration policy. This can happen when we were previously
             * using a more stringent expiration policy.
             * Example: Performing a force refresh (which marks the model as expired and needs refreshing)
             * that created an error, and on this new subscription we are using a No Expiration policy.
             * We should allow the logic below to perform the filtering instead of relying on the
             * `isValueExpired` in the Error loading state.
             */
            val model = loadingState.value(filterExpired = false)

            /*
             * hasLocalFilter will be true if the initial state on subscription is in loading state or
             * the state being filtered is not the first element of the collection
             */
            if (hasLocalFilter) {
                doNotFilter = true
            } else {
                /*
                 * This condition is executed only when the initial state is either successful or error.
                 * We no longer want to filter any subsequent calls by setting hasLocalFilter to true.
                 */
                hasLocalFilter = true
                doNotFilter = when {
                    model != null -> {
                        /*
                         * If the model is not null, we know the initial state is success.
                         * Filter model out if expired.
                         */
                        !hasExpired(model)
                    }

                    loadingState.isError && loadingState.getApiError() != null ->
                        /*
                         * If the model is a failure and has an API error, filter out result.
                         */
                        false

                    else -> {
                        /*
                         * Reaching here the initial state is failure with no error.
                         * Do not filter as this is the default state for a user not logged in
                         */
                        true
                    }
                }
            }

            doNotFilter
        }
    }

    /**
     * Force a fresh reload of any data present. Simply passes a cache policy
     * indicating that the data is expired.
     */
    fun forceUpdate() {
        if (localState.subscriptionCount.value > 0) {
            observeInternal({ true }, { true })
        }
    }

    protected open fun roomFlow() = model().map {
        it?.let { LoadingState.Success(it) }
                ?: LoadingState.Loading(null)
    }

    private fun observeInternal(
            hasExpired: ExpiryPolicy<T>,
            shouldRefresh: ExpiryPolicy<T>
    ) {
        //Start Room Collection if its not already running.
        if (roomJob?.isActive != true) {
            roomJob = scope()?.launch {
                collectRoomFlow(hasExpired, shouldRefresh)
            }
        } else if (!localState.value.isLoading) {
            /*
         on demand trigger to be ran when Room is already active. So that each observe can
         have its own running job. Since the RoomFlow may already be running if this is the
         second or later caller, This allows for those callers to provide their own implementation
         of expiration and refresh triggers.
             */

            localState.value.let {
                //only run block if StateFlow has something because that would mean its already passed the collection filter above once.
                val model = it.value(filterExpired = false)
                when {
                    model == null || hasExpired(model) -> {
                        triggerNetworkJob(model, true)
                    }

                    shouldRefresh(model) -> {
                        triggerNetworkJob(model, false)
                    }
                }
            }
        }
    }

    protected open fun triggerNetworkJob(existingModel: T?, forceRefresh: Boolean) {
        if (networkJob?.isActive == true) {
            return
        }

        networkJob = scope()?.launch {
            if (forceRefresh) {
                localState.value = LoadingState.Loading(null)
            }

            when (val result = buildModel(existingModel)) {
                is Either.Success -> {
                    addDefaultData(result.value)
                    persist(result.value)//Persist will update room which then updates state flow
                }

                is Either.Failure -> {
                    localState.value = LoadingState.Error(
                            value = existingModel,
                            isValueExpired = forceRefresh,
                            error = result.reason,
                            currentTime = System.currentTimeMillis()
                    )
                }
            }
        }
    }

    /**
     * Called to collect the room data and emit it. Called from ObserveInternal.
     */
    private suspend fun collectRoomFlow(
            hasExpired: ExpiryPolicy<T>,
            shouldRefresh: ExpiryPolicy<T>
    ) {
        var isFirstValueAfterSubscription = true
        roomFlow().collect { roomResult ->
            val model = roomResult.value()
            // Used to determine if we need to refresh the model AFTER emitting the room result to the stateflow
            var refreshAfterEmitting = model == null
            // We only need to validate cache for the first value that comes after collection started
            // because any future values emitted from room will be fresh.
            if (isFirstValueAfterSubscription) {
                isFirstValueAfterSubscription = false
                if (model == null || hasExpired(model)) {
                    //We don't have data or model is expired, trigger network job.
                    triggerNetworkJob(model, true)
                    //Return as we don't want to emit when we have no data or it's expired.
                    return@collect
                } else {
                    //We are here because the model is not null and the content is not expired
                    refreshAfterEmitting = shouldRefresh(model)
                }
            }

            //Update the StateFlow object which is what is being collected by caller
            localState.value = roomResult

            //Trigger network job if model needs to be refreshed
            if (refreshAfterEmitting) {
                triggerNetworkJob(model, false)
            }
        }
    }

    /**
     * Attempts to call modelBuilder and handles the exceptions
     */
    private suspend fun buildModel(existingModel: T?): Either<T, ApiError> {
        return try {
            modelBuilder(existingModel)
        } catch (ce: CancellationException) {
            if (existingModel != null) {
                // A refresh was requested but the job was cancelled.
                // Since data is still good, leave it as a success.
                Either.Success(existingModel)
            } else {
                Either.Failure(ApiError(message = ce.message))
            }
        } catch (e: Exception) {
            Either.Failure(ApiError(message = e.message))
        }
    }

    /**
     * Adds default data to the successful response
     */
    private fun addDefaultData(data: T) {
        if (data is BaseModel) {
            (data as? BaseModel)?.addDefaultModelData()
        } else if (data is List<*>) {
            (data as? List<*>)?.forEach {
                (it as? BaseModel)?.addDefaultModelData()
            }
        }
    }

    /**
     * State Scope Management. This will ensure that as long as one of the consumers of
     * the MRTModelState class has an active scope then our managed coroutine here can
     * keep running as well.
     */
    private fun manageScope() {
        if (scopeManager?.isActive != true) {
            scopeManager = scope()?.launch {
                localState.subscriptionCount.collectLatest {
                    //cancel coroutine
                    if (it == 0) {
                        //give some time for any clean up work or new stuff to be re-attached.
                        delay(SCOPE_TIME_OUT)
                        _scope?.cancel()
                    }
                }
            }
        }
    }

    protected fun scope(): CoroutineScope? {
        if (localState.subscriptionCount.value == 0) {
            return null
        }

        if (_scope?.isActive != true) {
            //null or false, create new active scope
            _scope = CoroutineScope(Dispatchers.IO)
        }

        return _scope
    }

    /**
     * To be called only by those clearing out the jobs that may  be active. Should
     * only be used by the MRTModelStateManager.
     */
    internal fun cancelAllActiveJobs() {
        try {
            _scope?.cancel()
            scopeManager?.cancel()
            networkJob?.cancel()
            roomJob?.cancel()
            _scope = null
            networkJob = null
            roomJob = null
            scopeManager = null
        } catch (e: Exception) {
            TLogger.e("Model State", "Encryption failed: ${e.message}")
        }

    }
}

/**
 * Helper function for observing a list of values from a [MRTModelState] with an expected size and
 * default cache expiry values.
 *
 * Observing a list requires expected size to be known, otherwise an empty list can be deemed valid.
 */
fun <T : List<U>, U : BaseModel> MRTModelState<T>.observeList(
        hasExpired: ExpiryPolicy<U> = cachePolicySixHours,
        shouldRefresh: ExpiryPolicy<U> = cachePolicyFifteenMinutes,
        expectedSize: Int?
): Flow<LoadingState<T>> {
    val hasItemsMissing: (List<U>) -> Boolean = { expectedSize != null && expectedSize != it.size }

    return observe(
            hasExpired = { it.isEmpty() || hasItemsMissing(it) || it.any(hasExpired) },
            shouldRefresh = { it.isEmpty() || hasItemsMissing(it) || it.any(shouldRefresh) }
    )
}

/**
 * Helper function for observing a value from a [MRTModelState] with default cache expiry values.
 */
fun <T : BaseModel> MRTModelState<T>.observe(): Flow<LoadingState<T>> {
    return observe(
            hasExpired = cachePolicySixHours,
            shouldRefresh = cachePolicyFifteenMinutes
    )
}

/**
 * Helper function for observing a value from a [MRTModelState] with no caching.
 */
fun <T : BaseModel> MRTModelState<T>.observeNoCache(): Flow<LoadingState<T>> {
    return observe(
            hasExpired = { true },
            shouldRefresh = { true }
    )
}
