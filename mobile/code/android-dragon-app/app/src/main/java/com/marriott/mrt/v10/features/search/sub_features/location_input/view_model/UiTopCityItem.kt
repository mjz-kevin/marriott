package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

data class UiTopCityItem(
        val cityName: String,
        val imageUrl: String? = null
) {
    val key: Int = cityName.hashCode()
}
