package com.marriott.mrt.v10.features.discovery.inspiration

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.requiredWidth
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.lazy.staggeredgrid.itemsIndexed
import androidx.compose.foundation.lazy.staggeredgrid.rememberLazyStaggeredGridState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.drawer.POSTER_DRAWER_DRAWABLE_HEIGHT
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.drawer.POSTER_DRAWER_TRIGGER_THRESHOLD
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.drawer.PosterDrawerUnresizable
import com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.page.PosterUiState
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.DestinationCardState
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.DestinationCardType
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.DestinationCardView
import com.marriott.mrt.v10.features.discovery.inspiration.destination_cards.DestinationCellState
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingCardState
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingCardType
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingLayeredCardView
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingNavigationCardView
import com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards.MerchandisingVerticalCardView
import com.marriott.mrt.v10.features.discovery.inspiration.view_model.InspirationEvent
import com.marriott.mrt.v10.features.discovery.inspiration.view_model.InspirationViewModel
import com.marriott.mrt.v10.features.discovery.utils.DiscoverConstants
import com.marriott.mrt.v10.features.discovery.utils.ScrollStateObserver
import com.marriott.mrt.v10.features.discovery.view_model.SectionState
import com.marriott.mrt.v10.features.discovery.view_model.rememberSectionState
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun InspirationPage(
        modifier: Modifier = Modifier,
        onDiscoverInspirationEvent: (InspirationEvent) -> Unit,
        sectionState: SectionState = rememberSectionState(),
) {
    val viewModel: InspirationViewModel = viewModel()
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        viewModel.observeEvents(scope) {
            onDiscoverInspirationEvent(it)
        }
    }

    val state by viewModel.inspirationState.collectAsState()
    when (state) {
        InspirationUiState.Loading -> {
            InspirationSkeletonContent()
        }

        is InspirationUiState.Success -> {
            DisposableEffect(Unit) {
                viewModel.inspirationPageOnEnter()
                onDispose {
                    viewModel.inspirationPageOnLeave()
                }
            }

            val successState = state as InspirationUiState.Success
            InspirationPage(
                    merchandisingItemStates = successState.merchandisingStateList,
                    onMerchandisingCardClick = viewModel::onMerchandisingCardClick,
                    onMerchandisingCardImpression = viewModel::onMerchandisingCardImpression,
                    destinationItems = successState.destinationCardStateList,
                    onDestinationCellClick = viewModel::onDestinationCellClick,
                    onDestinationCellImpression = viewModel::onDestinationCellImpression,
                    onDestinationTagClick = viewModel::onDestinationTagClick,
                    onDestinationImpression = viewModel::onDestinationImpression,
                    posterDrawerImageUrl = successState.posterStateToday.posterImageUrl,
                    posterChecked = successState.posterTodayChecked,
                    onTriggerPoster = viewModel::onTriggerPoster,
                    sectionState = sectionState,
                    modifier = modifier,
                    onScrollMoved = viewModel::onScrollMoved,
            )
        }
    }
}

@Suppress("LongParameterList", "LongComposableMethod")
@Composable
fun InspirationPage(
        modifier: Modifier = Modifier,
        merchandisingItemStates: List<MerchandisingCardState>,
        onMerchandisingCardClick: (Int, MerchandisingCardState) -> Unit,
        onMerchandisingCardImpression: (Int, MerchandisingCardState) -> Unit,
        destinationItems: List<DestinationCardState>,
        onDestinationCellClick: (Int, DestinationCellState) -> Unit,
        onDestinationCellImpression: (Int, DestinationCellState) -> Unit,
        onDestinationTagClick: (data: DestinationCardState) -> Unit,
        onDestinationImpression: (data: DestinationCardState) -> Unit,
        posterDrawerImageUrl: String,
        posterChecked: Boolean,
        onTriggerPoster: () -> Unit,
        sectionState: SectionState = rememberSectionState(),
        onScrollMoved: (scrollMoved: Boolean) -> Unit,
) {
    val density = LocalDensity.current
    val screenWidth = with(density) { LocalWindowInfo.current.containerSize.width.toDp() }
    // merchandising items count will always be more than 4
    val topItemCount = 4
    if(merchandisingItemStates.size < topItemCount) return
    val topFourMerchandisingStates = remember(merchandisingItemStates) { merchandisingItemStates.take(topItemCount) }
    val remainingMerchandisingStates =
            remember(merchandisingItemStates) {
                merchandisingItemStates.takeLast(
                        merchandisingItemStates.size - topItemCount
                )
            }

    val itemCountPerRow = 2
    val staggeredGridState = rememberLazyStaggeredGridState()
    val inspirationPageAnchorOffsetY = with(LocalDensity.current) { (POSTER_DRAWER_DRAWABLE_HEIGHT.dp).toPx() }

    if (sectionState.section.isNotEmpty()) {
        LaunchedEffect(sectionState.section) {
            when (sectionState.section) {
                DiscoverConstants.SECTION_TOP -> staggeredGridState.scrollToItem(
                        0, inspirationPageAnchorOffsetY.roundToInt()
                )

                DiscoverConstants.SECTION_DESTINATION -> staggeredGridState.scrollToItem(topItemCount + 1)
            }
            sectionState.updateSection()
        }
    }

    // setup for poster drawer
    val anchorOffsetY = with(density) { (POSTER_DRAWER_DRAWABLE_HEIGHT.dp).toPx() }
    val triggeringMaxOffsetY = with(density) {
        ((POSTER_DRAWER_DRAWABLE_HEIGHT - POSTER_DRAWER_TRIGGER_THRESHOLD).dp).toPx()
    }

    ScrollStateObserver(staggeredGridState, inspirationPageAnchorOffsetY.roundToInt()) { scrollMoved ->
        onScrollMoved(scrollMoved)
    }

    LaunchedEffect(staggeredGridState.isScrollInProgress) {
        if (!staggeredGridState.isScrollInProgress &&
            staggeredGridState.firstVisibleItemIndex == 0 &&
            staggeredGridState.firstVisibleItemScrollOffset < anchorOffsetY.roundToInt()
        ) {
            staggeredGridState.animateScrollToItem(0, anchorOffsetY.roundToInt())
        }
    }

    // For composition, no animation.
    LaunchedEffect(Unit) {
        if (staggeredGridState.firstVisibleItemIndex == 0 &&
            staggeredGridState.firstVisibleItemScrollOffset < anchorOffsetY.roundToInt()
        ) {
            staggeredGridState.scrollToItem(0, anchorOffsetY.roundToInt())
        }
    }

    val connection = remember {
        object : NestedScrollConnection {
            override suspend fun onPreFling(available: Velocity): Velocity {
                if (staggeredGridState.firstVisibleItemIndex == 0 &&
                    staggeredGridState.firstVisibleItemScrollOffset <= triggeringMaxOffsetY.roundToInt()
                ) {
                    onTriggerPoster()
                }
                return super.onPreFling(available)
            }
        }
    }
    Box(
            modifier = modifier
                .fillMaxSize()
                .background(colors.baseBackground)
                .nestedScroll(connection)
                .testTag("pageScroll")
    ) {
        LazyVerticalStaggeredGrid(
                columns = StaggeredGridCells.Fixed(itemCountPerRow),
                state = staggeredGridState,
                contentPadding = PaddingValues(
                        start = BonvoyTheme.generalDimens.space_large,
                        end = BonvoyTheme.generalDimens.space_large,
                        bottom = BonvoyTheme.generalDimens.space_large
                ),
                verticalItemSpacing = BonvoyTheme.generalDimens.space_large,
                horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large),
                modifier = Modifier.fillMaxSize()
        ) {
            item(span = StaggeredGridItemSpan.FullLine) {
                PosterDrawerUnresizable(
                        posterDrawerImageUrl, posterChecked, onTriggerPoster,
                        Modifier.fillMaxWidth()
                )
            }

            itemsIndexed(topFourMerchandisingStates) { index, merchandisingItem ->
                MerchandisingCardView(
                        merchandisingState = merchandisingItem,
                        onMerchandisingCardClick = {
                            onMerchandisingCardClick(index, merchandisingItem)
                        },
                        onMerchandisingCardImpression = {
                            onMerchandisingCardImpression(index, merchandisingItem)
                        }
                )
            }

            item(span = StaggeredGridItemSpan.FullLine) {
                Box(modifier = Modifier.requiredWidth(screenWidth)) {
                    DestinationCardView(
                            destinationItems,
                            onDestinationCellClick,
                            onDestinationCellImpression,
                            onDestinationTagClick,
                            onDestinationImpression
                    )
                }
            }

            itemsIndexed(remainingMerchandisingStates) { index, merchandisingItem ->
                MerchandisingCardView(
                        merchandisingState = merchandisingItem,
                        onMerchandisingCardClick = {
                            onMerchandisingCardClick(index + topItemCount, merchandisingItem)
                        },
                        onMerchandisingCardImpression = {
                            onMerchandisingCardImpression(index + topItemCount, merchandisingItem)
                        }
                )
            }
        }
    }
}

@Composable
private fun MerchandisingCardView(
        merchandisingState: MerchandisingCardState,
        onMerchandisingCardClick: (MerchandisingCardState) -> Unit,
        onMerchandisingCardImpression: (MerchandisingCardState) -> Unit,
        modifier: Modifier = Modifier
) {
    if (merchandisingState.layoutHint == null) return

    LaunchedEffect(Unit) {
        onMerchandisingCardImpression(merchandisingState)
    }
    Box(modifier = modifier.fillMaxSize()) {
        when (merchandisingState.layoutHint) {
            MerchandisingCardType.VERTICAL -> MerchandisingVerticalCardView(
                    merchandisingState, onMerchandisingCardClick
            )

            MerchandisingCardType.LAYERED -> MerchandisingLayeredCardView(
                    merchandisingState, onMerchandisingCardClick
            )

            MerchandisingCardType.NAVIGATION -> MerchandisingNavigationCardView(
                    merchandisingState, onMerchandisingCardClick
            )
        }
    }
}

@Preview(heightDp = 1500)
@Composable
private fun InspirationPagePreview() {
    val item1 = DestinationCardState(
            layoutHint = DestinationCardType.GRID_FOUR,
            title = "值得探索 Go 值得探索 Go 值得探索 Go 值得探索 Go 值得探索 Go 值得探索 Go",
            backgroundImage = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
            label = "广州探索",
            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            tracking = TargetTracking(null, null, null),
            cells = listOf<DestinationCellState>(
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = "现在就出发吧",
                            image = "https://cache.marriott.com/marriottassets/Mobile/Native_Apps/BookingOffers/Q3POIN_iOS_Hero.JPG",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "喜来登酒店",
                            subTitle = "去哪儿",
                            image = "https://cache.marriott.com/is/image/marriotts7prod/pdt-Beyonce-1x1-674237159602877:Square",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = "九寨沟吧",
                            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "喜来登酒店",
                            subTitle = "屋里呆",
                            image = "https://cache.marriott.com/content/dam/marriott-digital/rz/global-brand-exclusive/en_us/photo/other/unlimited/assets/resort_overview_rcgndca_00290.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    )
            )
    )

    val item2 = DestinationCardState(
            layoutHint = DestinationCardType.TOP_WIDE,
            title = null,
            backgroundImage = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
            label = "广州探索",
            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            tracking = TargetTracking(null, null, null),
            cells = listOf<DestinationCellState>(
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "喜来登酒店",
                            subTitle = "现在就出发吧",
                            image = "https://cache.marriott.com/marriottassets/Mobile/Native_Apps/BookingOffers/Q3POIN_iOS_Hero.JPG",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = "去哪儿",
                            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = "sub title",
                            image = "https://cache.marriott.com/content/dam/marriott-digital/rz/global-brand-exclusive/en_us/photo/other/unlimited/assets/resort_overview_rcgndca_00290.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    )
            )
    )

    val item3 = DestinationCardState(
            layoutHint = DestinationCardType.RIGHT_STACK,
            title = "值得探索 Go",
            backgroundImage = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
            label = "广州探索",
            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            tracking = TargetTracking(null, null, null),
            cells = listOf<DestinationCellState>(
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = null,
                            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = null,
                            image = "https://cache.marriott.com/content/dam/marriott-digital/rz/global-brand-exclusive/en_us/photo/other/unlimited/assets/resort_overview_rcgndca_00290.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    )
            )
    )

    val item4 = DestinationCardState(
            layoutHint = DestinationCardType.RIGHT_STACK,
            title = null,
            backgroundImage = "https://cache.marriott.com/content/dam/marriott-digital/rz/global-brand-exclusive/en_us/photo/other/unlimited/assets/resort_overview_rcgndca_00290.jpg",
            label = "广州探索",
            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            tracking = TargetTracking(null, null, null),
            cells = listOf<DestinationCellState>(
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = null,
                            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    ),
                    DestinationCellState(
                            tracking = TargetTracking(null, null, null),
                            title = "万豪酒店",
                            subTitle = null,
                            image = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
                            destination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi"
                    )
            )
    )
    val destinationItemList = mutableListOf<DestinationCardState>(item1, item2, item3, item4)

    val sampleItem1 = MerchandisingCardState(
            tracking = TargetTracking(null, null, null),
            layoutHint = MerchandisingCardType.VERTICAL,
            tag = "限时",
            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
            title = "我是title, 我是 测试中 测试中 测试中 测试中 测试中 测试中 测试中 测试中",
            subTitle = "我是subtitle",
            destination = "/products/headphones",
            viewedCount = "12,000+",
            isNew = true
    )

    val sampleItem2 = MerchandisingCardState(
            tracking = TargetTracking(null, null, null),
            layoutHint = MerchandisingCardType.LAYERED,
            tag = "限时",
            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
            title = "我是title, 我是 测试中 测试中 测试中 测试中 测试中 测试中",
            subTitle = "我是subtitle",
            destination = "/products/headphones",
            viewedCount = "12,000+",
            isNew = true
    )

    val sampleItem3 = MerchandisingCardState(
            tracking = TargetTracking(null, null, null),
            layoutHint = MerchandisingCardType.NAVIGATION,
            tag = "限时",
            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
            title = "我是title, 我是 测试中 测试中 测试",
            subTitle = "我是subtitle",
            destination = "/products/headphones",
            viewedCount = "12,000+",
            isNew = true
    )

    val fixedList = listOf(sampleItem1, sampleItem2, sampleItem3)
    val merchandisingList = mutableListOf<MerchandisingCardState>()
    merchandisingList.add(sampleItem1)
    merchandisingList.add(
            sampleItem1.copy(
                    image = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg"
            )
    )
    merchandisingList.add(
            sampleItem1.copy(
                    image = "https://cache.marriott.com/content/dam/marriott-digital/rz/global-brand-exclusive/en_us/photo/other/unlimited/assets/resort_overview_rcgndca_00290.jpg"
            )
    )
    merchandisingList.add(sampleItem1)

    repeat(20) {
        val index = abs(Random.nextInt()) % 3
        merchandisingList.add(fixedList[index].copy())
    }

    val posterState = PosterUiState.Success(
            dateText = "2025.1.1",
            description = "在日赛谷的云雾与山影间，遇见一段静谧而奢雅的时光。",
            posterImageUrl = "",
            logoRes = R.drawable.ic_brand_ritz_10,
            hotelName = "上海静安瑞吉酒店",
            ctaText = "查看酒店",
            ctaDestination = "https://www.marriott.com/en-us/offers/packages/marriott-bonvoy-cowboy-carter-tour.mi",
            isFavorite = false,
    )
    BonvoyTheme {
        InspirationPage(
                modifier = Modifier.fillMaxSize(),
                merchandisingItemStates = merchandisingList,
                onMerchandisingCardClick = { _, _ -> },
                onMerchandisingCardImpression = { _, _ -> },
                destinationItems = destinationItemList,
                onDestinationCellClick = { _, _ -> },
                onDestinationCellImpression = { _, _ -> },
                onDestinationTagClick = { },
                onDestinationImpression = {},
                posterDrawerImageUrl = posterState.posterImageUrl,
                posterChecked = false,
                onTriggerPoster = {},
                sectionState = rememberSectionState(),
                onScrollMoved = {},
        )
    }
}