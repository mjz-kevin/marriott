package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view

import androidx.annotation.StringRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.SearchResultsFiltersContentBaseItem

enum class SearchResultsFiltersTab(
    @param:StringRes val titleResId: Int,
    val sectionKey: String,
) {
    DISPLAY_PREFERENCE(
        titleResId = R.string.SEARCH_FILTER_TAB_DISPLAY_PREFERENCE,
        sectionKey = "section_display_preference",
    ),
    AMENITIES(
        titleResId = R.string.SEARCH_FILTER_TAB_AMENITIES,
        sectionKey = "section_amenities",
    ),
    BRAND(
        titleResId = R.string.SEARCH_FILTER_TAB_BRAND,
        sectionKey = "section_brand",
    ),
}

internal fun List<SearchResultsFiltersContentBaseItem<*>>.sectionStartIndexes(): Map<SearchResultsFiltersTab, Int> {
    val indexes = mutableMapOf<SearchResultsFiltersTab, Int>()
    forEachIndexed { index, item ->
        val key = item.key(index)
        SearchResultsFiltersTab.entries
            .firstOrNull { it.sectionKey == key }
            ?.let { tab -> indexes[tab] = index }
    }
    return indexes
}

internal fun Map<SearchResultsFiltersTab, Int>.tabForFirstVisibleIndex(
    firstVisibleIndex: Int,
): SearchResultsFiltersTab {
    return SearchResultsFiltersTab.entries
        .filter { tab -> this[tab]?.let { startIndex -> firstVisibleIndex >= startIndex } == true }
        .maxByOrNull { tab -> this.getValue(tab) }
        ?: SearchResultsFiltersTab.DISPLAY_PREFERENCE
}
