package com.marriott.mrt.v10.core.repositories.search

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.v10.core.persistence.daos.search.LocationDao
import com.marriott.mrt.v10.core.persistence.daos.search.SearchLocationDao
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.search.LocationModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchLocationsModel
import com.marriott.mrt.v10.core.repositories.CachePolicy
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyOneWeek
import com.marriott.mrt.v10.core.repositories.cachePolicyTwentyFourHours
import com.marriott.mrt.v10.core.util.DeviceUtils
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Generic Policies for SearchRepository
 */
private val expirePolicy = cachePolicyOneWeek
private val refreshPolicy = cachePolicyTwentyFourHours

/**
 * This observer should used when we need to fetch the information about Locations in the Search / Booking flow
 */
fun <T : BaseModel> MRTModelState<T>.observeLocation(
        hasExpired: CachePolicy = expirePolicy,
        shouldRefresh: CachePolicy = refreshPolicy
): Flow<LoadingState<T>> = observe(hasExpired, shouldRefresh)

/**
 * Repository that provides accessors and modifiers for search suggestions path data
 */
@Singleton
class SearchRepository @Inject constructor(
        private val searchLocationDao: SearchLocationDao,
        private val locationDao: LocationDao,
        private val searchLocationBuilder: SearchLocationBuilder,
        private val mrtModelStateManager: MRTModelStateManager
) {
    private var mSessionId: String = DeviceUtils.getUniqueIdentifier()

    /**
     * Returns a [MRTModelState] wrapping the [SearchLocationsModel] found for [searchQueryText].
     */
    fun getSearchLocations(searchQueryText: String): MRTModelState<SearchLocationsModel> =
            mrtModelStateManager.mrtModelState(
                    model = { searchLocationDao.searchLocationFlow(searchQueryText) },
                    modelBuilder = {
                        searchLocationBuilder.buildSearchLocations(searchQueryText, mSessionId)
                    },
                    persist = { searchLocationDao.insert(it) },
                    cacheKey = "$searchQueryText SearchLocationsModel"
            )

    /**
     * Returns a [MRTModelState] wrapping the [LocationModel] found for [placeId].
     */
    fun getLocation(placeId: String, locationName: String): MRTModelState<LocationModel> =
            mrtModelStateManager.mrtModelState(
                    model = { locationDao.locationFlow(placeId) },
                    modelBuilder = {
                        searchLocationBuilder.buildLocations(it, placeId, locationName, mSessionId)
                    },
                    persist = { locationDao.insert(it) },
                    cacheKey = "$placeId LocationModel"
            )

    /**
     * Refreshes the [mSessionId] by generating a new random UUID.
     */
    fun refreshSearchLocationSessionID() {
        mSessionId = DeviceUtils.getUniqueIdentifier()
    }
}
