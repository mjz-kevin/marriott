package com.marriott.mrt.v10.features.home.view

import android.content.res.Configuration
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.SnapPosition
import androidx.compose.foundation.interaction.DragInteraction
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.PagerScope
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.AutoSizeTextConstraint
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.home.view_model.HomeHookItem
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest

private const val INFINITE_LIST_COUNT = Int.MAX_VALUE

@Composable
fun HomeHookCarouselView(
        hookItems: List<HomeHookItem>,
        onCtaClick: (HomeHookItem) -> Unit,
        modifier: Modifier = Modifier
) {
    val size = hookItems.size
    if (size < 1) return
    Column(
            modifier
                    .fillMaxWidth()
                    .padding(bottom = BonvoyTheme.generalDimens.space_large)
    ) {
        Row(
                Modifier
                        .fillMaxWidth()
                        .align(Alignment.Start)
                        .padding(
                                vertical = BonvoyTheme.generalDimens.space_large,
                                horizontal = BonvoyTheme.generalDimens.space_xlarge
                        ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                    text = stringResource(R.string.HOME_HOOK_SECTION_TITLE),
                    type = Text.Type.OVERLINE,
                    textSize = Text.Size.SMALL,
                    maxLines = 1,
                    autoSizeTextConstraint = AutoSizeTextConstraint.Height(11.sp),
            )
        }
        InfiniteAutoScrollHorizontalPager(
                actualSize = size,
                pageSize = PageSize.Fill,
                pageSpacing = BonvoyTheme.generalDimens.space_large,
                contentPadding = PaddingValues(
                        horizontal = BonvoyTheme.generalDimens.space_xlarge
                ),
                snapPosition = SnapPosition.Start
        ) { index ->
            HomeHookCardView(hookItems[index], onCtaClick)
        }
    }
}

@Composable
private fun InfiniteAutoScrollHorizontalPager(
        modifier: Modifier = Modifier,
        actualSize: Int,
        contentPadding: PaddingValues = PaddingValues(0.dp),
        pageSize: PageSize = PageSize.Fill,
        pageSpacing: Dp = 0.dp,
        snapPosition: SnapPosition = SnapPosition.Start,
        pageContent: @Composable (PagerScope.(index: Int) -> Unit)
) {
    if (actualSize <= 0) return
    var targetIndex by remember {
        mutableIntStateOf(
                INFINITE_LIST_COUNT / 2 - (INFINITE_LIST_COUNT / 2 % actualSize)
        )
    }
    val pagerState = rememberPagerState(targetIndex) {
        INFINITE_LIST_COUNT
    }

    val rotationWaitingDuration = 4000L
    var autoScroll by remember { mutableIntStateOf(0) }
    LaunchedEffect(pagerState.interactionSource) {
        pagerState.interactionSource.interactions.collectLatest {
            if (it is DragInteraction.Stop) {
                autoScroll++
            }
        }
    }
    LaunchedEffect(autoScroll) {
        repeat(Int.MAX_VALUE) {
            delay(rotationWaitingDuration)
            pagerState.animateScrollToPage(pagerState.currentPage + 1)
        }
    }

    HorizontalPager(
            state = pagerState,
            pageSize = pageSize,
            pageSpacing = pageSpacing,
            modifier = modifier,
            contentPadding = contentPadding,
            snapPosition = snapPosition,
    ) { page ->
        pageContent(page % actualSize)
    }
}

@Composable
private fun HomeHookCardView(
        hookInfo: HomeHookItem,
        onCtaClick: (HomeHookItem) -> Unit,
        modifier: Modifier = Modifier
) {
    val headline = stringResource(hookInfo.headlineResId)
    val ctaText = stringResource(hookInfo.ctaTextResId)
    val ctaDestination = hookInfo.ctaDestinationUrl
    Box(
            modifier = modifier
                    .fillMaxWidth()
                    .aspectRatio(311f / 200f)
    ) {
        Card(
                type = Card.Type.TYPE_4,
                modifier = Modifier.fillMaxSize()
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                val painter = painterResource(
                        when (hookInfo) {
                            HomeHookItem.TO_DESTINATION -> R.drawable.home_hook_destination
                            HomeHookItem.TO_POSTER -> R.drawable.home_hook_poster
                            HomeHookItem.TO_BRANDS -> R.drawable.home_hook_brands
                        }
                )
                Image(
                        painter = painter,
                        contentDescription = null,
                        contentScale = ContentScale.FillHeight,
                        modifier = Modifier
                                .fillMaxHeight()
                                .aspectRatio(240f / 200f)
                                .align(alignment = Alignment.BottomEnd)
                )
                Column(
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_demi_xlarge,
                                start = BonvoyTheme.generalDimens.space_demi_xlarge
                        )
                ) {
                    Text(
                            text = headline,
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.LARGE,
                            overflow = TextOverflow.Ellipsis,
                            maxLines = 1,
                            modifier = Modifier.padding(
                                    end = BonvoyTheme.generalDimens.space_medium
                            )
                    )

                    Spacer(Modifier.height(BonvoyTheme.generalDimens.space_large))

                    Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                    .clip(RoundedCornerShape(BonvoyTheme.generalDimens.space_large))
                                    .height(32.dp)
                                    .background(color = BonvoyTheme.colors.actionBackground)
                                    .clickable {
                                        onCtaClick(hookInfo)
                                    }
                    ) {
                        Spacer(Modifier.width(BonvoyTheme.generalDimens.space_demi_large))

                        Text(
                                text = ctaText,
                                type = Text.Type.BUTTON,
                                textSize = Text.Size.SMALL,
                                colorType = Text.ColorType.INVERSE,
                                overflow = TextOverflow.Ellipsis,
                                maxLines = 1
                        )

                        Spacer(Modifier.width(BonvoyTheme.generalDimens.space_small))

                        Icon(
                                painter = painterResource(R.drawable.ic_forward_arrow_10),
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = if (BonvoyTheme.darkTheme) {
                                    StaticBonvoyColors.default_text_light
                                } else {
                                    StaticBonvoyColors.default_text_dark
                                }
                        )

                        Spacer(Modifier.width(BonvoyTheme.generalDimens.space_demi_large))
                    }
                }

            }
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_NO)
@Composable
private fun HomeHookCardViewLightPreview() {
    BonvoyTheme {
        Column {
            HomeHookCardView(HomeHookItem.TO_DESTINATION, {})
            Spacer(Modifier.height(8.dp))
            HomeHookCardView(HomeHookItem.TO_POSTER, {})
            Spacer(Modifier.height(8.dp))
            HomeHookCardView(HomeHookItem.TO_BRANDS, {})

        }

    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeHookCardViewDarkPreview() {
    BonvoyTheme {
        Column {
            HomeHookCardView(HomeHookItem.TO_DESTINATION, {})
            Spacer(Modifier.height(8.dp))
            HomeHookCardView(HomeHookItem.TO_POSTER, {})
            Spacer(Modifier.height(8.dp))
            HomeHookCardView(HomeHookItem.TO_BRANDS, {})
        }
    }
}