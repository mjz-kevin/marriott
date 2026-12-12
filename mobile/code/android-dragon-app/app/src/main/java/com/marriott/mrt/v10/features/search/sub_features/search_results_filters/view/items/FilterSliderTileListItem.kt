package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.FilterSliderView
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersDependencyProvider
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

/**
 * A header label and numeric Slider for a filter on the [SearchResultsFiltersFragment] screen.
 */
class FilterSliderTileListItem(
    val title: String,
    val initialMin: Int,
    val initialMax: Int,
    val initialValue: Int,
    private val dependencies: SearchResultsFiltersDependencyProvider,
) : SearchResultsFiltersContentBaseItem<FilterSliderTileState>(),
    SearchResultsFiltersDependencyProvider by dependencies {

    override fun buildInitialState() = FilterSliderTileState(
        value = initialValue.coerceIn(initialMin, initialMax),
    )

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        Content(showDivider = true)
    }

    @Composable
    fun Content(showDivider: Boolean) {
        FilterSliderTileContent(
            title = title,
            initialMin = initialMin,
            initialMax = initialMax,
            uiState = currentState,
            onSelectionChanged = ::onSelectionChanged,
            showDivider = showDivider,
        )
    }

    private fun onSelectionChanged(value: Float) {
        updateState { copy(value = value.toInt()) }
        processContentIntent(SearchResultsFiltersIntent.OnFilterChanged)
    }

    fun getSliderValue() = currentState.value

    fun clearFilter() {
        updateState { copy(value = initialMax) }
    }
}

data class FilterSliderTileState(
    val value: Int,
)

@Composable
internal fun FilterSliderTileContent(
    title: String,
    initialMin: Int,
    initialMax: Int,
    uiState: FilterSliderTileState,
    onSelectionChanged: (Float) -> Unit,
    showDivider: Boolean = true,
) {
    val valueText = uiState.value.toString()
    Column(modifier = Modifier.fillMaxWidth()) {
        if (title.isNotEmpty()) {
            Text(
                text = title,
                type = Text.Type.OVERLINE,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier.padding(
                    top = generalDimens.space_demi_xlarge,
                    bottom = generalDimens.space_medium
                ),
            )
        }
        FilterSliderView(
            minimum = initialMin,
            maximum = initialMax,
            value = uiState.value,
            onSelectionChanged = onSelectionChanged,
            modifier = Modifier.fillMaxWidth()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    bottom = if (showDivider) generalDimens.space_large else generalDimens.space_none
                ),
            horizontalArrangement = Arrangement.End
        ) {
            Text(
                text = valueText,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier.semantics { contentDescription = valueText },
            )
        }
        if (showDivider) {
            HorizontalDivider(
                thickness = generalDimens.border_width_thin,
                color = colors.divider,
            )
        }
    }
}

@MrtPreview
@Composable
private fun FilterSliderTileContentPreview() {
    BonvoyTheme {
        FilterSliderTileContent(
            title = "Distance (miles)",
            initialMin = 0,
            initialMax = 50,
            uiState = FilterSliderTileState(value = 25),
            onSelectionChanged = {}
        )
    }
}
