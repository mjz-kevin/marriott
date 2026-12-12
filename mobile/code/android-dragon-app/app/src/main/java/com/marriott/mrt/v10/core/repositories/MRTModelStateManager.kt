@file:OptIn(ExperimentalCoroutinesApi::class)

package com.marriott.mrt.v10.core.repositories

import android.util.LruCache
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.optionalCast
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.awaitCancellation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.mapLatest
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * This class is responsible for holding a weak reference to active MRTModelState objects.
 * All users of MRTModelState should gain reference to their instance through this manager.
 * This ensures that models that are already active with a specified key will be returned instead of
 * a new one being created.
 */
class MRTModelStateManager @Inject constructor(
        private val authManager: AuthManager,
        applicationScope: CoroutineScope
) {

    private val activeStates = LruCache<String, MRTModelState<*>>(25)

    init {
        applicationScope.launch {
            //awaiting cancellation and cleaning everything up.
            try {
                awaitCancellation()
            } finally {
                clearCache()
            }
        }
    }

    /**
     * This function is the main instantiation function for the basic MRTModelState. If found in the
     * cache, an existing MRTModelState will be returned to the caller. This provides access to a
     * shared resource instead of recreating new ones everywhere.
     *
     * @param model -> typically a room Flow accessor for providing cached data.
     * @param modelBuilder -> Typically a suspend function for getting fresh data from network
     * @param persist -> Typically a suspend function where the data can be saved to wherever Model function is coming from
     * @param cacheKey -> Unique key for this state. If this is a state with custom params such as an ID, use that - for example Property Code
     */
    fun <T : BaseModel> mrtModelState(
            model: () -> Flow<T?>,
            modelBuilder: suspend (existingModel: T?) -> Either<T, ApiError>,
            persist: suspend (T) -> Unit,
            cacheKey: String
    ): MRTModelState<T> {
        val cachedState: MRTModelState<T>? = activeStates[cacheKey].optionalCast()

        return cachedState ?: MRTModelState(
                model = model,
                modelBuilder = modelBuilder,
                persist = persist
        ).also {
            //store for later use
            activeStates.put(cacheKey, it)
        }
    }

    /**
     * This function is the main instantiation function for the MRTModelState when expecting a list of items.
     * If found in the cache, an existing MRTModelState will be returned to the caller. This provides
     * access to a shared resource instead of recreating new ones everywhere. When using a list,
     * the MRTModelState will check each item to see if any of the items are expired or need refreshed
     * and will use that as the trigger for the modelBuilder calls
     *
     * @param sort -> How you would like the list sorted from the modelBuilder and model functions
     * @param model -> typically a room Flow accessor for providing cached data.
     * @param modelBuilder -> Typically a suspend function for getting fresh data from network
     * @param persist -> Typically a suspend function where the data can be saved to wherever Model function is coming from
     * @param cacheKey -> Unique key for this state. If this is a state with custom params such as an ID, use that - for example Property Code
     */
    fun <T : BaseModel> mrtModelStateList(
            sort: (List<T>) -> List<T>,
            model: () -> Flow<List<T>>,
            modelBuilder: suspend (existingModel: List<T>?) -> Either<List<T>, ApiError>,
            persist: suspend (List<T>) -> Unit,
            cacheKey: String
    ): MRTModelState<List<T>> {
        val cachedState: MRTModelState<List<T>>? = activeStates[cacheKey].optionalCast()

        return cachedState ?: MRTModelState(
                model = {
                    model().mapLatest {
                        sort(it.toList())
                    }
                }, //wrapper to provide sorting - copying list to avoid concurrent modification issues
                modelBuilder = {
                    modelBuilder(it?.toList()).mapSuccess(
                            sort
                    )
                }, //wrapper to provide sorting
                persist = persist
        ).also {
            //store for later use
            activeStates.put(cacheKey, it)
        }
    }

    /**
     * This function is the main instantiation function for the basic MRTCustomerModelState.
     * If found in the cache, an existing MRTModelState will be returned to the caller. This provides access to a
     * shared resource instead of recreating new ones everywhere. The MRTCustomerModelState should be
     * used anytime you need to clear data and reset it when the user's auth status changes.
     *
     * @param model -> typically a room Flow accessor for providing cached data.
     * @param modelBuilder -> Typically a suspend function for getting fresh data from network
     * @param persist -> Typically a suspend function where the data can be saved to wherever Model function is coming from
     * @param cacheKey -> Unique key for this state. If this is a state with custom params such as an ID, use that - for example Property Code
     */
    fun <T : BaseModel> mrtCustomerModelState(
            model: (customerId: String) -> Flow<T?>,
            modelBuilder: suspend (existingModel: T?, customerId: String) -> Either<T, ApiError>,
            persist: suspend (T) -> Unit,
            cacheKey: String
    ): MRTCustomerModelState<T> = mrtCustomerModelStateNoBase(
            model = model,
            modelBuilder = modelBuilder,
            persist = persist,
            cacheKey = cacheKey
    )

    /**
     * This function is the main instantiation function for the basic MRTCustomerModelState without BaseModel constraint.
     * If found in the cache, an existing MRTModelState will be returned to the caller. This provides access to a
     * shared resource instead of recreating new ones everywhere. The MRTCustomerModelState should be
     * used anytime you need to clear data and reset it when the user's auth status changes.
     *
     * @param model -> typically a room Flow accessor for providing cached data.
     * @param modelBuilder -> Typically a suspend function for getting fresh data from network
     * @param persist -> Typically a suspend function where the data can be saved to wherever Model function is coming from
     * @param cacheKey -> Unique key for this state. If this is a state with custom params such as an ID, use that - for example Property Code
     */
    fun <T> mrtCustomerModelStateNoBase(
            model: (customerId: String) -> Flow<T?>,
            modelBuilder: suspend (existingModel: T?, customerId: String) -> Either<T, ApiError>,
            persist: suspend (T) -> Unit,
            cacheKey: String
    ): MRTCustomerModelState<T> {
        val cachedState: MRTCustomerModelState<T>? = activeStates[cacheKey].optionalCast()

        return cachedState ?: MRTCustomerModelState(
                model = model,
                authManager = authManager,
                modelBuilder = modelBuilder,
                persist = persist
        ).also {
            activeStates.put(cacheKey, it)
        }
    }

    /**
     * This function is the main instantiation function for the MRTCustomerModelState when expecting a list of items.
     * If found in the cache, an existing MRTModelState will be returned to the caller. This provides
     * access to a shared resource instead of recreating new ones everywhere. When using a list,
     * the MRTCustomerModelState will check each item to see if any of the items are expired or need refreshed
     * and will use that as the trigger for the modelBuilder calls The MRTCustomerModelState should be
     * used anytime you need to clear data and reset it when the user's auth status changes.
     *
     * @param sort -> How you would like the list sorted from the modelBuilder and model functions
     * @param model -> typically a room Flow accessor for providing cached data.
     * @param modelBuilder -> Typically a suspend function for getting fresh data from network
     * @param persist -> Typically a suspend function where the data can be saved to wherever Model function is coming from
     * @param cacheKey -> Unique key for this state. If this is a state with custom params such as an ID, use that - for example Property Code
     */
    fun <T : BaseModel> mrtCustomerModelStateList(
            sort: (List<T>) -> List<T>,
            model: (customerId: String) -> Flow<List<T>>,
            modelBuilder: suspend (existingModel: List<T>?, customerId: String) -> Either<List<T>, ApiError>,
            persist: suspend (List<T>) -> Unit,
            cacheKey: String
    ): MRTCustomerModelState<List<T>> {
        val cachedState: MRTCustomerModelState<List<T>>? = activeStates[cacheKey].optionalCast()

        return cachedState ?: MRTCustomerModelState(
                model = { customerId ->
                    model(customerId).mapLatest {
                        sort(
                                it.toList()
                        )
                    }
                }, //wrapper to provide sorting
                authManager = authManager,
                modelBuilder = { existingModel, customerId ->
                    modelBuilder(existingModel?.toList(), customerId).mapSuccess(sort)
                }, //wrapper to provide sorting
                persist = persist
        ).also {
            //store for later use
            activeStates.put(cacheKey, it)
        }
    }

    fun clearCache() {
        activeStates.snapshot().values.forEach {
            it.cancelAllActiveJobs()
        }
        activeStates.evictAll()
    }

    fun removeCache(cacheKey: String) {
        activeStates.remove(cacheKey)
    }

}
