package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.SearchResultsFiltersTab
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

/**
 * Zero-visual-weight LazyColumn item that marks a filter tab section boundary.
 * Tab clicks scroll to the first content item after this anchor so the 1.dp
 * spacer is not used as the visible scroll target.
 */
class FilterSectionAnchorTileListItem(
    val tab: SearchResultsFiltersTab,
) : SearchResultsFiltersContentBaseItem<Unit>() {

    override fun buildInitialState() = Unit

    override val contentType: Any = "section_anchor"

    override fun key(index: Int): Any = tab.sectionKey

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp),
        )
    }
}
