package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Switch
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersDependencyProvider
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda

/**
 * A label and SwitchView for a selectable filter for the [SearchResultsFiltersFragment] screen.
 */
class FilterToggleTileListItem(
    val tileItemType: TileItemType,
    @param:StringRes val labelResId: Int = Int.MIN_VALUE,
    private val initialState: Boolean = false,
    private val dependencies: SearchResultsFiltersDependencyProvider,
) : SearchResultsFiltersContentBaseItem<FilterToggleTileState>(),
    SearchResultsFiltersDependencyProvider by dependencies {

    override fun buildInitialState() = FilterToggleTileState(isChecked = initialState)

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        FilterToggleTileContent(
            labelResId = labelResId,
            uiState = currentState,
            onToggleChanged = ::onToggleChanged,
        )
    }

    fun onToggleChanged() {
        updateState { copy(isChecked = !isChecked) }
        processContentIntent(SearchResultsFiltersIntent.OnFilterChanged)
    }

    fun isToggleEnabled() = currentState.isChecked

    fun clearFilter() {
        updateState { copy(isChecked = initialState) }
        processContentIntent(SearchResultsFiltersIntent.OnFilterChanged)
    }

    enum class TileItemType {
        INCLUDE_TAXES_FEES,
        AVAILABLE_HOTELS_ONLY,
    }
}

data class FilterToggleTileState(
    val isChecked: Boolean,
)

@Composable
internal fun FilterToggleTileContent(
    @StringRes labelResId: Int,
    uiState: FilterToggleTileState,
    onToggleChanged: () -> Unit,
) {
    val label = stringResource(labelResId)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggleChanged)
            .padding(vertical = generalDimens.space_demi_xlarge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = label,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .padding(end = generalDimens.space_small),
        )
        Switch(
            checked = uiState.isChecked,
            modifier = Modifier.semantics { contentDescription = label },
        )
    }
    HorizontalDivider(
        thickness = generalDimens.border_width_thin,
        color = colors.divider,
    )
}

@MrtPreview
@Composable
private fun FilterToggleTileContentPreview() {
    BonvoyTheme {
        FilterToggleTileContent(
            labelResId = R.string.SEARCH_FILTER_AVAILABLE_HOTELS_ONLY_TITLE,
            uiState = FilterToggleTileState(isChecked = true),
            onToggleChanged = {},
        )
    }
}
