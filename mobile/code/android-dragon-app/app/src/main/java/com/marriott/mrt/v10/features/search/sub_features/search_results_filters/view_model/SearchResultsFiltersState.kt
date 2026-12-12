package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model

import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.SearchResultsFiltersTab
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.SearchResultsFiltersContentBaseItem

data class SearchResultsFiltersState(
    val selectedTab: SearchResultsFiltersTab = SearchResultsFiltersTab.DISPLAY_PREFERENCE,
    val filterSections: List<SearchResultsFiltersContentBaseItem<*>> = emptyList(),
    val showResultsButtonText: String = "",
    val isButtonLoading: Boolean = false,
)
