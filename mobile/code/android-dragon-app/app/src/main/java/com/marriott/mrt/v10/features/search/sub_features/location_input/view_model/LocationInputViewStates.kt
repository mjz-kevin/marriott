package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

/**
 * View States for the [LocationInputViewModel] to handle updating its' view state on change events
 * from the nestedVMs.
 */
enum class LocationInputViewStates {
    SEARCH_QUERY,
    LOCATION_INPUT_SUGGESTIONS,
    NONE
}
