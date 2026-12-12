package com.marriott.mrt.v10.features.discovery.utils

import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.staggeredgrid.LazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow

/**
 * @param offset If the scroll has an offset at the initial position,
 * set [offset] to make sure scrollMoved is false at the initial state.
 */
@Composable
internal fun ScrollStateObserver(
    lazyListState: LazyListState,
    offset: Int = 0,
    onScrollStateChanged: (Boolean) -> Unit
) {
    LaunchedEffect(lazyListState) {
        snapshotFlow {
            lazyListState.firstVisibleItemIndex > 0 || lazyListState.firstVisibleItemScrollOffset - offset > 0
        }.collect { scrollMoved ->
            onScrollStateChanged(scrollMoved)
        }
    }
}

/**
 * @param offset If the scroll has an offset at the initial position,
 * set [offset] to make sure scrollMoved is false at the initial state.
 */
@Composable
internal fun ScrollStateObserver(
    lazyStaggeredGridState: LazyStaggeredGridState,
    offset: Int = 0,
    onScrollStateChanged: (Boolean) -> Unit
) {
    LaunchedEffect(lazyStaggeredGridState) {
        snapshotFlow {
            lazyStaggeredGridState.firstVisibleItemIndex > 0 || lazyStaggeredGridState.firstVisibleItemScrollOffset - offset > 0
        }.collect { scrollMoved ->
            onScrollStateChanged(scrollMoved)
        }
    }
}
