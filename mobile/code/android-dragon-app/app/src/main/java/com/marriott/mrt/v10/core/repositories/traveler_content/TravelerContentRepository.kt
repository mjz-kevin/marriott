package com.marriott.mrt.v10.core.repositories.traveler_content

import android.location.Location
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapValue
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.daos.traveler_content.TravelerContentDao
import com.marriott.mrt.v10.core.persistence.models.traveler_content.DestinationType
import com.marriott.mrt.v10.core.persistence.models.traveler_content.TravelerDestinationModel
import com.marriott.mrt.v10.core.repositories.MRTModelStateManager
import com.marriott.mrt.v10.core.repositories.cachePolicyNoExpire
import com.marriott.mrt.v10.core.repositories.cachePolicyOneWeek
import com.marriott.mrt.v10.core.repositories.observeList
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Cache Policies for TravelerContentRepository
 */
private val expirePolicy = cachePolicyNoExpire
private val refreshPolicy = cachePolicyOneWeek

@Singleton
class TravelerContentRepository @Inject constructor(
        private val travelerContentDao: TravelerContentDao,
        private val travelerContentBuilder: TravelerContentBuilder,
        private val mrtModelStateManager: MRTModelStateManager,
) {

    /**
     * Get traveler destination for current property
     * @param countryCode the country code of the property
     * @param regionCode the region or state code
     * @param latitude the latitude of the property
     * @param longitude the longitude of the property
     *
     * returns the [TravelerDestinationModel] if there is a match or null
     */
    suspend fun getTravelerDestination(
            countryCode: String,
            regionCode: String?,
            latitude: Double?,
            longitude: Double?,
    ): LoadingState<TravelerDestinationModel?> =
            mrtModelStateManager.mrtModelStateList(
                    sort = { it },
                    model = {
                        travelerContentDao.getTravelerDestinations(countryCode.getOrDefault())
                    },
                    modelBuilder = {
                        travelerContentBuilder.build()
                    },
                    persist = {
                        travelerContentDao.insert(it)
                    },
                    cacheKey = countryCode + "TravelerDestination"
            ).observeList(expirePolicy, refreshPolicy, null)
                    .first { it is LoadingState.Success || it is LoadingState.Error }
                    .mapValue { destList ->
                        destList.firstOrNull { destModel ->
                            destModel.isValidDestinationForProperty(
                                    countryCode,
                                    regionCode,
                                    latitude,
                                    longitude
                            )
                        }
                    }

    /**
     * Check if destination is a City or Country. City should take priority
     *
     * If destination is a city then check if its within the radius of the current property
     * If destination is in a province/state check if matches region code.
     * If destination is a county and country code matches.
     * else no match
     */
    private fun TravelerDestinationModel.isValidDestinationForProperty(
            countryCode: String,
            regionCode: String?,
            latitude: Double?,
            longitude: Double?,
    ): Boolean = when {
        destinationType == DestinationType.CITY && latitude != null && longitude != null -> {
            isWithinRadius(
                    originLat = latitude.getOrDefault(),
                    originLong = longitude.getOrDefault(),
                    destLat = this.latitude.getOrDefault(),
                    destLong = this.longitude.getOrDefault(),
                    radius = searchRadius.getOrDefault().toFloat()
            )
        }

        destinationType == DestinationType.REGION -> {
            this.regionCode.equals(regionCode, true)
        }

        else -> {
            countryCode.equals(this.countryCode, true)
        }
    }

    /**
     * City based traveler destinations should always be prioritized over country based destinations.
     * If the destination is a city, calculate the distance between the property and the latitude and longitude
     * Android’s Location class can be used to calculate this.
     */
    private fun isWithinRadius(
            originLat: Double,
            originLong: Double,
            destLat: Double,
            destLong: Double,
            radius: Float
    ): Boolean {
        val originLocation = Location(null).apply {
            latitude = originLat
            longitude = originLong
        }
        val destLocation = Location(null).apply {
            latitude = destLat
            longitude = destLong
        }
        val distanceInMeters = originLocation.distanceTo(destLocation)
        return distanceInMeters <= radius
    }
}
