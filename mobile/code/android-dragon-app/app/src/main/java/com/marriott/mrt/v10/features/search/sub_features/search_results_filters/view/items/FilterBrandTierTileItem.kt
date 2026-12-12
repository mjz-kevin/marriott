package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.persistence.models.filter.FilterBrand
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.FixedColumnGridContent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersDependencyProvider
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

private const val BRAND_GRID_COLUMNS = 3

/**
 * Filter brand tier tile list item. This represents a collection of brands within
 * a brand tier (ie. Luxury, Select, etc.). Brand items are displayed in a grid layout.
 */
data class FilterBrandTierTileItem(
    @StringRes val tierResId: Int,
    val brandItems: List<FilterBrandTileItem>,
    val filtersToRetain: List<String>,
    private val dependencies: SearchResultsFiltersDependencyProvider,
) : SearchResultsFiltersContentBaseItem<FilterBrandTierState>(),
    SearchResultsFiltersDependencyProvider by dependencies {

    init {
        brandItems.forEach { it.onFilterChangedListener = ::updateAllSelected }
        updateAllSelected()
    }

    override fun buildInitialState() = FilterBrandTierState()

    fun getSelectionToggleTextResId(): Int = currentState.selectionToggleText

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        FilterBrandTierTileContent(
            tierResId = tierResId,
            selectionToggleText = currentState.selectionToggleText,
            brandItems = brandItems,
            onSelectAllClick = ::toggleTierSelection,
            processIntent = processIntent,
        )
    }

    fun toggleTierSelection() {
        if (currentState.allSelected) {
            clearFilters(filtersToRetain)
        } else {
            selectAllFiltersInTier()
        }
        updateAllSelected()
    }

    fun clearFilters(filtersToRetain: List<String> = emptyList()) {
        brandItems.forEach { it.clearFilter(filtersToRetain) }
    }

    fun getSelectedFilters(): List<FilterBrand> = brandItems
        .filter { it.isChecked }
        .map { it.brand }

    private fun selectAllFiltersInTier() {
        brandItems.forEach { it.selectFilter() }
    }

    private fun updateAllSelected() {
        updateState {
            copy(allSelected = getSelectedFilters().size == brandItems.size)
        }
    }
}

data class FilterBrandTierState(
    val allSelected: Boolean = false,
) {
    @get:StringRes
    val selectionToggleText: Int
        get() = if (allSelected) {
            R.string.SEARCH_FILTER_CLEAR_BUTTON
        } else {
            R.string.SEARCH_FILTER_SELECT_BUTTON
        }
}

@Composable
internal fun FilterBrandTierTileContent(
    @StringRes tierResId: Int,
    @StringRes selectionToggleText: Int,
    brandItems: List<FilterBrandTileItem>,
    onSelectAllClick: () -> Unit,
    modifier: Modifier = Modifier,
    showBrandGrid: Boolean = true,
    processIntent: (SearchResultsFiltersIntent) -> Unit = {},
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(tierResId),
                type = Text.Type.OVERLINE,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier.weight(1f),
            )
            Text(
                modifier = Modifier
                    .clickable(
                        role = Role.Button,
                        onClick = onSelectAllClick,
                    )
                    .semantics { role = Role.Button },
                text = stringResource(selectionToggleText),
                type = Text.Type.BUTTON,
                textSize = Text.Size.SMALL
            )
        }
        if (showBrandGrid && brandItems.isNotEmpty()) {
            FilterBrandTileGridContent(
                brandItems = brandItems,
                processIntent = processIntent,
                modifier = Modifier.padding(
                    top = generalDimens.space_large,
                    bottom = generalDimens.space_large,
                ),
            )
        }
    }
}

@Composable
private fun FilterBrandTileGridContent(
    brandItems: List<FilterBrandTileItem>,
    modifier: Modifier = Modifier,
    processIntent: (SearchResultsFiltersIntent) -> Unit = {},
) {
    FixedColumnGridContent(
        items = brandItems,
        columns = BRAND_GRID_COLUMNS,
        modifier = modifier,
    ) { brand ->
        brand.Content(processIntent = processIntent)
    }
}

@Composable
private fun FilterBrandTileGridPreviewContent(
    tiles: List<FilterBrandTilePreviewState>,
    modifier: Modifier = Modifier,
) {
    FixedColumnGridContent(
        items = tiles,
        columns = BRAND_GRID_COLUMNS,
        modifier = modifier,
    ) { tile ->
        FilterBrandTileContent(
            logoResId = tile.logoResId,
            contentDescription = tile.contentDescription,
            isEnabled = tile.isEnabled,
            iconColorResId = tile.iconColorResId,
            backgroundColorResId = tile.backgroundColorResId,
            borderColorResId = tile.borderColorResId,
            onClick = {},
        )
    }
}

private data class FilterBrandTilePreviewState(
    @DrawableRes val logoResId: Int,
    val contentDescription: String,
    val isEnabled: Boolean,
    @ColorRes val iconColorResId: Int,
    @ColorRes val backgroundColorResId: Int,
    @ColorRes val borderColorResId: Int,
)

private fun previewBrandTileGridPreviewStates(): List<FilterBrandTilePreviewState> = listOf(
    previewBrandTilePreviewState("丽思卡尔顿", R.drawable.ic_brand_ritz_10, isChecked = true),
    previewBrandTilePreviewState("艾美", R.drawable.ic_brand_lc_10),
    previewBrandTilePreviewState("威斯汀", R.drawable.ic_brand_wh_10, isChecked = true, isEnabled = false),
    previewBrandTilePreviewState("源宿", R.drawable.ic_brand_xr_10),
    previewBrandTilePreviewState("JW 万豪", R.drawable.ic_brand_jw_10, isChecked = true),
    previewBrandTilePreviewState("万豪侯爵", R.drawable.ic_brand_mg_10),
)

private fun previewBrandTileGridPreviewStatesSelected(): List<FilterBrandTilePreviewState> = listOf(
    previewBrandTilePreviewState("丽思卡尔顿", R.drawable.ic_brand_ritz_10, isChecked = true),
    previewBrandTilePreviewState("艾美", R.drawable.ic_brand_lc_10, isChecked = true),
    previewBrandTilePreviewState("威斯汀", R.drawable.ic_brand_wh_10, isChecked = true, isEnabled = false),
)

private fun previewBrandTilePreviewState(
    brandName: String,
    @DrawableRes logoResId: Int,
    isChecked: Boolean = false,
    isEnabled: Boolean = true,
): FilterBrandTilePreviewState {
    val checkedState = if (isChecked) "已选中" else "未选中"
    return FilterBrandTilePreviewState(
        logoResId = logoResId,
        contentDescription = "$checkedState, $brandName",
        isEnabled = isEnabled,
        iconColorResId = if (isEnabled) R.color.brand_action else R.color.icon_alt,
        backgroundColorResId = if (isEnabled) R.color.content_background else R.color.base_background,
        borderColorResId = if (isChecked) R.color.action_border_10 else R.color.card_border_default,
    )
}

@Composable
private fun FilterBrandTierTilePreviewContent(
    @StringRes tierResId: Int,
    @StringRes selectionToggleText: Int,
    tiles: List<FilterBrandTilePreviewState>,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        FilterBrandTierTileContent(
            tierResId = tierResId,
            selectionToggleText = selectionToggleText,
            brandItems = emptyList(),
            onSelectAllClick = {},
            showBrandGrid = false,
        )
        if (tiles.isNotEmpty()) {
            FilterBrandTileGridPreviewContent(
                tiles = tiles,
                modifier = Modifier.padding(
                    top = generalDimens.space_large,
                    bottom = generalDimens.space_large,
                ),
            )
        }
    }
}

@MrtPreview
@Composable
private fun FilterBrandTierTileContentPreview() {
    BonvoyTheme {
        FilterBrandTierTilePreviewContent(
            modifier = Modifier.padding(generalDimens.space_large),
            tierResId = R.string.BRANDS_LUXURY_LABEL,
            selectionToggleText = R.string.SEARCH_FILTER_SELECT_BUTTON,
            tiles = previewBrandTileGridPreviewStates(),
        )
    }
}

@MrtPreview
@Composable
private fun FilterBrandTierTileContentSelectedPreview() {
    BonvoyTheme {
        FilterBrandTierTilePreviewContent(
            modifier = Modifier.padding(generalDimens.space_large),
            tierResId = R.string.BRANDS_LUXURY_LABEL,
            selectionToggleText = R.string.SEARCH_FILTER_CLEAR_BUTTON,
            tiles = previewBrandTileGridPreviewStatesSelected(),
        )
    }
}
