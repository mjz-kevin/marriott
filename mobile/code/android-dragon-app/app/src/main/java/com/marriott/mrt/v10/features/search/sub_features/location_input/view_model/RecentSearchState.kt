package com.marriott.mrt.v10.features.search.sub_features.location_input.view_model

/**
 * View state for the recent search nested view model that holds data for
 * updating the UI with a user's recent searches.
 */
data class RecentSearchState(
        val recentSearchItems: List<RecentSearchItem> = emptyList()
)
