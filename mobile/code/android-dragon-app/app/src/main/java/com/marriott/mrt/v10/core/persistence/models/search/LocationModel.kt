package com.marriott.mrt.v10.core.persistence.models.search

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.location.LocationSuccess
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.repositories.search.SearchLocationBuilder
import com.marriott.mrt.v10.core.util.CityUtils
import com.marriott.mrt.v10.features.booking.sub_features.search_location.view_model.adapter_model.SearchLocationChip
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel

/**
 * Model used to display individual location model details.
 */
@Entity
data class LocationModel(
        @PrimaryKey val locationPrimaryKey: String,
        val locationName: String,
        val latitude: Double? = null,
        val longitude: Double? = null,
        val distance: Double? = null,
        val propertyCode: String? = null,
        val countryCode: String? = null,
        val stateCode: String? = null,
        val city: String? = null,
        val isCurrentLocation: Boolean = false,
        val shouldSaveToRecentSearches: Boolean = true,
        val isCountrySearch: Boolean = false,
        val isStateSearch: Boolean = false,
        val isAirportSearch: Boolean = false,
        var isAutoSuggestion: Boolean = false,
        var isCityPickList: Boolean = false,
        val destinationType: String? = null
) : BaseModel(currentModelVersion = 1) {

    companion object {
        fun buildNearby(
                location: LocationSuccess,
                contentResolver: MRTContentResolver
        ): LocationModel {
            return buildNearby(location.latitude, location.longitude, contentResolver)
        }

        fun buildNearby(
                latLng: Pair<Double, Double>,
                contentResolver: MRTContentResolver
        ): LocationModel {
            return buildNearby(latLng.first, latLng.second, contentResolver)
        }

        private fun buildNearby(
                latitude: Double,
                longitude: Double,
                contentResolver: MRTContentResolver
        ): LocationModel {
            return LocationModel(
                    locationPrimaryKey = SearchLocationChip.NEARBY.name,
                    locationName = contentResolver.getString(R.string.CURRENT_LOCATION),
                    latitude = latitude,
                    longitude = longitude,
                    distance = SearchLocationBuilder.SMART_DESTINATION_ACTUAL_RADIUS,
                    isCurrentLocation = true
            )
        }

        fun getDefaultCityLocation(
                preLoadPropertyModels: List<PreLoadPropertyModel>,
                contentResolver: MRTContentResolver
        ): LocationModel? {
            val defaultCity = preLoadPropertyModels.firstOrNull {
                it.chinaCityName == contentResolver.getString(R.string.HOME_HEADER_LOCATION_DEFAULT_CITY)
            }
            return defaultCity?.let {
                LocationModel(
                        locationPrimaryKey = CityUtils.getChinaDestinationPrimaryKey(it.chinaCityName),
                        locationName = it.chinaCityName,
                        latitude = it.getLatLon()?.first,
                        longitude = it.getLatLon()?.second,
                        isCityPickList = true,
                )
            }
        }
    }

    fun isNearby(): Boolean {
        return locationPrimaryKey == SearchLocationChip.NEARBY.name
    }
}
