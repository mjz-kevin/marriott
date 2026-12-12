package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

import com.marriott.components.generic_adapter.GenericItem

/**
 * The view state for the location input main view model and location suggestions nested view model.
 */
data class LocationInputState(
        val searchQuery: String = "",
        val locationInputListItems: List<GenericItem> = emptyList(),
        val locationInputOptionItems: List<LocationInputOptionItem> = emptyList(),
        val recentSearchItems: List<RecentSearchItem> = emptyList(),
        val citiesListItems: List<CityItem> = emptyList(),
        val lettersList: List<String> = emptyList(),
        val topImageCityItems: List<UiTopCityItem> = emptyList(),
        val topTextCityItems: List<UiTopCityItem> = emptyList(),
        // enum used to let parent VM know which view to update
        val viewState: LocationInputViewStates = LocationInputViewStates.NONE,
        val isLocationPermissionNotAllowed: Boolean = true,
        val isRecentSearchLoading: Boolean = true,
        val isCityListLoading: Boolean = true,
)
