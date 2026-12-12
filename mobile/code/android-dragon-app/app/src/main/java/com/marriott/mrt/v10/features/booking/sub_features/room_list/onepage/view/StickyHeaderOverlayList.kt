package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyListItemInfo
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

private const val STICKY_HEADER_ANIMATION_DURATION_MS = 300

data class StickyHeaderScrollContext(
    val listState: LazyListState,
    val listTopInWindow: Float,
    val showThresholdPx: Float,
    val hideThresholdPx: Float,
)

@Stable
data class StickyHeaderVisibilityState<T>(
    val isVisible: Boolean,
    val activeTarget: T?,
    val displayedTarget: T?,
)

object StickyHeaderOverlayDefaults {
    val showThreshold: Dp = 80.dp
    val hideThreshold: Dp = 112.dp

    val enterTransition: EnterTransition = fadeIn(
        animationSpec = tween(
            durationMillis = STICKY_HEADER_ANIMATION_DURATION_MS,
            easing = LinearOutSlowInEasing,
        ),
    )
    val exitTransition: ExitTransition = fadeOut(
        animationSpec = tween(
            durationMillis = STICKY_HEADER_ANIMATION_DURATION_MS,
            easing = LinearOutSlowInEasing,
        ),
    )
}

fun shouldShowStickyHeaderAtAnchor(
    listTopInWindow: Float,
    anchorTopInWindow: Float,
    contentBottomFromListTop: Int,
    showThresholdPx: Float,
    hideThresholdPx: Float,
): Boolean {
    val anchorOffsetFromListTop = anchorTopInWindow - listTopInWindow
    return anchorOffsetFromListTop < showThresholdPx && contentBottomFromListTop >= hideThresholdPx
}

fun LazyListState.firstVisibleItemInfo(
    items: List<Any>,
    predicate: (index: Int, item: Any) -> Boolean,
): LazyListItemInfo? {
    return layoutInfo.visibleItemsInfo.firstOrNull { itemInfo ->
        items.getOrNull(itemInfo.index)?.let { item -> predicate(itemInfo.index, item) } == true
    }
}

@Composable
fun <T> rememberStickyHeaderVisibilityState(
    listState: LazyListState,
    listTopInWindow: Float,
    showThresholdPx: Float,
    hideThresholdPx: Float,
    resolveStickyTarget: (StickyHeaderScrollContext) -> T?,
): StickyHeaderVisibilityState<T> {
    val currentResolveStickyTarget by rememberUpdatedState(resolveStickyTarget)
    val activeTarget by remember(
        listState,
        listTopInWindow,
        showThresholdPx,
        hideThresholdPx,
    ) {
        derivedStateOf {
            currentResolveStickyTarget(
                StickyHeaderScrollContext(
                    listState = listState,
                    listTopInWindow = listTopInWindow,
                    showThresholdPx = showThresholdPx,
                    hideThresholdPx = hideThresholdPx,
                ),
            )
        }
    }
    var displayedTarget by remember { mutableStateOf<T?>(null) }
    if (activeTarget != null) {
        displayedTarget = activeTarget
    }
    return StickyHeaderVisibilityState(
        isVisible = activeTarget != null,
        activeTarget = activeTarget,
        displayedTarget = displayedTarget,
    )
}

@Composable
fun <T> StickyHeaderOverlayList(
    modifier: Modifier = Modifier,
    listState: LazyListState,
    showThreshold: Dp = StickyHeaderOverlayDefaults.showThreshold,
    hideThreshold: Dp = StickyHeaderOverlayDefaults.hideThreshold,
    enterTransition: EnterTransition = StickyHeaderOverlayDefaults.enterTransition,
    exitTransition: ExitTransition = StickyHeaderOverlayDefaults.exitTransition,
    stickyHeaderAlignment: Alignment = Alignment.TopStart,
    resolveStickyTarget: (StickyHeaderScrollContext) -> T?,
    listContent: @Composable () -> Unit,
    stickyHeader: @Composable (target: T) -> Unit,
) {
    val density = LocalDensity.current
    val showThresholdPx = remember(density, showThreshold) {
        with(density) { showThreshold.toPx() }
    }
    val hideThresholdPx = remember(density, hideThreshold) {
        with(density) { hideThreshold.toPx() }
    }
    var listTopInWindow by remember { mutableFloatStateOf(Float.NaN) }
    val visibilityState = rememberStickyHeaderVisibilityState(
        listState = listState,
        listTopInWindow = listTopInWindow,
        showThresholdPx = showThresholdPx,
        hideThresholdPx = hideThresholdPx,
        resolveStickyTarget = resolveStickyTarget,
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .onGloballyPositioned { coordinates ->
                listTopInWindow = coordinates.positionInWindow().y
            },
    ) {
        listContent()
        AnimatedVisibility(
            visible = visibilityState.isVisible,
            modifier = Modifier.align(stickyHeaderAlignment),
            enter = enterTransition,
            exit = exitTransition,
        ) {
            visibilityState.displayedTarget?.let { target ->
                stickyHeader(target)
            }
        }
    }
}
