package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInParent
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.noRippleClickable
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val INDICATOR_TOP_OFFSET = 0
private const val REQUIRED_SIZE_OFFSET = 1
private const val DEFAULT_FLOAT_VALUE = 0f
private const val INDICATOR_ANIMATION_DURATION_MILLIS = 300

/**
 * Copy from global MScrollingTabRow.kt
 * Horizontally scrolling tab row for Jetpack Compose.
 *
 * Displays a list of selectable tabs with animated indicator under the selected tab.
 * Keeps the selected tab visible by scrolling as needed. Tab positions and widths are
 * tracked for accurate indicator placement. Uses custom colors and dimensions from Bonvoy theme.
 *
 * @param selectedTabIndex Index of the currently selected tab.
 * @param tabs List of tab titles.
 * @param onTabSelected Callback when a tab is selected.
 * @param modifier Modifier for layout and styling.
 * @param indicatorColor Color for the selected tab indicator.
 * @param isTextColorTypeFixed true means using same TextColorType whatever the tab is selected or ont
 */
@Composable
fun ScrollingTabRow(
    modifier: Modifier = Modifier,
    selectedTabIndex: Int,
    tabs: List<String>,
    onTabSelected: (Int) -> Unit,
    isTextColorTypeFixed: Boolean = false,
    indicatorColor: Color
) {
    val scrollState = rememberScrollState()
    val coroutineScope = rememberCoroutineScope()
    val tabMetrics = remember { TabMetrics() }

    Column(modifier = modifier) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .background(LocalBonvoyColors.current.cardBackground)
        ) {
            Column {
                Row {
                    tabs.forEachIndexed { index, title ->
                        TabItem(
                            title = title,
                            index = index,
                            isSelected = selectedTabIndex == index,
                            isColorTypeFixed = isTextColorTypeFixed,
                            onTabClick = {
                                onTabSelected(index)
                                coroutineScope.launch {
                                    tabMetrics.scrollToTab(scrollState, index)
                                }
                            },
                            onMetricsUpdated = tabMetrics::updateMetrics
                        )
                    }
                }
                AnimatedIndicator(
                    selectedIndex = selectedTabIndex,
                    tabMetrics = tabMetrics,
                    indicatorColor = indicatorColor
                )
            }
        }
    }
}

/**
 * Composable function that displays a single tab item.
 *
 * Renders the tab's title and handles user interaction. When the tab is clicked,
 * it triggers the provided callback. It also measures its own size and position,
 * reporting these metrics to the parent for accurate indicator placement.
 *
 * @param title The text to display in the tab.
 * @param index The index of this tab in the tab row.
 * @param isSelected Whether this tab is currently selected.
 * @param onTabClick Callback invoked when the tab is clicked.
 * @param onMetricsUpdated Callback to report the tab's width, position, and text width.
 */
@Composable
private fun TabItem(
    title: String,
    index: Int,
    isColorTypeFixed: Boolean = false,
    isSelected: Boolean,
    onTabClick: () -> Unit,
    onMetricsUpdated: (Int, Float, Float, Float) -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .noRippleClickable(onClick = onTabClick)
            .onGloballyPositioned { coordinates ->
                onMetricsUpdated(
                    index,
                    coordinates.size.width.toFloat(),
                    coordinates.positionInParent().x,
                    DEFAULT_FLOAT_VALUE // Will be updated by Text
                )
            }
            .padding(horizontal = LocalBonvoyGeneralDimens.current.space_demi_large)
    ) {
        Text(
            text = title,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.MEDIUM,
            colorType = if (isColorTypeFixed) {
                Text.ColorType.DEFAULT
            } else {
                if (isSelected) {
                    Text.ColorType.DEFAULT
                } else {
                    Text.ColorType.ALTERNATE
                }
            },
            modifier = Modifier
                .onGloballyPositioned { coords ->
                    onMetricsUpdated(
                        index,
                        DEFAULT_FLOAT_VALUE,
                        DEFAULT_FLOAT_VALUE,
                        coords.size.width.toFloat()
                    )
                }
                .padding(vertical = LocalBonvoyGeneralDimens.current.space_demi_large)
        )
    }
}

/**
 * Composable function that draws and animates the tab indicator.
 *
 * Positions and animates the indicator under the selected tab using the provided
 * metrics. The indicator smoothly transitions its position and width when the
 * selected tab changes, providing visual feedback to the user.
 *
 * @param selectedIndex The index of the currently selected tab.
 * @param tabMetrics The [TabMetrics] instance providing indicator position and width.
 * @param indicatorColor The color to use for the indicator.
 */
@Composable
private fun AnimatedIndicator(
    selectedIndex: Int,
    tabMetrics: TabMetrics,
    indicatorColor: Color
) {
    val density = LocalDensity.current
    val metrics = tabMetrics.getMetrics(selectedIndex)
    val isPositioned = remember { mutableStateOf(false) }

    if (!isPositioned.value && metrics.textWidth > 0f) {
        LaunchedEffect(metrics) {
            isPositioned.value = true
        }
    }

    val indicatorOffset = if (!isPositioned.value) {
        metrics.indicatorOffset
    } else {
        animateFloatAsState(
            targetValue = metrics.indicatorOffset,
            animationSpec = tween(durationMillis = INDICATOR_ANIMATION_DURATION_MILLIS),
            label = "indicator_offset"
        ).value
    }

    val indicatorWidth = if (!isPositioned.value) {
        metrics.textWidth
    } else {
        animateFloatAsState(
            targetValue = metrics.textWidth,
            animationSpec = tween(durationMillis = INDICATOR_ANIMATION_DURATION_MILLIS),
            label = "indicator_width"
        ).value
    }

    Box(
        modifier = Modifier
            .offset { IntOffset(indicatorOffset.roundToInt(), INDICATOR_TOP_OFFSET) }
            .width(with(density) { indicatorWidth.toDp() })
            .height(LocalBonvoyGeneralDimens.current.indicator_thickness)
            .background(
                color = indicatorColor,
                shape = RoundedCornerShape(
                    topStart = LocalBonvoyGeneralDimens.current.member_image_vector_size,
                    topEnd = LocalBonvoyGeneralDimens.current.member_image_vector_size,
                )
            )
    )
}

private class TabMetrics {
    private val widths = mutableStateListOf<Float>()
    private val positions = mutableStateListOf<Float>()
    private val textWidths = mutableStateListOf<Float>()

    /**
     * Updates the stored metrics for a specific tab.
     *
     * This method is called whenever a tab or its text is (re)measured. It ensures that
     * the internal lists tracking tab widths, positions, and text widths are updated
     * with the latest values for the given tab index. Accurate metrics are essential
     * for correct indicator placement and scrolling behavior.
     *
     * @param index The index of the tab whose metrics are being updated.
     * @param width The full width of the tab, including padding.
     * @param position The x-coordinate of the tab's start position within the parent container.
     * @param textWidth The width of the tab's text content.
     */
    fun updateMetrics(index: Int, width: Float, position: Float, textWidth: Float) {
        ensureSize(index + REQUIRED_SIZE_OFFSET)
        if (width > 0) {
            widths[index] = width
            positions[index] = position
        }
        if (textWidth > 0) {
            textWidths[index] = textWidth
        }
    }

    /**
     * Retrieves the indicator's offset and width for the selected tab.
     *
     * Calculates the horizontal offset and width for the indicator so that it is
     * centered under the tab's text. If the metrics for the requested tab are not
     * available, returns default values. This method is used by the indicator
     * composable to animate to the correct position and size.
     *
     * @param index The index of the selected tab.
     * @return [IndicatorMetrics] containing the calculated offset and text width.
     */
    fun getMetrics(index: Int): IndicatorMetrics {
        if (index >= positions.size) {
            return IndicatorMetrics(
                DEFAULT_FLOAT_VALUE,
                DEFAULT_FLOAT_VALUE
            )
        }

        val offset = positions[index] + widths[index] / 2 - textWidths[index] / 2
        return IndicatorMetrics(offset, textWidths[index])
    }

    /**
     * Animates the scroll position to bring the selected tab into view.
     *
     * Calculates the scroll offset needed to center the selected tab in the visible
     * area of the tab row, then animates the scroll to that position. Ensures that
     * the selected tab is always visible and, if possible, centered in the viewport.
     *
     * @param scrollState The [ScrollState] controlling the horizontal scroll position.
     * @param index The index of the tab to scroll to.
     */
    suspend fun scrollToTab(scrollState: ScrollState, index: Int) {
        if (index >= positions.size) return

        val tabStart = positions[index]
        val tabWidth = widths[index]
        val viewportWidth = scrollState.viewportSize.toFloat()
        val targetScroll = (tabStart + tabWidth / 2 - viewportWidth / 2)
            .coerceIn(DEFAULT_FLOAT_VALUE, scrollState.maxValue.toFloat())

        scrollState.animateScrollTo(targetScroll.toInt())
    }

    /**
     * Ensures that the internal metric lists can store values for the given number of tabs.
     *
     * Expands the lists for tab widths, positions, and text widths as needed so that
     * metrics can be safely updated for any tab index up to the specified size.
     *
     * @param size The minimum required size for the internal lists.
     */
    private fun ensureSize(size: Int) {
        while (widths.size < size) {
            widths.add(DEFAULT_FLOAT_VALUE)
            positions.add(DEFAULT_FLOAT_VALUE)
            textWidths.add(DEFAULT_FLOAT_VALUE)
        }
    }
}

/**
 * Holds the calculated offset and width for the tab indicator.
 *
 * Used to position and size the indicator so that it appears centered under the
 * selected tab's text. The offset is the horizontal distance from the start of
 * the tab row, and the textWidth is the width of the tab's text content.
 *
 * @property indicatorOffset The horizontal offset for the indicator.
 * @property textWidth The width of the indicator, matching the tab's text width.
 */
private data class IndicatorMetrics(
    val indicatorOffset: Float,
    val textWidth: Float
)

@MrtPreview
@Composable
private fun PreviewScrollingTabRowFewTabs() {
    BonvoyTheme {
        var selectedTab by remember { mutableIntStateOf(0) }
        ScrollingTabRow(
            selectedTabIndex = selectedTab,
            tabs = listOf("Overview", "Details", "Reviews"),
            onTabSelected = { selectedTab = it },
            indicatorColor = brandColors.brandFairfield.primaryButton
        )
    }
}

@MrtPreview
@Composable
private fun PreviewScrollingTabRowManyTabs() {
    BonvoyTheme {
        var selectedTab by remember { mutableIntStateOf(0) }
        ScrollingTabRow(
            selectedTabIndex = selectedTab,
            tabs = listOf(
                "Overview",
                "Amenities",
                "Location",
                "Reviews",
                "Gallery",
                "Policies",
                "FAQs"
            ),
            onTabSelected = { selectedTab = it },
            indicatorColor = brandColors.brandFairfield.primaryButton
        )
    }
}

@MrtPreview
@Composable
private fun PreviewScrollingTabRowLongTitles() {
    BonvoyTheme {
        var selectedTab by remember { mutableIntStateOf(0) }
        ScrollingTabRow(
            selectedTabIndex = selectedTab,
            tabs = listOf(
                "Hotel Information",
                "Room Amenities",
                "Guest Reviews",
                "Photo Gallery"
            ),
            onTabSelected = { selectedTab = it },
            indicatorColor = brandColors.brandFairfield.primaryButton
        )
    }
}

@MrtPreview
@Composable
private fun PreviewScrollingTabRowSingleTab() {
    BonvoyTheme {
        var selectedTab by remember { mutableIntStateOf(0) }
        ScrollingTabRow(
            selectedTabIndex = selectedTab,
            tabs = listOf("Overview"),
            onTabSelected = { selectedTab = it },
            indicatorColor = brandColors.brandFairfield.primaryButton
        )
    }
}
