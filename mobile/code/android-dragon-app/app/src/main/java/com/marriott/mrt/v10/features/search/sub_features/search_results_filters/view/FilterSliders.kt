package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsDraggedAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.RangeSliderState
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderColors
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.extension.consumePointerChangesWhen
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

private val FilterSliderThumbSize = 32.dp
private val FilterSliderTrackHeight = 2.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilterRangeSliderView(
    minimum: Int,
    maximum: Int,
    selectedMin: Int,
    selectedMax: Int,
    onSelectionChanged: (List<Float>) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (minimum >= maximum) return

    val colors = filterSliderColors()
    val startInteractionSource = remember { MutableInteractionSource() }
    val endInteractionSource = remember { MutableInteractionSource() }
    val isStartDragged by startInteractionSource.collectIsDraggedAsState()
    val isEndDragged by endInteractionSource.collectIsDraggedAsState()
    val isRangeDragging = isStartDragged || isEndDragged

    Box(
        modifier = modifier.consumePointerChangesWhen(isRangeDragging),
    ) {
        RangeSlider(
            value = clampedRange(
                minimum = minimum,
                maximum = maximum,
                selectedMin = selectedMin,
                selectedMax = selectedMax,
            ),
            onValueChange = { range ->
                onSelectionChanged(listOf(range.start, range.endInclusive))
            },
            modifier = modifier,
            valueRange = minimum.toFloat()..maximum.toFloat(),
            onValueChangeFinished = null,
            colors = colors,
            startInteractionSource = startInteractionSource,
            endInteractionSource = endInteractionSource,
            startThumb = {
                FilterSliderCircleThumb(
                    interactionSource = startInteractionSource,
                )
            },
            endThumb = {
                FilterSliderCircleThumb(
                    interactionSource = endInteractionSource,
                )
            },
            track = { rangeSliderState ->
                FilterRangeSliderTrack(
                    rangeSliderState = rangeSliderState,
                    colors = colors,
                )
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FilterSliderView(
    minimum: Int,
    maximum: Int,
    value: Int,
    onSelectionChanged: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    if (minimum >= maximum) return

    val colors = filterSliderColors()
    val interactionSource = remember { MutableInteractionSource() }

    Slider(
        value = clampedValue(minimum = minimum, maximum = maximum, value = value),
        onValueChange = onSelectionChanged,
        modifier = modifier,
        valueRange = minimum.toFloat()..maximum.toFloat(),
        colors = colors,
        interactionSource = interactionSource,
        thumb = {
            FilterSliderCircleThumb(
                interactionSource = interactionSource,
            )
        },
        track = { sliderState ->
            FilterSliderTrack(
                sliderState = sliderState,
                colors = colors,
            )
        },
    )
}

private fun clampedRange(
    minimum: Int,
    maximum: Int,
    selectedMin: Int,
    selectedMax: Int,
): ClosedFloatingPointRange<Float> {
    val safeMin = selectedMin.coerceIn(minimum, maximum)
    val safeMax = selectedMax.coerceIn(minimum, maximum).coerceAtLeast(safeMin)
    return safeMin.toFloat()..safeMax.toFloat()
}

private fun clampedValue(minimum: Int, maximum: Int, value: Int): Float =
    value.coerceIn(minimum, maximum).toFloat()

@Composable
private fun FilterSliderCircleThumb(
    interactionSource: MutableInteractionSource,
) {
    Box(
        Modifier
            .size(FilterSliderThumbSize)
            .hoverable(interactionSource = interactionSource)
            .background(StaticBonvoyColors.action_background_inverse, CircleShape)
            .border(
                width = generalDimens.border_width_thin,
                color = colors.actionBorder,
                shape = CircleShape,
            ),
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterSliderTrack(
    sliderState: SliderState,
    colors: SliderColors,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    SliderDefaults.Track(
        sliderState = sliderState,
        trackInsideCornerSize = FilterSliderTrackHeight / 2,
        modifier = modifier.height(FilterSliderTrackHeight),
        enabled = enabled,
        colors = colors,
        thumbTrackGapSize = 0.dp,
        drawStopIndicator = null,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FilterRangeSliderTrack(
    rangeSliderState: RangeSliderState,
    colors: SliderColors,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    SliderDefaults.Track(
        rangeSliderState = rangeSliderState,
        trackInsideCornerSize = FilterSliderTrackHeight / 2,
        modifier = modifier.height(FilterSliderTrackHeight),
        enabled = enabled,
        colors = colors,
        thumbTrackGapSize = 0.dp,
        drawStopIndicator = null,
    )
}

@Composable
private fun filterSliderColors(): SliderColors {
    val isDark = isSystemInDarkTheme()
    return SliderDefaults.colors(
        thumbColor = colorResource(
            if (isDark) R.color.slider_thumb_dark_3 else R.color.slider_thumb_light_3,
        ),
        activeTrackColor = colorResource(
            if (isDark) R.color.slider_track_active_dark_3 else R.color.slider_track_active_light_3,
        ),
        inactiveTrackColor = colorResource(
            if (isDark) R.color.slider_track_inactive_dark_3 else R.color.slider_track_inactive_light_3,
        ),
    )
}

@MrtPreview
@Composable
private fun FilterRangeSliderViewPreview() {
    BonvoyTheme {
        FilterRangeSliderView(
            minimum = 1,
            maximum = 1_000,
            selectedMin = 100,
            selectedMax = 800,
            onSelectionChanged = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}

@MrtPreview
@Composable
private fun FilterSliderViewPreview() {
    BonvoyTheme {
        FilterSliderView(
            minimum = 0,
            maximum = 50,
            value = 25,
            onSelectionChanged = {},
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}
