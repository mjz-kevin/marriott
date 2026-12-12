package com.marriott.mrt.bonvoy_components.layouts

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListState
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
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.layouts.header.CollapsedHeader
import com.marriott.mrt.bonvoy_components.layouts.header.ExpandedHeader
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

/**
 * A [CollapsableHeaderScreen] variant that shares scroll state with its content and only
 * collapses/expands the title when the content has scrolled to the top.
 *
 * Use the [ScrollState] overload with [androidx.compose.foundation.verticalScroll] content, or the
 * [LazyListState] overload with [androidx.compose.foundation.lazy.LazyColumn] content. The same state
 * instance must be passed to both this composable and the content scroll container.
 */
@Composable
fun ContentAwareCollapsableHeaderScreen(
    title: String,
    @DrawableRes leftIconNavigationResource: Int,
    @StringRes leftNavigationContentDescriptionResource: Int? = null,
    removeCollapsedBottomPadding: Boolean = false,
    showDivider: Boolean = true,
    onNavigationClick: () -> Unit,
    topBarContent: @Composable () -> Unit = {},
    contentScrollState: ScrollState,
    content: @Composable (PaddingValues, ScrollState) -> Unit,
) {
    ContentAwareCollapsableHeaderScreen(
        title = title,
        leftIconNavigationResource = leftIconNavigationResource,
        leftNavigationContentDescriptionResource = leftNavigationContentDescriptionResource,
        removeCollapsedBottomPadding = removeCollapsedBottomPadding,
        showDivider = showDivider,
        onNavigationClick = onNavigationClick,
        topBarContent = topBarContent,
        isContentAtTop = { contentScrollState.isAtTop() },
        content = { paddingValues -> content(paddingValues, contentScrollState) },
    )
}

@Composable
private fun ContentAwareCollapsableHeaderScreen(
    title: String,
    @DrawableRes leftIconNavigationResource: Int,
    @StringRes leftNavigationContentDescriptionResource: Int? = null,
    removeCollapsedBottomPadding: Boolean = false,
    showDivider: Boolean = true,
    onNavigationClick: () -> Unit,
    topBarContent: @Composable () -> Unit = {},
    isContentAtTop: () -> Boolean,
    content: @Composable (PaddingValues) -> Unit,
) {
    val density = LocalDensity.current
    val minHeaderScrollRangePx = with(density) { MIN_CONTENT_SCROLL_ANIMATION_RANGE_DP.dp.toPx() }
    val maxHeaderScrollRangePx = with(density) { MAX_CONTENT_SCROLL_ANIMATION_RANGE_DP.dp.toPx() }
    val maxHeaderCollapsePx = maxHeaderScrollRangePx - minHeaderScrollRangePx
    var headerOffsetPx by remember { mutableFloatStateOf(0f) }

    val nestedScrollConnection = remember(maxHeaderCollapsePx) {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (!isContentAtTop()) {
                    return Offset.Zero
                }
                val (newOffset, consumed) = snapHeaderAtTop(
                    delta = available.y,
                    headerOffsetPx = headerOffsetPx,
                    maxHeaderCollapsePx = maxHeaderCollapsePx,
                )
                if (consumed != 0f) {
                    headerOffsetPx = newOffset
                }
                return Offset(0f, consumed)
            }

            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource,
            ): Offset {
                return when {
                    !isContentAtTop() -> {
                        Offset.Zero
                    }

                    available.y != 0f -> {
                        val (newOffset, consumedY) = snapHeaderAtTop(
                            delta = available.y,
                            headerOffsetPx = headerOffsetPx,
                            maxHeaderCollapsePx = maxHeaderCollapsePx,
                        )
                        if (consumedY != 0f) {
                            headerOffsetPx = newOffset
                        }
                        Offset(0f, consumedY)
                    }

                    else -> {
                        when {
                            consumed.y > 0f && headerOffsetPx < 0f -> {
                                headerOffsetPx = 0f
                            }

                            consumed.y < 0f && headerOffsetPx > -maxHeaderCollapsePx -> {
                                headerOffsetPx = -maxHeaderCollapsePx
                            }
                        }
                        Offset.Zero
                    }
                }
            }

            override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
                if (!isContentAtTop() || available.y == 0f) {
                    return Velocity.Zero
                }
                val (newOffset, _) = snapHeaderAtTop(
                    delta = available.y,
                    headerOffsetPx = headerOffsetPx,
                    maxHeaderCollapsePx = maxHeaderCollapsePx,
                )
                headerOffsetPx = newOffset
                return Velocity.Zero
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
                    maxOffset = -maxHeaderCollapsePx,
                    leftNavigationIconResource = leftIconNavigationResource,
                    leftNavigationContentDescriptionResource = leftNavigationContentDescriptionResource,
                    showDivider = showDivider,
                    removeBottomPadding = removeCollapsedBottomPadding,
                )
                ExpandedHeader(
                    title = title,
                    headerOffsetPx = headerOffsetPx,
                    minContentScrollRange = MAX_CONTENT_SCROLL_ANIMATION_RANGE_DP.dp,
                )
                topBarContent()
            }
        },
        content = content,
        contentColor = BonvoyTheme.colors.contentBackground,
        containerColor = BonvoyTheme.colors.contentBackground,
    )
}

private fun ScrollState.isAtTop(): Boolean = value == 0

private fun snapHeaderAtTop(
    delta: Float,
    headerOffsetPx: Float,
    maxHeaderCollapsePx: Float,
): Pair<Float, Float> {
    if (delta == 0f) {
        return headerOffsetPx to 0f
    }

    return when {
        delta > 0f && headerOffsetPx < 0f -> 0f to delta
        delta < 0f && headerOffsetPx > -maxHeaderCollapsePx -> -maxHeaderCollapsePx to delta
        else -> headerOffsetPx to 0f
    }
}

private const val MIN_CONTENT_SCROLL_ANIMATION_RANGE_DP = 0
private const val MAX_CONTENT_SCROLL_ANIMATION_RANGE_DP = 49
