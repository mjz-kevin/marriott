package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun SnapLazyRow(
    modifier: Modifier = Modifier,
    lazyListState: LazyListState = rememberLazyListState(),
    snapPosition: SnapPosition = SnapPosition.Start,
    contentPadding: PaddingValues = PaddingValues(
        horizontal = BonvoyTheme.generalDimens.space_xlarge
    ),
    horizontalArrangement: Arrangement.Horizontal = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large),
    content: LazyListScope.() -> Unit
) {
    val snapFlingBehavior = rememberSnapFlingBehavior(lazyListState, snapPosition)
    LazyRow(
        modifier = modifier,
        state = lazyListState,
        flingBehavior = snapFlingBehavior,
        contentPadding = contentPadding,
        horizontalArrangement = horizontalArrangement,
        content = content
    )
}
