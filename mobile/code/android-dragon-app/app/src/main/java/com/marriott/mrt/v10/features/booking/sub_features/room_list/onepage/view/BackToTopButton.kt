package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.dropShadow
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@Composable
@OptIn(ExperimentalMaterial3Api::class)
internal fun BoxScope.BackToTopButton(
    listState: LazyListState,
    sheetState: BottomSheetScaffoldState,
    onListContentPaddingChanged: (Dp) -> Unit,
    onBackToTopClick: () -> Unit
) {
    val itemHeights = rememberSaveable(saver = itemHeightsSaver) {
        mutableStateMapOf()
    }

    LaunchedEffect(listState) {
        snapshotFlow {
            listState.layoutInfo.visibleItemsInfo
        }.collect { visibleItems ->
            visibleItems.forEach { item ->
                if (itemHeights[item.index] != item.size) {
                    itemHeights[item.index] = item.size
                }
            }
        }
    }

    val visible by remember {
        derivedStateOf {
            val viewportHeight = listState.layoutInfo.viewportSize.height
            if (viewportHeight <= 0) return@derivedStateOf false

            listState.contentScrollOffsetPx(itemHeights) >= viewportHeight
        }
    }

    var executeBackToTop by remember { mutableStateOf(false) }
    if (executeBackToTop) {
        LaunchedEffect(Unit) {
            try {
                listState.animateScrollToItem(index = 0)
                sheetState.bottomSheetState.show()
            } finally {
                executeBackToTop = false
            }
        }
    }

    if (!visible) {
        LaunchedEffect(Unit) {
            onListContentPaddingChanged(0.dp)
        }
    }

    AnimatedVisibility(
        visible = visible,
        modifier = Modifier.align(Alignment.BottomCenter),
        enter = slideInVertically { it },
        exit = slideOutVertically { it },
    ) {
        val generalDimens = generalDimens
        val shape = remember { RoundedCornerShape(size = generalDimens.space_demi_xlarge) }

        val density = LocalDensity.current

        Row(
            modifier = Modifier
                .onSizeChanged { size ->
                    onListContentPaddingChanged(
                        with(density) { size.height.toDp() }
                    )
                }
                .navigationBarsPadding()
                .padding(bottom = generalDimens.space_demi_large)
                .wrapContentSize()
                .dropShadow(
                    color = Color.Black.copy(alpha = 0.25f),
                    offsetY = 7.dp,
                    blur = 20.dp,
                    shape = shape,
                )
                .clip(shape = shape)
                .background(colors.contentBackground)
                .clickable {
                    onBackToTopClick()
                    executeBackToTop = true
                }
                .padding(
                    horizontal = generalDimens.space_demi_xlarge,
                    vertical = generalDimens.space_demi_large,
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_back_to_top),
                contentDescription = null,
                tint = colors.iconDefault,
            )

            Text(
                text = stringResource(R.string.BACK_TO_TOP),
                type = Text.Type.BUTTON,
                textSize = Text.Size.SMALL,
            )
        }
    }
}

private fun LazyListState.contentScrollOffsetPx(itemHeights: Map<Int, Int>): Int {
    if (firstVisibleItemIndex == 0) return firstVisibleItemScrollOffset

    val precedingHeight = (0 until firstVisibleItemIndex).sumOf { itemHeights[it] ?: 0 }
    return precedingHeight + firstVisibleItemScrollOffset
}

private val itemHeightsSaver = listSaver<SnapshotStateMap<Int, Int>, Int>(
    save = { heights ->
        heights.flatMap { (index, height) -> listOf(index, height) }
    },
    restore = { values ->
        mutableStateMapOf<Int, Int>().apply {
            values.chunked(2).forEach { (index, height) ->
                this[index] = height
            }
        }
    },
)
