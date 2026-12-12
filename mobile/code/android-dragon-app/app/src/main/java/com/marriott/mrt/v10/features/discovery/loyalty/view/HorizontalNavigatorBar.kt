package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.basic.Divider
import com.marriott.mrt.bonvoy_components.composables.CustomPrimaryButton
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.extension.consumeHorizontalNestedScroll
import com.marriott.mrt.bonvoy_components.extension.interceptAllTouch
import com.marriott.mrt.bonvoy_components.extension.shadow
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getSolidColorByLevelType
import java.text.NumberFormat
import java.util.Locale

const val HORIZONTAL_NAVIGATOR_BAR_HEIGHT = 52

@Composable
fun HorizontalNavigatorBar(
    navigators: List<NavigatorItem>,
    levelType: String?,
    points: Int?,
    initial: Int = 0,
    onItemClick: (index: Int, navigatorItem: NavigatorItem) -> Unit = { _, _ -> },
) {
    val formattedPoints = remember(points) {
        if (points == null) return@remember null

        NumberFormat.getInstance(Locale.getDefault()).format(points)
    }
    HorizontalNavigatorBar(
        navigators = navigators,
        backgroundColor = levelType.getSolidColorByLevelType(),
        showEndFixedContent = points != null,
        initial = if (navigators.isEmpty()) 0 else initial.coerceIn(0, navigators.size - 1),
        onItemClick = onItemClick,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_star_black_10),
            contentDescription = null,
            tint = colors.iconDefaultInverse,
        )
        Spacer(modifier = Modifier.width(generalDimens.space_small))
        Text(
            text = formattedPoints.orEmpty(),
            type = Text.Type.BUTTON,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.base_20),
            maxLines = 1,
        )
    }
}

@Composable
private fun HorizontalNavigatorBar(
    navigators: List<NavigatorItem>,
    backgroundColor: Color,
    initial: Int = 0,
    showEndFixedContent: Boolean = false,
    onItemClick: (index: Int, navigatorItem: NavigatorItem) -> Unit,
    endFixedContent: @Composable RowScope.() -> Unit,
) {
    var selectedIndex by remember(initial) { mutableIntStateOf(initial) }
    val state = rememberLazyListState(initialFirstVisibleItemIndex = selectedIndex)
    LaunchedEffect(selectedIndex) {
        val first = state.getFirstFullyVisibleItemIndex()
        val last = state.getLastFullyVisibleItemIndex()
        if (selectedIndex !in first..last) {
            state.animateScrollToItem(selectedIndex, 0)
        }
    }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(HORIZONTAL_NAVIGATOR_BAR_HEIGHT.dp)
                .background(backgroundColor)
                .clipToBounds()
                .interceptAllTouch()
                .consumeHorizontalNestedScroll(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            LazyRow(
                modifier = Modifier.weight(1f),
                contentPadding = PaddingValues(
                    horizontal = generalDimens.space_xlarge,
                    vertical = generalDimens.space_medium,
                ),
                state = state,
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_demi_xlarge),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                items(navigators.size) { index ->
                    val item = navigators[index]
                    Navigator(index, selectedIndex, item) { index, item ->
                        selectedIndex = index
                        onItemClick(index, item)
                    }
                }
            }
            if (showEndFixedContent) {
                Row(
                    modifier = Modifier
                        .fillMaxHeight()
                        .shadow(
                            offsetX = 0.dp,
                            offsetY = 4.dp,
                            blurRadius = 20.dp,
                            spread = 0.dp,
                            color = StaticBonvoyColors.gradient_50,
                        )
                        .background(backgroundColor)
                        .padding(horizontal = 18.dp, vertical = generalDimens.space_large),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    endFixedContent()
                }
            }
        }
        Divider(modifier = Modifier.align(Alignment.BottomCenter), isHorizontal = true)
    }
}

private fun LazyListState.getFirstFullyVisibleItemIndex(): Int {
    return if (firstVisibleItemScrollOffset == 0) firstVisibleItemIndex else firstVisibleItemIndex + 1
}

private fun LazyListState.getLastFullyVisibleItemIndex(): Int {
    val visible = layoutInfo.visibleItemsInfo
    if (visible.isEmpty()) return 0

    val viewportEnd = layoutInfo.viewportEndOffset
    return visible.lastOrNull { it.offset + it.size <= viewportEnd }?.index ?: 0
}

@Composable
private fun Navigator(
    index: Int,
    selectedIndex: Int,
    item: NavigatorItem,
    onItemClick: (index: Int, navigatorItem: NavigatorItem) -> Unit,
) {
    if (index == selectedIndex) {
        CustomPrimaryButton(
            modifier = Modifier.height(generalDimens.space_xlarge),
            label = item.title,
            type = PrimaryButton.Type.SMALL,
            textColor = StaticBonvoyColors.base_10,
            backgroundColor = StaticBonvoyColors.base_20,
            contentPadding = PaddingValues(
                start = generalDimens.space_large,
                end = generalDimens.space_large,
                bottom = 2.dp,
            )
        ) {
            onItemClick(index, item)
        }
    } else {
        TextButton(
            label = item.title,
            labelColor = StaticBonvoyColors.base_20,
        ) {
            onItemClick(index, item)
        }
    }
}

@MrtPreview
@Composable
private fun HorizontalNavigatorBarPreview() {
    val navigators = listOf(
        NavigatorItem("Hotel"),
        NavigatorItem("Moments"),
        NavigatorItem("Travel"),
        NavigatorItem("Shopping"),
        NavigatorItem("Shopping2"),
        NavigatorItem("Shopping3"),
        NavigatorItem("Shopping4"),
        NavigatorItem("Shopping5"),
        NavigatorItem("Shopping6"),
        NavigatorItem("Shopping7"),
    )
    BonvoyTheme {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            HorizontalNavigatorBar(
                navigators = navigators,
                levelType = LevelType.BASIC_MGD_MEMBER,
                points = 0,
                initial = 0,
            )
            HorizontalNavigatorBar(
                navigators = navigators,
                levelType = LevelType.SILVER_ACHIEVER_MEMBER,
                points = 190,
                initial = 1,
            )
            HorizontalNavigatorBar(
                navigators = navigators,
                levelType = LevelType.GOLD_ACHIEVER_MEMBER,
                points = 3190,
                initial = 2,
            )
            HorizontalNavigatorBar(
                navigators = navigators,
                levelType = LevelType.PLATINUM_ACHIEVER_MEMBER,
                points = 23190,
                initial = 3,
            )
            HorizontalNavigatorBar(
                navigators = navigators,
                levelType = LevelType.TITANIUM_ACHIEVER_MEMBER,
                points = 923190,
                initial = 4,
            )
            HorizontalNavigatorBar(
                navigators = navigators,
                levelType = LevelType.AMBASSADOR_ACHIEVER_MEMBER,
                points = 8923190,
                initial = 5,
            )
        }
    }
}
