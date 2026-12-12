package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

/**
 * The title contains city local name displayed on China city pick list page
 * @param letter letter
 * @param localName the locale city name
 * @param itemContentDescription It is the content description of the first item in every letter list
 * @param latitude: Property location Latitude
 * @param longitude: Property location Longitude
 * @param onItemClick function called when click the item of the city
 */
data class CityItem(
        val letter: String,
        val localName: String,
        val itemContentDescription: String,
        val latitude: Double,
        val longitude: Double,
        val onItemClick: (CityItem) -> Unit
)