package com.marriott.mrt.v10.features.discovery.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LocalRippleConfiguration
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TabPager(
        modifier: Modifier = Modifier,
        pagerState: PagerState = rememberPagerState(0) { tabPages.size },
        tabPages: List<TabPagerItem>,
        onTabSelected: ((TabPagerItem, Int) -> Unit)? = null
) {
    val coroutineScope = rememberCoroutineScope()
    LaunchedEffect(pagerState.settledPage) {
        onTabSelected?.invoke(tabPages[pagerState.settledPage], pagerState.settledPage)
    }

    LaunchedEffect(Unit) {
        pagerState.scrollToPage(pagerState.currentPage)
    }

    val selectedTabIndex = pagerState.currentPage
    Column(modifier = modifier.fillMaxSize()) {
        ScrollableTabRow(
                selectedTabIndex = selectedTabIndex,
                modifier = Modifier
                        .padding(top = generalDimens.space_large)
                        .padding(horizontal = generalDimens.space_xlarge),
                containerColor = Color.Transparent,
                edgePadding = 0.dp,
                divider = {},
                indicator = { tabPositions ->
                    Box(
                            modifier = Modifier
                                    .tabIndicatorOffset(tabPositions[selectedTabIndex])
                                    .fillMaxWidth()
                                    .height(3.dp)
                                    .padding(end = generalDimens.space_demi_xlarge)
                                    .clip(RoundedCornerShape(topStart = 100.dp, topEnd = 100.dp))
                                    .background(BonvoyTheme.colors.iconDecorative),
                    )
                }
        ) {
            CompositionLocalProvider(LocalRippleConfiguration provides null) {
                tabPages.forEachIndexed { index, tabItem ->
                    val isSelected = selectedTabIndex == index
                    Tab(
                            selected = isSelected,
                            onClick = {
                                coroutineScope.launch {
                                    pagerState.animateScrollToPage(index)
                                }
                            },
                            modifier = Modifier
                                    .wrapContentWidth()
                                    .padding(end = generalDimens.space_demi_xlarge),
                            selectedContentColor = Color.Transparent,
                            content = {
                                Box(
                                        modifier = Modifier.height(35.dp),
                                        contentAlignment = Alignment.TopStart,
                                ) {
                                    Row(
                                            verticalAlignment = Alignment.Bottom
                                    ) {
                                        if (isSelected) {
                                            Image(
                                                    painter = painterResource(tabItem.iconId),
                                                    contentDescription = stringResource(tabItem.titleId),
                                                    modifier = Modifier
                                                            .padding(end = generalDimens.space_small)
                                                            .size(20.dp)
                                            )
                                        }

                                        Text(
                                                text = stringResource(tabItem.titleId),
                                                type = Text.Type.SUB_TITLE,
                                                textSize = Text.Size.MEDIUM,
                                                colorType = if (pagerState.currentPage == index) Text.ColorType.DEFAULT else Text.ColorType.ALTERNATE,
                                        )
                                    }
                                }
                            }
                    )
                }
            }
        }

        HorizontalPager(
            state = pagerState,
            modifier = Modifier.testTag("pagerScroll"),
        ) { page ->
            tabPages[page].content()
        }
    }
}

@Preview
@Composable
fun TabPagerPreview() {
    BonvoyTheme {
        TabPager(
                tabPages = listOf(
                        TabPagerItem(
                                titleId = R.string.DISCOVER_PAGE_TOP_TAB_INSPIRATION,
                                iconId = R.drawable.ic_discover_top_tap_inspiration,
                        ),
                        TabPagerItem(
                                titleId = R.string.DISCOVER_PAGE_TOP_TAB_LOYALTY,
                                iconId = R.drawable.ic_discover_top_tap_loyalty,
                        ),
                        TabPagerItem(
                                titleId = R.string.DISCOVER_PAGE_TOP_TAB_BRANDS,
                                iconId = R.drawable.ic_discover_top_tap_brands,
                        )

                )
        )
    }

}
