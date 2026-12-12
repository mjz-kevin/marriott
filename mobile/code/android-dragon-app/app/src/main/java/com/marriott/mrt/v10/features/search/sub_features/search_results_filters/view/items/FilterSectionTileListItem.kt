package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.core.persistence.models.filter.AmenityType
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersDependencyProvider
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

/**
 * A header label and chip list of selectable filters for the [SearchResultsFiltersFragment] screen.
 */
class FilterSectionTileListItem(
    val tileItemType: TileItemType,
    private val tileItems: List<FilterCheckboxTileItem>,
    private val dependencies: SearchResultsFiltersDependencyProvider,
) : SearchResultsFiltersContentBaseItem<FilterSectionTileState>(),
    SearchResultsFiltersDependencyProvider by dependencies {

    @StringRes
    val headerTitleText = when (tileItemType) {
        TileItemType.AMENITIES -> R.string.SEARCH_FILTER_AMENITIES_HEADER_TITLE
        TileItemType.PROPERTY_TYPE -> R.string.SEARCH_FILTER_PROPERTY_TYPE_HEADER_TITLE
    }

    override fun buildInitialState() = FilterSectionTileState(sectionTileItems = tileItems)

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        FilterSectionTileContent(
            headerTitleText = headerTitleText,
            uiState = currentState,
            processIntent = processIntent,
            showDivider = tileItemType == TileItemType.AMENITIES,
        )
    }

    fun clearFilter(filtersToRetain: List<String>) {
        tileItems.forEach { it.clearFilter(filtersToRetain) }
    }

    fun getSelectedFilters(): List<Any> {
        return tileItems.filterIsInstance<FilterAmenityTileItem>()
            .filter { it.isChecked }
            .map { it.amenity }
    }

    enum class TileItemType {
        AMENITIES,
        PROPERTY_TYPE,
    }
}

data class FilterSectionTileState(
    val sectionTileItems: List<FilterCheckboxTileItem>,
)

@Composable
internal fun FilterSectionTileContent(
    @StringRes headerTitleText: Int,
    uiState: FilterSectionTileState,
    processIntent: (SearchResultsFiltersIntent) -> Unit,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val chipGroups = remember(uiState.sectionTileItems) {
        groupConsecutiveByAmenityType(uiState.sectionTileItems) { item ->
            (item as? FilterAmenityTileItem)?.amenity?.amenityType
        }
    }
    FilterSectionTileLayout(
        headerTitleText = headerTitleText,
        chipGroups = chipGroups,
        showDivider = showDivider,
        modifier = modifier,
    ) { item ->
        item.Content(processIntent = processIntent)
    }
}

@Composable
private fun FilterAmenitySubheader(
    @StringRes headingResId: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(headingResId),
        type = Text.Type.OVERLINE,
        textSize = Text.Size.MEDIUM,
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = generalDimens.space_large),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun <T> FilterSectionTileLayout(
    @StringRes headerTitleText: Int,
    chipGroups: List<AmenityChipGroup<T>>,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
    itemContent: @Composable (T) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth()
            .padding(top = generalDimens.space_large)
    ) {
        if (chipGroups.isNotEmpty()) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(generalDimens.space_demi_xlarge)
            ) {
                chipGroups.forEach { group ->
                    Column {
                        FilterAmenitySubheader(
                            headingResId = group.headingResId ?: headerTitleText
                        )
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
                            verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
                        ) {
                            group.items.forEach { item ->
                                itemContent(item)
                            }
                        }
                    }
                }
            }
        }
        if (showDivider) {
            HorizontalDivider(
                modifier = Modifier.padding(
                    top = generalDimens.space_demi_xlarge
                ),
                thickness = generalDimens.border_width_thin,
                color = colors.divider,
            )
        }
    }
}

private data class AmenityChipGroup<T>(
    @param:StringRes val headingResId: Int?,
    val items: List<T>,
)

private fun <T> groupConsecutiveByAmenityType(
    items: List<T>,
    amenityTypeOf: (T) -> AmenityType?,
): List<AmenityChipGroup<T>> {
    val groups = mutableListOf<AmenityChipGroup<T>>()
    val currentItems = mutableListOf<T>()
    var currentHeadingResId: Int? = null
    var currentAmenityType = items.firstOrNull()?.let(amenityTypeOf)

    fun flushGroup() {
        if (currentItems.isNotEmpty()) {
            groups.add(AmenityChipGroup(currentHeadingResId, currentItems.toList()))
            currentItems.clear()
        }
    }

    items.forEach { item ->
        val amenityType = amenityTypeOf(item)
        if (amenityType != currentAmenityType && currentItems.isNotEmpty()) {
            flushGroup()
            currentAmenityType = amenityType
        }
        if (currentItems.isEmpty()) {
            currentHeadingResId = amenityType?.headingResId
            currentAmenityType = amenityType
        }
        currentItems.add(item)
    }
    flushGroup()
    return groups
}

private data class FilterAmenityChipPreviewState(
    @StringRes val labelResId: Int,
    @DrawableRes val iconResId: Int,
    val amenityType: AmenityType?,
    val selected: Boolean = false,
    val enabled: Boolean = true,
)

@Composable
private fun FilterSectionTilePreviewContent(
    @StringRes headerTitleText: Int,
    chips: List<FilterAmenityChipPreviewState>,
    modifier: Modifier = Modifier,
    showDivider: Boolean = true,
) {
    val chipGroups = remember(chips) {
        groupConsecutiveByAmenityType(chips) { it.amenityType }
    }
    FilterSectionTileLayout(
        headerTitleText = headerTitleText,
        chipGroups = chipGroups,
        showDivider = showDivider,
        modifier = modifier,
    ) { chip ->
        FilterAmenityChip(
            label = stringResource(chip.labelResId),
            iconResId = chip.iconResId,
            selected = chip.selected,
            enabled = chip.enabled,
            onClick = {},
        )
    }
}

private fun previewAmenityChip(
    amenity: Amenity,
    selected: Boolean = false,
    enabled: Boolean = true,
): FilterAmenityChipPreviewState = FilterAmenityChipPreviewState(
    labelResId = amenity.textResId ?: R.string.SEARCH_FILTER_AMENITIES_HEADER_TITLE,
    iconResId = amenity.iconResId,
    amenityType = amenity.amenityType,
    selected = selected,
    enabled = enabled,
)

private fun previewAmenitySectionChips(): List<FilterAmenityChipPreviewState> = listOf(
    previewAmenityChip(Amenity.POOL, selected = true),
    previewAmenityChip(Amenity.PETS),
    previewAmenityChip(Amenity.KITCHEN),
    previewAmenityChip(Amenity.FREE_BREAKFAST, selected = true),
    previewAmenityChip(Amenity.ALL_INCLUSIVE, enabled = false),
    previewAmenityChip(Amenity.FITNESS_CENTER),
    previewAmenityChip(Amenity.SPA, selected = true),
    previewAmenityChip(Amenity.BEACH),
    previewAmenityChip(Amenity.HAS_RESTAURANT),
    previewAmenityChip(Amenity.ROOM_SERVICE),
    previewAmenityChip(Amenity.PARKING),
    previewAmenityChip(Amenity.WEDDING_PLANNER),
)

private fun previewPropertyTypeSectionChips(): List<FilterAmenityChipPreviewState> =
    Amenity.getPropertyTypeAmenities().mapIndexed { index, amenity ->
        previewAmenityChip(amenity, selected = index == 0)
    }

@Preview
@Composable
private fun FilterSectionTileAmenitiesPreview() {
    BonvoyTheme {
        FilterSectionTilePreviewContent(
            headerTitleText = R.string.SEARCH_FILTER_AMENITIES_HEADER_TITLE,
            chips = previewAmenitySectionChips(),
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
        )
    }
}

@Preview
@Composable
private fun FilterSectionTilePropertyTypePreview() {
    BonvoyTheme {
        FilterSectionTilePreviewContent(
            headerTitleText = R.string.SEARCH_FILTER_PROPERTY_TYPE_HEADER_TITLE,
            chips = previewPropertyTypeSectionChips(),
            showDivider = false,
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
        )
    }
}
