package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.compose.runtime.Composable
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersDependencyProvider
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

/**
 * An amenity chip the user can filter by on the [SearchResultsFiltersFragment] screen.
 */
data class FilterAmenityTileItem(
    val amenity: Amenity,
    private val amenityLabel: String?,
    private val initialIsChecked: Boolean = false,
    private val initialIsEnabled: Boolean = true,
    private val dependencies: SearchResultsFiltersDependencyProvider,
) : FilterCheckboxTileItem(
    label = amenityLabel,
    iconResId = amenity.iconResId,
    initialIsChecked = initialIsChecked,
    initialIsEnabled = initialIsEnabled,
    dependencies = dependencies,
) {

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        FilterAmenityChip(
            label = label.orEmpty(),
            iconResId = iconResId,
            selected = currentState.isChecked,
            enabled = currentState.isEnabled,
            onClick = ::onFilterClicked,
        )
    }
}

@MrtPreview
@Composable
private fun FilterAmenityTileDefaultPreview() {
    BonvoyTheme {
        FilterAmenityChip(
            label = "游泳池",
            iconResId = Amenity.POOL.iconResId,
            selected = false,
            enabled = true,
            onClick = {},
        )
    }
}

@MrtPreview
@Composable
private fun FilterAmenityTileCheckedPreview() {
    BonvoyTheme {
        FilterAmenityChip(
            label = "宠物友好",
            iconResId = Amenity.PETS.iconResId,
            selected = true,
            enabled = true,
            onClick = {},
        )
    }
}

@MrtPreview
@Composable
private fun FilterAmenityTileDisabledPreview() {
    BonvoyTheme {
        FilterAmenityChip(
            label = "游泳池",
            iconResId = Amenity.POOL.iconResId,
            selected = false,
            enabled = false,
            onClick = {},
        )
    }
}
