package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.marriott.mrt.core.extensions.getOrDefault
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.launch

/**
 * This component including the column list, sticky header and following logics:
 * 1. while scroll column list, the sticky header will update the selected item on sticky header synchronously.
 * 2. when tap the item on sticky header, the column list also will scroll to the corresponding position synchronously.
 */
@Composable
fun StickySectionSyncList(
    modifier: Modifier = Modifier,
    listState: LazyListState,
    initial: Int = 0,
    showStickySection: Boolean = false,
    startIndexOfStickyHeader: Int = 0,
    lazyListContent: LazyListScope.() -> Unit,
    stickyContent: @Composable BoxScope.(index: Int, handleItemClick: (index: Int) -> Unit) -> Unit,
) {
    val coroutineScope = rememberCoroutineScope()
    val density = LocalDensity.current
    val horizontalNavigatorBarHeight = with(density) { (HORIZONTAL_NAVIGATOR_BAR_HEIGHT.dp).toPx() }
    var isStickyHeaderVisible by remember { mutableStateOf(false) }
    LaunchedEffect(listState, showStickySection) {
        snapshotFlow { listState.adjustedFirstVisibleItemIndex(horizontalNavigatorBarHeight) }
            .collect {
                isStickyHeaderVisible = showStickySection && it >= startIndexOfStickyHeader
            }
    }

    /**
     * disable user scroll the LazyColumn
     */
    var disableUserScroll by remember { mutableStateOf(false) }
    var selectedIndexOnStickyHeader by remember { mutableIntStateOf(initial) }

    LaunchedEffect(listState) {
        snapshotFlow { listState.adjustedFirstVisibleItemIndex(horizontalNavigatorBarHeight) }
            .filter { !disableUserScroll }
            .collect {
                selectedIndexOnStickyHeader = (it - startIndexOfStickyHeader).coerceAtLeast(0)
            }
    }

    fun scrollToListIndex(index: Int) {
        coroutineScope.launch {
            disableUserScroll = true
            try {
                listState.animateScrollToItem(index, -horizontalNavigatorBarHeight.toInt())
            } finally {
                disableUserScroll = false
            }
        }
    }

    Box(modifier = modifier) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            userScrollEnabled = !disableUserScroll,
            state = listState,
        ) {
            lazyListContent()
        }

        AnimatedVisibility(
            visible = isStickyHeaderVisible,
            enter = fadeIn(),
            exit = fadeOut(),
        ) {
            stickyContent(selectedIndexOnStickyHeader) {
                scrollToListIndex(it + startIndexOfStickyHeader)
            }
        }
    }
}

private fun LazyListState.adjustedFirstVisibleItemIndex(thresholdPx: Float): Int {
    val firstItemHeight = layoutInfo.visibleItemsInfo.getOrNull(0)?.size.getOrDefault()
    val offsetToNextItem = firstItemHeight - firstVisibleItemScrollOffset
    return if (offsetToNextItem <= thresholdPx) {
        firstVisibleItemIndex + 1
    } else {
        firstVisibleItemIndex
    }
}
