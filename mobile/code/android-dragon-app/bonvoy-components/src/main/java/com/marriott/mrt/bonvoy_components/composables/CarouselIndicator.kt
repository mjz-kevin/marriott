package com.marriott.mrt.bonvoy_components.composables

import android.annotation.SuppressLint
import android.content.res.Configuration
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import kotlin.math.ceil
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Indicator Composable for image carousels. It can be used in combination with:
 * - [Row] / [Column] by passing in [scrollState]. In order for the indicator to work correctly, it is assumed that each element in the row / column has the same size
 * - [LazyRow] / [LazyColumn] by passing in [lazyListState]
 * - [HorizontalPager] / [VerticalPager] by passing in [pagerState]
 *
 * @param itemCount - number of items in the collection
 * @param maximumIndicatorCount - maximum number of indicators. The passed in number is used or [itemCount], whichever is smaller
 * @param modifier - an optional [Modifier]
 * @param startPosition - an optional startPosition. This can be used to control the indicator manually. If startPosition changes, the selected indicator changes
 * @param indicatorIcon - an optional [Composable] that will be used to render the indicator
 * @param onScrollChanged - an optional listener that is triggered whenever the collection that the CarouselIndicator monitors changes it's scroll state. The passed in [scrollState], [lazyListState], or [pagerState] is monitored to trigger the listener
 * @param scrollState - a [ScrollState] of a [Row] / [Column] that will be used to update the indicator state
 * @param lazyListState - a [LazyListState] of a [LazyRow] / [LazyColumn] that will be used to update the indicator state
 * @param pagerState - a [PagerState] of a [HorizontalPager] / [VerticalPager] that will be used to update the indicator state
 */
@SuppressLint("FrequentlyChangedStateReadInComposition")
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CarouselIndicator(
        itemCount: Int,
        maximumIndicatorCount: Int = itemCount,
        modifier: Modifier = Modifier,
        startPosition: Int = 0,
        indicatorIcon: @Composable ((selected: Boolean) -> Unit)? = null,
        onScrollChanged: ((selectedIndicator: Int) -> Unit)? = null,
        scrollState: ScrollState? = null,
        lazyListState: LazyListState? = null,
        pagerState: PagerState? = null
) {
    val indicatorCount = min(maximumIndicatorCount, itemCount)
    var selectedIndex by remember {
        mutableIntStateOf(
                calculateIndicatorPositionForCarousel(startPosition, itemCount, indicatorCount)
        )
    }

    LaunchedEffect(startPosition) {
        selectedIndex =
                calculateIndicatorPositionForCarousel(startPosition, itemCount, indicatorCount)
    }

    LaunchedEffect(pagerState?.currentPage) {
        pagerState?.currentPage?.let {
            selectedIndex = calculateIndicatorPositionForCarousel(it, itemCount, indicatorCount).apply {
                onScrollChanged?.invoke(this)
            }
        }
    }

    LaunchedEffect(lazyListState?.firstVisibleItemIndex) {
        lazyListState?.firstVisibleItemIndex?.let {
            selectedIndex = calculateIndicatorPositionForCarousel(it, itemCount, indicatorCount).apply {
                onScrollChanged?.invoke(this)
            }
        }
    }

    LaunchedEffect(scrollState?.value, scrollState?.maxValue) {
        scrollState?.value?.let {
            val scrollValue = max(it - 1, 0)
            val itemSize = (scrollState.maxValue.toFloat() / itemCount).roundToInt()
            selectedIndex = calculateIndicatorPositionForCarousel(
                    (scrollValue / itemSize), itemCount, indicatorCount
            ).apply {
                onScrollChanged?.invoke(this)
            }
        }
    }

    Row(
            modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_small)
    ) {
        (0 until min(maximumIndicatorCount, itemCount)).forEach {
            indicatorIcon?.invoke(selectedIndex == it) ?: IndicatorIcon(selectedIndex == it)
        }
    }
}

@Composable
fun IndicatorIcon(
    selected: Boolean,
    color: Color = StaticBonvoyColors.base_20
) {
    Box(
        Modifier
            .size(if (selected) 5.dp else 4.dp)
            .applyIf(!selected) {
                graphicsLayer { alpha = 0.7f }
            }
            .background(
                color,
                RoundedCornerShape(50)
            )
    )
}

@Composable
fun InfiniteHorizontalPagerIndicator(
    modifier: Modifier,
    maximumIndicatorCount: Int,
    actualSelectedIndex: Int,
    pageCount: Int
) {
    val indicatorCount = min(maximumIndicatorCount, pageCount)
    val selectedIndex = calculateIndicatorPositionForCarousel(
        selectedIndex = actualSelectedIndex,
        itemCount = pageCount,
        indicatorCount = indicatorCount
    )
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_small)
    ) {
        for (index in 0 until indicatorCount) {
            IndicatorIcon(selectedIndex == index)
        }
    }
}

@Preview
@Composable
private fun CarouselIndicatorPreviewLight() {
    BonvoyTheme {
        Column(
                Modifier
                        .verticalScroll(rememberScrollState())
                        .fillMaxWidth()
                        .background(color = colors.contentBackground),
                horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            CarouselIndicatorPreview()
        }
    }
}

internal fun calculateIndicatorPositionForCarousel(
        selectedIndex: Int,
        itemCount: Int,
        indicatorCount: Int
): Int {
    return if (indicatorCount == itemCount) {
        selectedIndex
    } else {
        val range = ceil(indicatorCount / 2.0).roundToInt() - 1
        if (selectedIndex < range) {
            selectedIndex
        } else if (selectedIndex >= itemCount - range) {
            selectedIndex - (itemCount - indicatorCount)
        } else {
            if (indicatorCount % 2 == 0) {
                if (selectedIndex < (itemCount / 2)) {
                    range
                } else {
                    range + 1
                }
            } else {
                range
            }
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun CarouselIndicatorPreviewDark() {
    CarouselIndicatorPreviewLight()
}

@Composable
internal fun CarouselIndicatorPreview() {
    Column {
        Text("Horizontal Pager", Text.Type.SUB_TITLE, Text.Size.LARGE)
        HorizontalPagerImageCarousel()
        Text("Lazy List State", Text.Type.SUB_TITLE, Text.Size.LARGE)
        LazyRowImageCarousel()
        Text("Scroll State", Text.Type.SUB_TITLE, Text.Size.LARGE)
        RowImageCarousel()
    }

}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HorizontalPagerImageCarousel(
) {
    val pagerState = rememberPagerState { 10 }
    Box(
            Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
    ) {
        HorizontalPager(state = pagerState, Modifier.fillMaxSize()) { page ->
            Item(page.toString())
        }
        CarouselIndicator(
                itemCount = 10,
                maximumIndicatorCount = 5,
                pagerState = pagerState,
                modifier = Modifier
                        .padding(bottom = 20.dp)
                        .align(Alignment.BottomCenter)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun LazyRowImageCarousel() {
    val lazyListState = rememberLazyListState()
    Box(
            Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
    ) {
        LazyRow(
                modifier = Modifier.fillMaxSize(), lazyListState,
                flingBehavior = rememberSnapFlingBehavior(
                        lazyListState = lazyListState
                )
        ) {
            items(10) {
                Item(it.toString(), Modifier.fillParentMaxWidth())
            }

        }
        CarouselIndicator(
                itemCount = 10,
                maximumIndicatorCount = 5,
                lazyListState = lazyListState,
                modifier = Modifier
                        .padding(bottom = 20.dp)
                        .align(Alignment.BottomCenter)
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun RowImageCarousel() {
    val items = 0..9
    val scrollState = rememberScrollState()
    Box(
            Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
    ) {
        Row(
                modifier = Modifier
                        .fillMaxSize()
                        .horizontalScroll(scrollState)
        ) {
            items.forEach {
                Item(
                        it.toString(),
                        Modifier.width(400.dp)
                )
            }

        }
        CarouselIndicator(
                itemCount = items.count(),
                maximumIndicatorCount = 5,
                scrollState = scrollState,
                modifier = Modifier
                        .padding(bottom = 20.dp)
                        .align(Alignment.BottomCenter)
        )
    }
}

@Composable
private fun Item(
        title: String,
        modifier: Modifier = Modifier
) {
    Box(
            modifier
                    .fillMaxSize()
                    .background(BonvoyTheme.colors.messageBackgroundError)
                    .border(1.dp, Color.Blue)
    ) {
        Text(
                title,
                Text.Type.TITLE,
                Text.Size.SMALL,
                modifier = Modifier.align(Alignment.Center)
        )
    }
}