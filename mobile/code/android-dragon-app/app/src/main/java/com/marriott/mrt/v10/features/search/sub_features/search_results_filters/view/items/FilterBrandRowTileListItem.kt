package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

private const val BRAND_GRID_COLUMNS = 3

/**
 * A single row of brand tiles (up to 3) as a separate LazyColumn item.
 */
data class FilterBrandRowTileListItem(
    @param:StringRes val tierResId: Int,
    val rowIndex: Int,
    val brandItems: List<FilterBrandTileItem>,
    val isLastRow: Boolean = false,
) : SearchResultsFiltersContentBaseItem<Unit>() {

    override fun buildInitialState() = Unit

    override fun key(index: Int): Any = "brand_row_${tierResId}_$rowIndex"

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        FilterBrandRowContent(
            items = brandItems,
            bottomSpacing = if (isLastRow) {
                generalDimens.space_demi_xxlarge
            } else {
                generalDimens.space_none
            },
        ) { brand ->
            brand.viewState
            brand.Content(processIntent = processIntent)
        }
    }
}

@Composable
internal fun <T> FilterBrandRowContent(
    items: List<T>,
    modifier: Modifier = Modifier,
    bottomSpacing: Dp = generalDimens.space_none,
    itemContent: @Composable (T) -> Unit,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = generalDimens.space_large,
                bottom = bottomSpacing,
            ),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
    ) {
        for (item in items) {
            Box(modifier = Modifier.weight(1f)) {
                itemContent(item)
            }
        }
        repeat(BRAND_GRID_COLUMNS - items.size) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

private data class FilterBrandRowTilePreviewState(
    @param:DrawableRes val logoResId: Int,
    val contentDescription: String,
    val isEnabled: Boolean,
    @param:ColorRes val iconColorResId: Int,
    @param:ColorRes val backgroundColorResId: Int,
    @param:ColorRes val borderColorResId: Int,
)

private fun previewBrandRowTile(
    brandName: String,
    @DrawableRes logoResId: Int,
    isChecked: Boolean = false,
    isEnabled: Boolean = true,
): FilterBrandRowTilePreviewState {
    val checkedState = if (isChecked) "已选中" else "未选中"
    return FilterBrandRowTilePreviewState(
        logoResId = logoResId,
        contentDescription = "$checkedState, $brandName",
        isEnabled = isEnabled,
        iconColorResId = if (isEnabled) R.color.brand_action else R.color.icon_alt,
        backgroundColorResId = if (isEnabled) R.color.content_background else R.color.base_background,
        borderColorResId = if (isChecked) R.color.action_border_10 else R.color.card_border_default,
    )
}

@Composable
private fun FilterBrandRowTilePreview(tile: FilterBrandRowTilePreviewState) {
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

@MrtPreview
@Composable
private fun FilterBrandRowContentFullRowPreview() {
    BonvoyTheme {
        FilterBrandRowContent(
            items = listOf(
                previewBrandRowTile("丽思卡尔顿", R.drawable.ic_brand_ritz_10, isChecked = true),
                previewBrandRowTile("艾美", R.drawable.ic_brand_lc_10),
                previewBrandRowTile("威斯汀", R.drawable.ic_brand_wh_10, isChecked = true, isEnabled = false),
            ),
            modifier = Modifier.padding(horizontal = generalDimens.space_large),
        ) { tile ->
            FilterBrandRowTilePreview(tile)
        }
    }
}

@MrtPreview
@Composable
private fun FilterBrandRowContentPartialRowPreview() {
    BonvoyTheme {
        FilterBrandRowContent(
            items = listOf(
                previewBrandRowTile("源宿", R.drawable.ic_brand_xr_10),
                previewBrandRowTile("JW 万豪", R.drawable.ic_brand_jw_10, isChecked = true),
            ),
            modifier = Modifier.padding(horizontal = generalDimens.space_large),
        ) { tile ->
            FilterBrandRowTilePreview(tile)
        }
    }
}
