package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

data class CityPickListState(
        val citiesListItems: List<CityItem> = emptyList(),
        val lettersList: List<String> = emptyList(),
        val topCities: List<TopCityItem> = emptyList(),
)
