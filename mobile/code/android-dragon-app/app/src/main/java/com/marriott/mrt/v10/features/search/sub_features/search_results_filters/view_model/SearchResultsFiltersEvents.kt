package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model

/**
 * To handle the events related to between SearchResultsFiltersFragment and SearchResultsFiltersViewModel.kt
 */
sealed class SearchResultsFiltersEvents {
    object NavigateBack : SearchResultsFiltersEvents()
}
