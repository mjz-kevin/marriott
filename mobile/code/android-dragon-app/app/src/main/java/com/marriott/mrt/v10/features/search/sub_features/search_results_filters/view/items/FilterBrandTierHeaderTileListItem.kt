package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

/**
 * Brand tier header row (title + select/clear) as a separate LazyColumn item.
 */
data class FilterBrandTierHeaderTileListItem(
    val tier: FilterBrandTierTileItem,
    val isFirstTier: Boolean = false,
) : SearchResultsFiltersContentBaseItem<Unit>() {

    override fun buildInitialState() = Unit

    override fun key(index: Int): Any = "brand_tier_${tier.tierResId}"

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        tier.viewState
        val topSpacing = if (isFirstTier) {
            generalDimens.space_large
        } else {
            generalDimens.space_xlarge
        }
        FilterBrandTierTileContent(
            modifier = Modifier.padding(top = topSpacing),
            tierResId = tier.tierResId,
            selectionToggleText = tier.getSelectionToggleTextResId(),
            brandItems = tier.brandItems,
            onSelectAllClick = tier::toggleTierSelection,
            showBrandGrid = false,
            processIntent = processIntent,
        )
    }
}
