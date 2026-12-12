package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.FilterSpinnerDropdown
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersDependencyProvider
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

/**
 * A header label and Spinner dropdown for a selectable filter for the [SearchResultsFiltersFragment] screen.
 */
class FilterSpinnerTileListItem(
    val tileItemType: TileItemType,
    val spinnerOptions: Array<String>,
    @param:StringRes val headingLabelResId: Int = Int.MIN_VALUE,
    private val initialIndex: Int = 0,
    private val dependencies: SearchResultsFiltersDependencyProvider,
) : SearchResultsFiltersContentBaseItem<FilterSpinnerTileState>(),
    SearchResultsFiltersDependencyProvider by dependencies {

    override fun buildInitialState() = FilterSpinnerTileState(
        selectionIndex = if (spinnerOptions.isEmpty()) {
            0
        } else {
            initialIndex.coerceIn(spinnerOptions.indices)
        },
    )

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        FilterSpinnerTileContent(
            headingLabelResId = headingLabelResId,
            spinnerOptions = spinnerOptions,
            uiState = currentState,
            onSelectionChanged = ::onSelectionChanged,
        )
    }

    private fun onSelectionChanged(index: Int) {
        if (currentState.selectionIndex == index) return
        updateState { copy(selectionIndex = index) }
        if (tileItemType == TileItemType.CURRENCY) {
            processContentIntent(SearchResultsFiltersIntent.OnCurrencyChanged(spinnerOptions[index]))
        } else {
            processContentIntent(SearchResultsFiltersIntent.OnFilterChanged)
        }
    }

    fun updateSelection(index: Int) {
        updateState {
            copy(
                selectionIndex = if (spinnerOptions.isEmpty()) {
                    0
                } else {
                    index.coerceIn(spinnerOptions.indices)
                },
            )
        }
    }

    fun clearFilter() {
        updateState { copy(selectionIndex = 0) }
    }

    enum class TileItemType {
        SORT_ORDER,
        CURRENCY,
    }
}

data class FilterSpinnerTileState(
    val selectionIndex: Int,
)

@Composable
internal fun FilterSpinnerTileContent(
    @StringRes headingLabelResId: Int,
    spinnerOptions: Array<String>,
    uiState: FilterSpinnerTileState,
    onSelectionChanged: (Int) -> Unit,
) {
    val label = if (headingLabelResId != Int.MIN_VALUE) {
        stringResource(headingLabelResId)
    } else {
        null
    }
    Column(modifier = Modifier.fillMaxWidth()) {
        FilterSpinnerDropdown(
            label = label,
            options = spinnerOptions.toList(),
            selectedOption = spinnerOptions.getOrElse(uiState.selectionIndex) { spinnerOptions.first() },
            onOptionSelected = onSelectionChanged,
            modifier = Modifier.padding(vertical = generalDimens.space_demi_xlarge)
        )
        HorizontalDivider(
            thickness = generalDimens.border_width_thin,
            color = colors.divider,
        )
    }
}

@MrtPreview
@Composable
private fun FilterSpinnerTileContentPreview() {
    BonvoyTheme {
        FilterSpinnerTileContent(
            headingLabelResId = R.string.CHECK_IN_CURRENCY,
            spinnerOptions = arrayOf("USD", "EUR", "GBP"),
            uiState = FilterSpinnerTileState(selectionIndex = 0),
            onSelectionChanged = {},
        )
    }
}
