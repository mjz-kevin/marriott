package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterAmenityChip
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterBrandTierTileContent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterBrandTileContent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterRangeSliderTileContent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterRangeSliderTileListItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterRangeSliderTileState
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterSliderTileContent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterSliderTileState
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterSpinnerTileContent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterSpinnerTileState
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterToggleTileContent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.FilterToggleTileState
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items.SearchResultsFiltersContentBaseItem
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersState
import kotlinx.coroutines.launch
import java.text.DecimalFormat
import java.util.Locale

private const val PREVIEW_BRAND_GRID_COLUMNS = 3

internal class SearchResultsFiltersUi : BaseComposeUI<SearchResultsFiltersState, SearchResultsFiltersIntent>() {

    @OptIn(ExperimentalComposeUiApi::class)
    @Composable
    override fun BuildUI(
        state: SearchResultsFiltersState,
        processIntent: SearchResultsFiltersIntentLambda,
    ) {
        val listState = rememberLazyListState()
        val coroutineScope = rememberCoroutineScope()
        val isTabScrollInProgress = remember { mutableStateOf(false) }
        val sectionIndexes = remember(state.filterSections) {
            state.filterSections.sectionStartIndexes()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .consumeWindowInsets(WindowInsets.statusBars)
                .nestedScroll(rememberNestedScrollInteropConnection()),
        ) {
            CollapsibleHeaderLayout(
                title = stringResource(R.string.SEARCH_FILTER_TITLE),
                isDialog = true,
                showDragHandle = true,
                centerCollapsedTitle = true,
                showDivider = false,
                leftAction = {
                    TextButton(
                        label = stringResource(R.string.SEARCH_FILTER_CLEAR_BUTTON),
                        action = { processIntent(SearchResultsFiltersIntent.OnClearAllClick) },
                    )
                },
                rightActions = {
                    Icon(
                        painter = painterResource(R.drawable.ic_close_10),
                        contentDescription = stringResource(R.string.CLOSE_ADA),
                        tint = colors.iconAction,
                        modifier = Modifier.clickable {
                            processIntent(SearchResultsFiltersIntent.OnCloseClick)
                        },
                    )
                },
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    SearchResultsFiltersTabRow(
                        selectedTab = state.selectedTab,
                        onTabSelected = { tab ->
                            val targetIndex = sectionIndexes[tab] ?: run {
                                processIntent(SearchResultsFiltersIntent.OnTabSelected(tab))
                                return@SearchResultsFiltersTabRow
                            }
                            isTabScrollInProgress.value = true
                            processIntent(SearchResultsFiltersIntent.OnTabSelected(tab))
                            coroutineScope.launch {
                                listState.scrollToItem(targetIndex + 1)
                                isTabScrollInProgress.value = false
                            }
                        },
                    )
                    HorizontalDivider(color = colors.divider)
                    SearchResultsFiltersItemsList(
                        items = state.filterSections,
                        isTabScrollInProgress = isTabScrollInProgress,
                        processIntent = processIntent,
                        listState = listState,
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = generalDimens.space_xlarge),
                    )
                    SearchResultsFiltersBottomBar(
                        state = state,
                        processIntent = processIntent,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultsFiltersBottomBar(
    state: SearchResultsFiltersState,
    processIntent: SearchResultsFiltersIntentLambda,
) {
    Column {
        HorizontalDivider(color = colors.divider)
        PrimaryButton(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = generalDimens.space_xlarge,
                    vertical = generalDimens.space_demi_xlarge,
                ),
            label = state.showResultsButtonText,
            enabled = !state.isButtonLoading,
            isLoading = state.isButtonLoading,
            loadingText = stringResource(R.string.GENERAL_LOADING_BUTTON),
            onClick = { processIntent(SearchResultsFiltersIntent.OnShowResultsClick) },
        )
    }
}

@MrtPreview
@Composable
private fun SearchResultsFiltersDisplayPreferencePreview() {
    SearchResultsFiltersPreview(
        previewDisplayPreferenceItems()
    )
}

@MrtPreview
@Composable
private fun SearchResultsFiltersAmenityAndBrandPreview() {
    val filterSections = previewAmenitySectionItems() + previewBrandSectionItems()
    SearchResultsFiltersPreview(filterSections)
}

@Composable
private fun SearchResultsFiltersPreview(filterSectionList: List<SearchResultsFiltersContentBaseItem<*>>) {
    val filterSections = remember { filterSectionList }
    BonvoyTheme {
        SearchResultsFiltersUi().BuildUI(
            state = SearchResultsFiltersState(
                selectedTab = SearchResultsFiltersTab.DISPLAY_PREFERENCE,
                filterSections = filterSections,
                showResultsButtonText = stringResource(R.string.SEARCH_RESULTS_SHOW_ALL_RESULTS)
            ),
            processIntent = {},
        )
    }
}
private fun previewDisplayPreferenceItems(): List<SearchResultsFiltersContentBaseItem<*>> = listOf(
    PreviewFilterItem("toggle_taxes") {
        FilterToggleTileContent(
            labelResId = R.string.FULL_PRICE_DISPLAY_TOGGLE_LABEL_FULL_TEXT,
            uiState = FilterToggleTileState(isChecked = false),
            onToggleChanged = {},
        )
    },
    PreviewFilterItem("toggle_available") {
        FilterToggleTileContent(
            labelResId = R.string.SEARCH_FILTER_AVAILABLE_HOTELS_ONLY_TITLE,
            uiState = FilterToggleTileState(isChecked = true),
            onToggleChanged = {},
        )
    },
    PreviewFilterItem("currency") {
        FilterSpinnerTileContent(
            headingLabelResId = R.string.CHECK_IN_CURRENCY,
            spinnerOptions = arrayOf(
                stringResource(R.string.CURRENCY_SELECTOR_CELL_DEFAULT),
                "CNY",
                "USD",
                "EUR",
            ),
            uiState = FilterSpinnerTileState(selectionIndex = 0),
            onSelectionChanged = {},
        )
    },
    PreviewFilterItem("price") {
        FilterRangeSliderTileContent(
            labelResId = R.string.SEARCH_FILTER_RANGE_SLIDER_TITLE,
            tileItemType = FilterRangeSliderTileListItem.TileItemType.PRICE,
            uiState = FilterRangeSliderTileState(
                labelPlaceholder = "CNY",
                minimum = 200,
                maximum = 3_000,
                selectedMinimum = 400,
                selectedMaximum = 2_000,
                isVisible = true,
            ),
            decimalFormat = DecimalFormat("#,###,##0"),
            contentResolver = PreviewFiltersContentResolver,
            onSelectionChanged = {},
            showDivider = false
        )
    },
    PreviewFilterItem("distance") {
        val distanceTitle = stringResource(R.string.PROPERTY_SEARCH_SORT_OPTIONS_DISTANCE_TITLE)
        val distanceUnit = stringResource(R.string.PROPERTY_RESULTS_KILOMETERS)
        FilterSliderTileContent(
            title = "$distanceTitle ($distanceUnit)",
            initialMin = 0,
            initialMax = 50,
            uiState = FilterSliderTileState(value = 25),
            onSelectionChanged = {},
            showDivider = false
        )
    },
)

private fun previewAmenitySectionItems(): List<SearchResultsFiltersContentBaseItem<*>> = listOf(
    PreviewFilterItem("property_types") {
        PreviewFilterChipSection(
            headerTitleResId = R.string.SEARCH_FILTER_PROPERTY_TYPE_HEADER_TITLE,
            chips = previewPropertyTypeChips(),
            showDivider = false,
        )
    },
    PreviewFilterItem("amenities") {
        PreviewFilterChipSection(
            headerTitleResId = R.string.SEARCH_FILTER_AMENITIES_HEADER_TITLE,
            chips = previewAmenityChips(),
        )
    },
)

private fun previewBrandSectionItems(): List<SearchResultsFiltersContentBaseItem<*>> = listOf(
    PreviewFilterItem("brand_luxury_header") {
        FilterBrandTierTileContent(
            modifier = Modifier.padding(top = generalDimens.space_large),
            tierResId = R.string.BRANDS_LUXURY_LABEL,
            selectionToggleText = R.string.SEARCH_FILTER_SELECT_BUTTON,
            brandItems = emptyList(),
            onSelectAllClick = {},
            showBrandGrid = false,
        )
    },
    PreviewFilterItem("brand_luxury_row_0") {
        PreviewBrandRow(tiles = previewBrandTiles().take(PREVIEW_BRAND_GRID_COLUMNS))
    },
    PreviewFilterItem("brand_luxury_row_1") {
        PreviewBrandRow(
            tiles = previewBrandTiles().drop(PREVIEW_BRAND_GRID_COLUMNS),
            bottomSpacing = generalDimens.space_xlarge,
        )
    },
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PreviewFilterChipSection(
    @StringRes headerTitleResId: Int,
    chips: List<PreviewAmenityChip>,
    showDivider: Boolean = true,
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = stringResource(headerTitleResId),
            type = Text.Type.OVERLINE,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    top = generalDimens.space_medium,
                    bottom = generalDimens.space_large,
                ),
        )
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
        ) {
            chips.forEach { chip ->
                FilterAmenityChip(
                    label = stringResource(chip.labelResId),
                    iconResId = chip.iconResId,
                    selected = chip.selected,
                    enabled = chip.enabled,
                    onClick = {},
                )
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(top = generalDimens.space_medium),
                thickness = generalDimens.border_width_thin,
                color = colors.divider,
            )
        } else {
            Spacer(modifier = Modifier.height(generalDimens.space_large))
        }
    }
}

@Composable
private fun PreviewBrandRow(
    tiles: List<PreviewBrandTile>,
    bottomSpacing: Dp = generalDimens.space_none,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                top = generalDimens.space_large,
                bottom = bottomSpacing,
            ),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
    ) {
        tiles.forEach { tile ->
            Box(modifier = Modifier.weight(1f)) {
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
        repeat(PREVIEW_BRAND_GRID_COLUMNS - tiles.size) {
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

private class PreviewFilterItem(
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

private data class PreviewAmenityChip(
    @param:StringRes val labelResId: Int,
    @param:DrawableRes val iconResId: Int,
    val selected: Boolean = false,
    val enabled: Boolean = true,
)

private data class PreviewBrandTile(
    @param:DrawableRes val logoResId: Int,
    val contentDescription: String,
    val isEnabled: Boolean,
    val iconColorResId: Int,
    val backgroundColorResId: Int,
    val borderColorResId: Int,
)

private fun previewPropertyTypeChips(): List<PreviewAmenityChip> =
    Amenity.getPropertyTypeAmenities().mapIndexed { index, amenity ->
        PreviewAmenityChip(
            labelResId = amenity.textResId ?: R.string.SEARCH_FILTER_PROPERTY_TYPE_HEADER_TITLE,
            iconResId = amenity.iconResId,
            selected = index == 0,
        )
    }

private fun previewAmenityChips(): List<PreviewAmenityChip> = listOf(
    PreviewAmenityChip(
        labelResId = Amenity.POOL.textResId ?: R.string.POOL_AMENITY_FILTER_LABEL,
        iconResId = Amenity.POOL.iconResId,
        selected = true,
    ),
    PreviewAmenityChip(
        labelResId = Amenity.FITNESS_CENTER.textResId ?: R.string.FITNESS_AMENITY_FILTER_LABEL,
        iconResId = Amenity.FITNESS_CENTER.iconResId,
    ),
    PreviewAmenityChip(
        labelResId = Amenity.PETS.textResId ?: R.string.PET_AMENITY_FILTER_LABEL,
        iconResId = Amenity.PETS.iconResId,
    ),
    PreviewAmenityChip(
        labelResId = Amenity.FREE_BREAKFAST.textResId ?: R.string.BREAKFAST_AMENITY_FILTER_LABEL,
        iconResId = Amenity.FREE_BREAKFAST.iconResId,
        selected = true,
    ),
    PreviewAmenityChip(
        labelResId = Amenity.ALL_INCLUSIVE.textResId ?: R.string.ALL_INCLUSIVE_AMENITY_FILTER_LABEL,
        iconResId = Amenity.ALL_INCLUSIVE.iconResId,
        enabled = false,
    ),
    PreviewAmenityChip(
        labelResId = Amenity.SPA.textResId ?: R.string.SPA_AMENITY_FILTER_LABEL,
        iconResId = Amenity.SPA.iconResId,
    ),
)

private fun previewBrandTiles(): List<PreviewBrandTile> = listOf(
    previewBrandTile("丽思卡尔顿", R.drawable.ic_brand_ritz_10, isChecked = true),
    previewBrandTile("艾美", R.drawable.ic_brand_lc_10),
    previewBrandTile("威斯汀", R.drawable.ic_brand_wh_10, isChecked = true, isEnabled = false),
    previewBrandTile("源宿", R.drawable.ic_brand_xr_10),
    previewBrandTile("JW 万豪", R.drawable.ic_brand_jw_10, isChecked = true),
    previewBrandTile("万豪侯爵", R.drawable.ic_brand_mg_10),
)

private fun previewBrandTile(
    brandName: String,
    @DrawableRes logoResId: Int,
    isChecked: Boolean = false,
    isEnabled: Boolean = true,
): PreviewBrandTile {
    val checkedState = if (isChecked) "已选中" else "未选中"
    return PreviewBrandTile(
        logoResId = logoResId,
        contentDescription = "$checkedState, $brandName",
        isEnabled = isEnabled,
        iconColorResId = if (isEnabled) R.color.brand_action else R.color.icon_alt,
        backgroundColorResId = if (isEnabled) R.color.content_background else R.color.base_background,
        borderColorResId = if (isChecked) R.color.action_border_10 else R.color.card_border_default,
    )
}

private object PreviewFiltersContentResolver : MRTContentResolver {
    override fun getString(id: Int): String = ""

    override fun getString(id: Int, locale: Locale): String = ""

    override fun getString(id: Int, vararg formatArgs: Any): String = ""

    override fun getQuantityString(id: Int, quantity: Int): String = ""

    override fun getQuantityString(id: Int, quantity: Int, vararg formatArgs: Any): String = ""

    override fun getStringArray(resourceId: Int): Array<String> = emptyArray()
}
