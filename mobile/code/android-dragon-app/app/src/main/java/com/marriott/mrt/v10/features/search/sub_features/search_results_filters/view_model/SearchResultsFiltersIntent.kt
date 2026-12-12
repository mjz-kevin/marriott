package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model

import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.SearchResultsFiltersTab

sealed interface SearchResultsFiltersIntent {
    data object OnCloseClick : SearchResultsFiltersIntent
    data object OnClearAllClick : SearchResultsFiltersIntent
    data object OnShowResultsClick : SearchResultsFiltersIntent
    data object OnFilterChanged : SearchResultsFiltersIntent
    data class OnTabSelected(val tab: SearchResultsFiltersTab) : SearchResultsFiltersIntent
    data class OnCurrencyChanged(val text: String) : SearchResultsFiltersIntent
    data class OnDispatchEvent(val event: SearchResultsFiltersEvents) : SearchResultsFiltersIntent
}

typealias SearchResultsFiltersIntentLambda = (SearchResultsFiltersIntent) -> Unit
