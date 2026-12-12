package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isWithinRange
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.FilterRangeSliderView
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersDependencyProvider
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntent
import com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view_model.SearchResultsFiltersIntentLambda
import java.text.DecimalFormat
import java.util.Locale

/**
 * A header label and numeric RangeSlider for a filter on the [SearchResultsFiltersFragment] screen.
 */
class FilterRangeSliderTileListItem(
    @param:StringRes private val labelResId: Int,
    val tileItemType: TileItemType,
    private val initialLabelPlaceholder: String? = null,
    private val initialMin: Int,
    private val initialSelectedMin: Int = initialMin,
    private val initialMax: Int,
    private val initialSelectedMax: Int = initialMax,
    private val initialIsVisible: Boolean,
    private val decimalFormat: DecimalFormat,
    private val dependencies: SearchResultsFiltersDependencyProvider,
) : SearchResultsFiltersContentBaseItem<FilterRangeSliderTileState>(),
    SearchResultsFiltersDependencyProvider by dependencies {

    val isVisible: Boolean
        get() = currentState.isVisible

    override fun buildInitialState() = FilterRangeSliderTileState(
        labelPlaceholder = initialLabelPlaceholder,
        minimum = initialMin,
        maximum = initialMax,
        selectedMinimum = initialSelectedMin,
        selectedMaximum = initialSelectedMax,
        isVisible = initialIsVisible,
    )

    @Composable
    override fun Content(processIntent: SearchResultsFiltersIntentLambda) {
        Content(showDivider = true)
    }

    @Composable
    fun Content(showDivider: Boolean) {
        if (!currentState.isVisible) return

        FilterRangeSliderTileContent(
            labelResId = labelResId,
            tileItemType = tileItemType,
            uiState = currentState,
            decimalFormat = decimalFormat,
            contentResolver = contentResolver,
            onSelectionChanged = ::onSelectionChanged,
            showDivider = showDivider,
        )
    }

    private fun onSelectionChanged(values: List<Float>) {
        updateState {
            copy(
                selectedMinimum = values.first().toInt(),
                selectedMaximum = values.last().toInt(),
            )
        }
        processContentIntent(SearchResultsFiltersIntent.OnFilterChanged)
    }

    fun setVisibility(isVisible: Boolean) {
        updateState { copy(isVisible = isVisible) }
    }

    fun getSelectedMinValueFilter(): Int? = if (currentState.selectedMinimum != currentState.minimum) {
        currentState.selectedMinimum
    } else {
        null
    }

    fun getSelectedMaxValueFilter(): Int? = if (currentState.selectedMaximum != currentState.maximum) {
        currentState.selectedMaximum
    } else {
        null
    }

    fun updateLabelPlaceholder(placeholder: String) {
        updateState { copy(labelPlaceholder = placeholder) }
    }

    fun updateRangeAndSelection(min: Int?, max: Int?, selectedMin: Int?, selectedMax: Int?) {
        val updatedMinimum = min ?: currentState.minimum
        val updatedMaximum = max ?: currentState.maximum

        if (selectedMin.isWithinRange(updatedMinimum, updatedMaximum) == false ||
            selectedMax.isWithinRange(updatedMinimum, updatedMaximum) == false
        ) {
            updateState {
                copy(
                    minimum = updatedMinimum,
                    maximum = updatedMaximum,
                    selectedMinimum = updatedMinimum,
                    selectedMaximum = updatedMaximum,
                )
            }
        } else {
            updateState {
                copy(
                    minimum = updatedMinimum,
                    maximum = updatedMaximum,
                    selectedMinimum = selectedMin.getOrDefault(updatedMinimum),
                    selectedMaximum = selectedMax.getOrDefault(updatedMaximum),
                )
            }
        }
    }

    fun clearFilter() {
        updateState {
            copy(
                selectedMinimum = minimum,
                selectedMaximum = maximum,
            )
        }
    }

    enum class TileItemType {
        PRICE,
        POINTS,
    }
}

data class FilterRangeSliderTileState(
    val labelPlaceholder: String?,
    val minimum: Int,
    val maximum: Int,
    val selectedMinimum: Int,
    val selectedMaximum: Int,
    val isVisible: Boolean,
)

@Composable
internal fun FilterRangeSliderTileContent(
    @StringRes labelResId: Int,
    tileItemType: FilterRangeSliderTileListItem.TileItemType,
    uiState: FilterRangeSliderTileState,
    decimalFormat: DecimalFormat,
    contentResolver: MRTContentResolver,
    onSelectionChanged: (List<Float>) -> Unit,
    showDivider: Boolean = true,
) {
    val heading = uiState.labelPlaceholder?.let {
        stringResource(labelResId, it)
    } ?: stringResource(labelResId)

    val selectedMinText = decimalFormat.format(uiState.selectedMinimum)
    val selectedMaxText = decimalFormat.format(uiState.selectedMaximum)
    val selectedMinContentDescription = getSelectedMinContentDescription(
        selectedMin = uiState.selectedMinimum,
        currency = uiState.labelPlaceholder,
        tileItemType = tileItemType,
        decimalFormat = decimalFormat,
        contentResolver = contentResolver,
    )
    val selectedMaxContentDescription = getSelectedMaxContentDescription(
        selectedMax = uiState.selectedMaximum,
        currency = uiState.labelPlaceholder,
        tileItemType = tileItemType,
        decimalFormat = decimalFormat,
        contentResolver = contentResolver,
    )

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = heading,
            type = Text.Type.OVERLINE,
            textSize = Text.Size.MEDIUM,
            modifier = Modifier.padding(
                top = generalDimens.space_demi_xlarge,
                bottom = generalDimens.space_medium
            ),
        )
        FilterRangeSliderView(
            minimum = uiState.minimum,
            maximum = uiState.maximum,
            selectedMin = uiState.selectedMinimum,
            selectedMax = uiState.selectedMaximum,
            onSelectionChanged = onSelectionChanged,
            modifier = Modifier
                .fillMaxWidth()
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    bottom = if (showDivider) generalDimens.space_large else generalDimens.space_none
                ),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = selectedMinText,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier
                    .semantics { contentDescription = selectedMinContentDescription },
            )
            Text(
                text = selectedMaxText,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier
                    .semantics { contentDescription = selectedMaxContentDescription },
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

private fun getSelectedMinContentDescription(
    selectedMin: Int,
    currency: String?,
    tileItemType: FilterRangeSliderTileListItem.TileItemType,
    decimalFormat: DecimalFormat,
    contentResolver: MRTContentResolver,
): String = listOf(
    contentResolver.getString(R.string.FILTER_SLIDER_MINIMUM_PRICE),
    decimalFormat.format(selectedMin),
    if (tileItemType == FilterRangeSliderTileListItem.TileItemType.PRICE) {
        currency
    } else {
        contentResolver.getString(R.string.PROPERTY_SEARCH_SORT_OPTIONS_POINTS)
    },
).joinToString()

private fun getSelectedMaxContentDescription(
    selectedMax: Int,
    currency: String?,
    tileItemType: FilterRangeSliderTileListItem.TileItemType,
    decimalFormat: DecimalFormat,
    contentResolver: MRTContentResolver,
): String = listOf(
    contentResolver.getString(R.string.FILTER_SLIDER_MAXIMUM_PRICE),
    decimalFormat.format(selectedMax),
    if (tileItemType == FilterRangeSliderTileListItem.TileItemType.PRICE) {
        currency
    } else {
        contentResolver.getString(R.string.PROPERTY_SEARCH_SORT_OPTIONS_POINTS)
    },
).joinToString()

@MrtPreview
@Composable
private fun FilterRangeSliderTileContentPricePreview() {
    BonvoyTheme {
        FilterRangeSliderTileContent(
            labelResId = R.string.SEARCH_FILTER_RANGE_SLIDER_TITLE,
            tileItemType = FilterRangeSliderTileListItem.TileItemType.PRICE,
            uiState = FilterRangeSliderTileState(
                labelPlaceholder = "USD",
                minimum = 50,
                maximum = 1_000,
                selectedMinimum = 100,
                selectedMaximum = 800,
                isVisible = true,
            ),
            decimalFormat = DecimalFormat("#,###,##0"),
            contentResolver = previewContentResolver(),
            onSelectionChanged = {},
        )
    }
}

private fun previewContentResolver(): MRTContentResolver = object : MRTContentResolver {
    override fun getString(id: Int): String = ""

    override fun getString(id: Int, locale: Locale): String = ""

    override fun getString(id: Int, vararg formatArgs: Any): String = ""

    override fun getQuantityString(id: Int, quantity: Int): String = ""

    override fun getQuantityString(id: Int, quantity: Int, vararg formatArgs: Any): String = ""

    override fun getStringArray(resourceId: Int): Array<String> = emptyArray()
}
