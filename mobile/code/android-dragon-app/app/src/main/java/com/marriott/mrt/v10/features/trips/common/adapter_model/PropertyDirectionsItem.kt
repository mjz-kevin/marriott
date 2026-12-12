package com.marriott.mrt.v10.features.trips.common.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Property Directions appears on a few screens.
 * @param title: Accounts for the different title various
 * @param address: Property address
 * @param phoneNumber: Property phone number
 * @param brandCode: Property BrandCode - Appears as a color
 * @param latitude: Property location Latitude
 * @param longitude: Property location Longitude
 * @param displayMap: Determines if map should display on tile
 * @param brandLogo: Property brand's logo
 */
class PropertyDirectionsItem(
        val title: String,
        val address: String,
        val phoneNumber: String,
        val brandCode: String,
        val latitude: Double,
        val longitude: Double,
        val displayMap: Boolean,
        val brandLogo: Int,
        val countryCode: String,
        private val sectionMatcher: Int? = null,
        private val actions: PropertyDirectionsCallback
) : GenericItem() {

    override fun getLayoutId(): Int = R.layout.trips_item_property_directions_10
    override fun getHeaderLayoutId(): Int? = sectionMatcher?.let {
        R.layout.platform_item_divider_header_10
    }

    override fun sectionMatcher(): Int = sectionMatcher ?: super.sectionMatcher()
    override fun getItemActionCallback(): GenericItemActionCallback = actions
}

interface PropertyDirectionsCallback : GenericItemActionCallback {
    fun getDirections(lat: Double, long: Double, countryCode: String)
    fun dialPhoneNumber(phoneNumber: String)
}
