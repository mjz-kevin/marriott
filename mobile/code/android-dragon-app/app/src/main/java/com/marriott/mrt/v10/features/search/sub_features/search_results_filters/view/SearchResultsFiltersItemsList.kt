package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterAmenityChip
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterRangeSliderTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterSliderTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterToggleTileContent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterToggleTileState
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.SearchResultsFiltersContentBaseItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Composable
internal fun SearchResultsFiltersItemsList(
    items: List<SearchResultsFiltersContentBaseItem<*>>,
    isTabScrollInProgress: State<Boolean>,
    processIntent: SearchResultsFiltersIntentLambda,
    modifier: Modifier = Modifier,
    listState: LazyListState = rememberLazyListState(),
) {
    val sectionIndexes = remember(items) { items.sectionStartIndexes() }

    LaunchedEffect(listState, sectionIndexes) {
        snapshotFlow { listState.firstVisibleItemIndex }
            .map { firstVisible -> sectionIndexes.tabForFirstVisibleIndex(firstVisible) }
            .distinctUntilChanged()
            .collect { visibleTab ->
                if (!isTabScrollInProgress.value) {
                    processIntent(SearchResultsFiltersIntent.OnTabSelected(visibleTab))
                }
            }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        state = listState,
    ) {
        items(
            count = items.size,
            key = { index -> items[index].key(index) },
            contentType = { index -> items[index].contentType },
        ) { index ->
            val item = items[index]
            val showSliderDivider = !items.hasVisibleSliderAfter(index)
            when (item) {
                is FilterRangeSliderTileListItem -> item.Content(showDivider = showSliderDivider)
                is FilterSliderTileListItem -> item.Content(showDivider = showSliderDivider)
                else -> item.Content(processIntent = processIntent)
            }
        }
    }
}

private fun List<SearchResultsFiltersContentBaseItem<*>>.hasVisibleSliderAfter(index: Int): Boolean =
    drop(index + 1).any { it.isVisibleSlider() }

private fun SearchResultsFiltersContentBaseItem<*>.isVisibleSlider(): Boolean = when (this) {
    is FilterRangeSliderTileListItem -> isVisible
    is FilterSliderTileListItem -> true
    else -> false
}

@MrtPreview
@Composable
private fun SearchResultsFiltersItemsListPreview() {
    val items = remember { previewSearchResultsFiltersItems() }
    BonvoyTheme {
        SearchResultsFiltersItemsList(
            items = items,
            isTabScrollInProgress = remember { mutableStateOf(false) },
            processIntent = {},
            modifier = Modifier.height(320.dp),
        )
    }
}

private fun previewSearchResultsFiltersItems(): List<SearchResultsFiltersContentBaseItem<*>> = listOf(
    PreviewFiltersListItem("toggle_available") {
        FilterToggleTileContent(
            labelResId = R.string.SEARCH_FILTER_AVAILABLE_HOTELS_ONLY_TITLE,
            uiState = FilterToggleTileState(isChecked = true),
            onToggleChanged = {},
        )
    },
    PreviewFiltersListItem("amenity_pool") {
        FilterAmenityChip(
            label = "游泳池",
            iconResId = R.drawable.ic_pool_10,
            selected = true,
            enabled = true,
            onClick = {},
        )
    },
    PreviewFiltersListItem("pet") {
        FilterAmenityChip(
            label = "宠物适宜",
            iconResId = R.drawable.ic_pet_friendly_10,
            selected = true,
            enabled = true,
            onClick = {},
        )
    },
)

private class PreviewFiltersListItem(
    private val itemKey: Any,
    private val content: @Composable () -> Unit,
) : SearchResultsFiltersContentBaseItem<Unit>() {

    override fun buildInitialState() = Unit

    override fun key(index: Int): Any = itemKey

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        content()
    }
}
