package com.marriott.mrt.bonvoy_components.layouts

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.layouts.header.CollapsedHeader
import com.marriott.mrt.bonvoy_components.layouts.header.ExpandedHeader
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

/**
 * A composable that implements a screen with a collapsing header and scrollable content.
 *
 * This composable provides a layout with a header that collapses as the user scrolls down the content
 * and expands as the user scrolls up. It utilizes `Scaffold` for basic screen structure,
 * `nestedScroll` for the collapsing header behavior, and `verticalScroll` for the main content area.
 *
 * @param title The title text to be displayed in both the expanded and collapsed header.
 * @param leftIconNavigationResource The drawable resource ID for the navigation icon (e.g., a back arrow)
 *                                  displayed in the collapsed header.
 * @param leftNavigationContentDescriptionResource The string resource ID for the content description of the
 *                                             navigation icon (for accessibility).
 * @param removeCollapsedBottomPadding If true, removes the bottom padding animation from the collapsed header
 *                                     and keeps it at 0.dp.
 * @param showDivider If true, displays a divider below the collapsed header when collapse progress is greater
 *                    than 0.
 * @param onNavigationClick A callback function invoked when the navigation icon is clicked.
 * @param topBarContent Additional composable content to be displayed below the header sections.
 * @param content The composable content to be displayed below the collapsing header. This will be scrollable.
 *
 *  The collapsing header consists of two main parts:
 *   - **Expanded Header:**  [ExpandedHeader] - Visible when the content is scrolled to the top.
 *   - **Collapsed Header:** [CollapsedHeader] -  Visible when the content is scrolled down, providing
 *      navigation controls and a condensed title.
 *
 *  The scroll behavior is controlled by a [NestedScrollConnection], which manages how scrolling events are
 *  distributed between the collapsing header and the scrollable content.  The `headerOffsetPx` state variable
 *  tracks the current amount of collapse, between `minHeaderScrollRangePx` (fully expanded) and
 *  `maxHeaderScrollRangePx` (fully collapsed).
 */
@Composable
fun CollapsableHeaderScreen(
    title: String,
    @DrawableRes leftIconNavigationResource: Int,
    @StringRes leftNavigationContentDescriptionResource: Int? = null,
    removeCollapsedBottomPadding: Boolean = false,
    showDivider: Boolean = true,
    onNavigationClick: () -> Unit,
    topBarContent: @Composable () -> Unit = {},
    content: @Composable (PaddingValues) -> Unit
) {
    val density = LocalDensity.current
    val minHeaderScrollRangePx = with(density) { minContentScrollAnimationRange.dp.toPx() }
    val maxHeaderScrollRangePx = with(density) { maxContentScrollAnimationRange.dp.toPx() }
    var headerOffsetPx by remember { mutableFloatStateOf(0f) }
    val scrollState = rememberScrollState()

    val nestedScrollConnection = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                val delta = available.y
                if (delta > 0 && scrollState.value > maxHeaderScrollRangePx) return Offset.Zero
                val newOffset = headerOffsetPx + delta
                headerOffsetPx =
                    newOffset.coerceIn(-(maxHeaderScrollRangePx - minHeaderScrollRangePx), 0f)
                return Offset(0f, delta - (newOffset - headerOffsetPx))
            }
        }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(nestedScrollConnection),
        topBar = {
            Column {
                CollapsedHeader(
                    title = title,
                    onNavigationBackClick = onNavigationClick,
                    headerOffsetPx = headerOffsetPx,
                    maxOffset = -(maxHeaderScrollRangePx - minHeaderScrollRangePx),
                    leftNavigationIconResource = leftIconNavigationResource,
                    leftNavigationContentDescriptionResource = leftNavigationContentDescriptionResource,
                    showDivider = showDivider,
                    removeBottomPadding = removeCollapsedBottomPadding
                )
                ExpandedHeader(
                    title = title,
                    headerOffsetPx = headerOffsetPx,
                    minContentScrollRange = maxContentScrollAnimationRange.dp,
                )
                topBarContent()
            }
        },
        content = { paddingValues ->
            content(paddingValues)
        },
        contentColor = BonvoyTheme.colors.contentBackground,
        containerColor = BonvoyTheme.colors.contentBackground
    )
}

private const val minContentScrollAnimationRange = 0
private const val maxContentScrollAnimationRange = 49
