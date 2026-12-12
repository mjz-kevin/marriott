package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerDefaults
import androidx.compose.foundation.pager.PagerScope
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private const val INFINITE_LIST_COUNT = Int.MAX_VALUE
private const val CAROUSEL_INTERVAL = 4000L
private const val MAXIMUM_INDICATOR_COUNT = 5

/**
 * A simple wrap method for HorizontalPager to implement the infinite mode.
 * Just set actualSize, the index value in pageContent always between 0 ~ ${actualSize - 1}
 */
@Composable
fun InfiniteHorizontalPager(
    modifier: Modifier = Modifier,
    actualSize: Int,
    enableInfinite: Boolean = true,
    enableAutoCarousel: Boolean = false,
    carouselInterval: Long = CAROUSEL_INTERVAL, // millisecond
    contentPadding: PaddingValues = PaddingValues(0.dp),
    pageSize: PageSize = PageSize.Fill,
    pageSpacing: Dp = 0.dp,
    snapPosition: SnapPosition = SnapPosition.Start,
    beyondViewportPageCount: Int = PagerDefaults.BeyondViewportPageCount,
    onPagerChanged: (page: Int) -> Unit = {},
    indicatorContent: @Composable (BoxScope.(actualSelectedIndex: Int) -> Unit)? = null,
    pageContent: @Composable (PagerScope.(index: Int) -> Unit)
) {
    if (actualSize <= 0) return

    val calculationSize by remember(enableInfinite, actualSize) {
        mutableIntStateOf(if (enableInfinite) INFINITE_LIST_COUNT else actualSize)
    }
    val targetIndex by remember(calculationSize, actualSize) {
        mutableIntStateOf(calculationSize / 2 - (calculationSize / 2 % actualSize))
    }
    val pagerState = rememberPagerState(targetIndex) {
        calculationSize
    }

    val actualSelectedIndex by remember {
        derivedStateOf {
            pagerState.currentPage % actualSize
        }
    }

    LaunchedEffect(pagerState.currentPage) {
        onPagerChanged(actualSelectedIndex)
    }

    if (enableAutoCarousel) {
        var interactionFlag by remember { mutableIntStateOf(0) }
        LaunchedEffect(pagerState.interactionSource) {
            pagerState.interactionSource.interactions.collectLatest {
                if (it is DragInteraction.Stop) interactionFlag++
            }
        }
        LaunchedEffect(interactionFlag) {
            while (pagerState.currentPage < calculationSize - 1) {
                delay(carouselInterval)
                pagerState.animateScrollToPage(pagerState.currentPage + 1)
            }
        }
    }

    Box {
        HorizontalPager(
            state = pagerState,
            pageSize = pageSize,
            pageSpacing = pageSpacing,
            modifier = modifier,
            contentPadding = contentPadding,
            snapPosition = snapPosition,
            beyondViewportPageCount = beyondViewportPageCount,
        ) { page ->
            pageContent(page % actualSize)
        }
        indicatorContent?.invoke(this, actualSelectedIndex)
    }

}

@Composable
fun IndicatedInfiniteHorizontalPager(
    modifier: Modifier = Modifier,
    actualSize: Int,
    enableInfinite: Boolean = true,
    enableAutoCarousel: Boolean = false,
    carouselInterval: Long = CAROUSEL_INTERVAL,
    contentPadding: PaddingValues = PaddingValues(0.dp),
    pageSize: PageSize = PageSize.Fill,
    pageSpacing: Dp = 0.dp,
    snapPosition: SnapPosition = SnapPosition.Start,
    beyondViewportPageCount: Int = PagerDefaults.BeyondViewportPageCount,
    indicatorPadding: PaddingValues = PaddingValues(bottom = generalDimens.space_xlarge),
    onPagerChanged: (page: Int) -> Unit = {},
    pageContent: @Composable (PagerScope.(index: Int) -> Unit)
) {
    InfiniteHorizontalPager(
        modifier = modifier,
        actualSize = actualSize,
        enableInfinite = enableInfinite,
        enableAutoCarousel = enableAutoCarousel,
        carouselInterval = carouselInterval,
        contentPadding = contentPadding,
        pageSize = pageSize,
        pageSpacing = pageSpacing,
        snapPosition = snapPosition,
        beyondViewportPageCount = beyondViewportPageCount,
        onPagerChanged = onPagerChanged,
        indicatorContent = { actualSelectedIndex ->
            if (actualSize > 1) {
                InfiniteHorizontalPagerIndicator(
                    modifier = Modifier
                        .padding(indicatorPadding)
                        .align(Alignment.BottomCenter),
                    maximumIndicatorCount = MAXIMUM_INDICATOR_COUNT,
                    actualSelectedIndex = actualSelectedIndex,
                    pageCount = actualSize
                )
            }
        },
        pageContent = pageContent
    )
}
