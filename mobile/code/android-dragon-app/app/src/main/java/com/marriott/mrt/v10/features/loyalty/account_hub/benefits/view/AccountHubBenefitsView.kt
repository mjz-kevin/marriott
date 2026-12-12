package com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.RawLoyaltyColors
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsCarouselListItem
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view_model.AccountHubBenefitsViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubBenefitsTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItemSkeletonView
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItemView
import kotlinx.coroutines.delay

@Composable
fun AccountHubBenefitsView(
        viewModel: AccountHubBenefitsViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    AccountHubBenefitsContent(
            state.startPos,
            state.headerItems,
            state.benefitsItems,
            state.benefitsMboxItems,
            isUserSignedIn = state.isUserSignedIn,
            onPageSelected = {
                state.headerItems.getOrNull(it)?.let {
                    viewModel.trackBenefitsPageViewed(it)
                }
                viewModel.buildBenefitsForCarouselPosition(it)
            },
            onBenefitSelected = viewModel::onBenefitsCardClicked,
            onCoBrandOfferClicked = viewModel::navigateToCoBrandWeb,
            onBack = viewModel::onBackClicked
    )
}

@SuppressWarnings("LongComposableMethod", "LongParameterList", "CyclomaticComplexMethod")
@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun AccountHubBenefitsContent(
    headerIndex: Int,
    headerItems: List<AccountHubBenefitsCarouselListItem>,
    benefitItems: List<AccountHubBenefitsTileItem>?,
    offerItems: List<CoBrandLoyaltyOfferItem>?,
    isUserSignedIn: Boolean,
    onPageSelected: (Int) -> Unit,
    onBenefitSelected: (AccountHubBenefitsTileItem) -> Unit,
    onCoBrandOfferClicked: (String?) -> Unit,
    onBack: () -> Unit
) {
    val pagerState = rememberPagerState { headerItems.size }
    val pageOffset: Float by remember { derivedStateOf { pagerState.currentPageOffsetFraction } }
    var oldPage: Int? by remember {
        mutableStateOf(
                null
        )
    } // used to track the page that has been displayed before a scroll
    var nextPage: Int by remember {
        mutableIntStateOf(
                0
        )
    } // used to track the page that will be displayed after a scroll
    var lastPage: Int by remember {
        mutableIntStateOf(
                0
        )
    } // used to track the last page the user scrolled to
    var scrolledForward: Boolean by remember { mutableStateOf(true) }
    val backgroundGradients = listOf(
            MemberBackgroundGradient, SilverBackgroundGradient, GoldBackgroundGradient,
            PlatinumBackgroundGradient, TitaniumBackgroundGradient, AmbassadorBackgroundGradient
    )

    // scroll header items to the user's member level
    LaunchedEffect(headerIndex) {
        if (headerIndex >= 0) {
            nextPage = headerIndex
            pagerState.scrollToPage(headerIndex)
        }
    }

    LaunchedEffect(pageOffset) {
        //TODO
        // GTI-1172
        // This is Pager lib issue. The fix requires to update latest compose foundation version
        // https://android-review.googlesource.com/c/platform/frameworks/support/+/3201370/3/compose/foundation/foundation/src/commonMain/kotlin/androidx/compose/foundation/pager/LazyLayoutPager.kt
        // To limit the risk for 1st release. Here is a workaround to fix the issue.
//        if (pageOffset != 0f && oldPage == null) {
        if ((pageOffset < -0.00001f || pageOffset > 0.00001f) && oldPage == null) {
            oldPage = pagerState.currentPage
            nextPage = if (pageOffset > 0f) {
                pagerState.currentPage + 1
            } else {
                pagerState.currentPage - 1
            }
//        } else if (pageOffset == 0f) {
        } else if (pageOffset > -0.00001f || pageOffset < 0.00001f) {
            oldPage = null
        }
    }

    LaunchedEffect(pagerState.settledPage) {
        onPageSelected(pagerState.settledPage)
    }

    LaunchedEffect(nextPage) {
        scrolledForward = lastPage < nextPage
        lastPage = nextPage
    }

    Box {
        // lower background used for crossfading member based background gradient
        Box(
                Modifier
                    .fillMaxSize()
                    .applyIf(
                        headerItems.isEmpty(),
                        elseBlock = {
                            background(
                                backgroundGradients[oldPage ?: pagerState.currentPage]
                            )
                        }
                    ) {
                        background(BonvoyTheme.colors.contentBackground)
                    }

        )
        Box(
                // upper background used for crossfading member based background gradient
                Modifier
                    .fillMaxSize()
                    .graphicsLayer {
                        oldPage?.let { oldPage ->
                            alpha = if (nextPage > oldPage)
                                pagerState.currentPage - oldPage + pageOffset
                            else
                                oldPage - pagerState.currentPage - pageOffset
                        } ?: run {
                            alpha = 0f
                        }
                    }
                    .applyIf(
                        headerItems.isEmpty(),
                        elseBlock = {
                            background(
                                backgroundGradients[nextPage]
                            )
                        }
                    ) {
                        background(BonvoyTheme.colors.contentBackground)
                    }
        )
        Column(
                Modifier
                    .fillMaxSize()
                    .semantics { testTagsAsResourceId = true }
        ) {
            PrimaryButton(
                    type = PrimaryButton.Type.SQUARE,
                    icon = R.drawable.ic_arrow_back,
                    modifier = Modifier
                        .padding(
                            top = BonvoyTheme.generalDimens.space_xxlarge,
                            start = BonvoyTheme.generalDimens.space_xlarge,
                            bottom = BonvoyTheme.generalDimens.space_xlarge
                        )
                        .testTag("backButton")
            ) { onBack() }
            if (headerItems.isNotEmpty()) {
                HorizontalPager(
                        state = pagerState, contentPadding = PaddingValues(horizontal = 24.dp),
                        modifier = Modifier.testTag("headerScroll")
                ) { page ->
                    val item = headerItems[page]
                    HeaderItem(
                            stringResource(item.memberLevelText),
                            item.subTitle,
                            item.memberIcon,
                            item.memberLevelRanking
                    )
                }
                CarouselIndicator(
                        itemCount = headerItems.size, maximumIndicatorCount = 6,
                        pagerState = pagerState, modifier = Modifier
                    .align(
                        Alignment.CenterHorizontally
                    )
                    .padding(top = BonvoyTheme.generalDimens.space_large)
                    .testTag("CarouselIndicator")
                )
            } else {
                SkeletonHeaderItem()
            }

            Column(
                    Modifier
                        .semantics { testTagsAsResourceId = true }
                        .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                        .fillMaxSize()
                        .background(
                            BonvoyTheme.colors.contentBackground, RoundedCornerShape(
                            BonvoyTheme.generalDimens.border_radius_demi_xlarge,
                            BonvoyTheme.generalDimens.border_radius_demi_xlarge,
                            BonvoyTheme.generalDimens.border_radius_none,
                            BonvoyTheme.generalDimens.border_radius_none
                        )
                        )
            ) {
                if (offerItems != null) {
                    LazyRow(Modifier.fillMaxWidth()) {
                        items(offerItems) {
                            CoBrandLoyaltyOfferItemView(
                                it,
                                onCoBrandOfferClicked,
                                Modifier
                                    .fillParentMaxWidth()
                                    .padding(
                                        top = BonvoyTheme.generalDimens.space_large,
                                        bottom = BonvoyTheme.generalDimens.space_none
                                    )
                            )
                        }
                    }
                } else {
                    CoBrandLoyaltyOfferItemSkeletonView()
                }

                LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        modifier = Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .testTag("pageScroll"),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        contentPadding = PaddingValues(
                                bottom = BonvoyTheme.generalDimens.space_xlarge
                        )
                ) {
                    itemsIndexed(
                            benefitItems ?: emptyList(),
                            key = { index, item -> pagerState.settledPage.toString() + item.title }) { index, item ->
                        var hide by remember { mutableStateOf(false) }
                        var forwardAnimationStarted by remember { mutableStateOf(false) }
                        var backwardAnimationStarted by remember { mutableStateOf(false) }
                        val forwardAnimationProgress: Float by animateFloatAsState(
                                if (forwardAnimationStarted) 1f else 0f,
                                label = "enter", animationSpec = tween(
                                300, 0,
                                LinearOutSlowInEasing
                        )
                        )
                        val backwardAnimationProgress: Float by animateFloatAsState(
                                if (backwardAnimationStarted) 1f else 0f,
                                label = "exit", animationSpec = tween(
                                700, 0,
                                LinearOutSlowInEasing
                        )
                        )
                        LaunchedEffect(Unit) {
                            if (scrolledForward) {
                                delay(index * 40L)
                                forwardAnimationStarted = true
                            } else {
                                backwardAnimationStarted = true
                            }
                        }

                        Box(Modifier.graphicsLayer {
                            if (hide && (forwardAnimationStarted || backwardAnimationStarted)) {
                                // hide old items after user has scrolled to next member level but news items haven't loaded yet
                                alpha = 0f
                            } else if (forwardAnimationStarted && forwardAnimationProgress < 1f) {
                                // user scrolled forward
                                alpha = forwardAnimationProgress
                                val scaleProgress = 0.5f + 0.5f * forwardAnimationProgress
                                scaleX = scaleProgress
                                scaleY = scaleProgress
                            } else if (backwardAnimationStarted && backwardAnimationProgress < 1) {
                                // user scrolled backwards
                                alpha = backwardAnimationProgress
                            } else if (!backwardAnimationStarted && !forwardAnimationStarted) {
                                // hide items if animation hasn't started yet
                                alpha = 0f
                            } else {
                                // user in the process of scrolling -> fade items out based on scroll progress
                                oldPage?.let { oldPage ->
                                    alpha = (if (nextPage > oldPage) {
                                        nextPage - pagerState.currentPage - pageOffset
                                    } else {
                                        pagerState.currentPage - nextPage + pageOffset
                                    }).apply {
                                        if (this == 0f) {
                                            hide = true
                                        }
                                    }
                                }
                            }
                        }, contentAlignment = Alignment.Center) {
                            BenefitsItem(
                                item = item,
                                isUserSignedIn = isUserSignedIn,
                                modifier = Modifier
                                    .padding(top = 24.dp)
                                    .padding(horizontal = 12.dp)
                                    .testTag("benefitItem"),
                            ) {
                                onBenefitSelected(it)
                            }
                        }
                    }
                    if (benefitItems == null) {
                        items(15) {
                            SkeletonItem()
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderItem(
        title: String,
        subTitle: String,
        @DrawableRes icon: Int,
        memberLevel: Int
) {
    Row(
            Modifier
                .padding(horizontal = 8.dp)
                .fillMaxWidth()
                .background(
                    when (memberLevel) {
                        AccountHubBenefitsViewModel.SILVER_RANKING -> SilverGradient
                        AccountHubBenefitsViewModel.GOLD_RANKING -> GoldGradient
                        AccountHubBenefitsViewModel.PLATINUM_RANKING -> PlatinumGradient
                        AccountHubBenefitsViewModel.TITANIUM_RANKING -> TitaniumGradient
                        AccountHubBenefitsViewModel.AMBASSADOR_RANKING -> AmbassadorGradient
                        else -> MemberGradient
                    },
                    RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_card_default)
                )
                .padding(horizontal = 24.dp, vertical = 20.dp),
            verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                    title,
                    Text.Type.SUB_TITLE,
                    Text.Size.LARGE,
                    Modifier
                        .padding(bottom = 8.dp)
                        .testTag("statusCardTitle"),
                    colorType = Text.ColorType.CUSTOM(BonvoyTheme.colors.defaultTextInverse),
            )
            Text(
                    subTitle,
                    Text.Type.LABEL,
                    Text.Size.SMALL,
                    Modifier.testTag("statusCardSubTitle"),
                    colorType = Text.ColorType.CUSTOM(BonvoyTheme.colors.defaultTextInverse)
            )
        }
        Icon(
            painterResource(icon),
            contentDescription = null,
            modifier = Modifier
                .size(24.dp)
                .testTag("statusCardIcon"),
            tint = BonvoyTheme.colors.iconDefaultInverse,
        )
    }
}

@Composable
private fun SkeletonHeaderItem() {
    SkeletonLoader(
            Modifier
                .padding(horizontal = 24.dp)
                .fillMaxWidth()
                .height(84.dp)
                .clip(
                    RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_card_default)
                )
    )
}

@Composable
private fun SkeletonItem() {
    Column(
            Modifier
                .padding(horizontal = 12.dp)
                .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SkeletonLoader(
                Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(50))
        )
        SkeletonLoader(
                Modifier
                    .padding(top = BonvoyTheme.generalDimens.space_medium)
                    .size(76.dp, 32.dp)
                    .clip(
                        RoundedCornerShape(
                            BonvoyTheme.generalDimens.border_radius_card_default
                        )
                    )
        )
    }
}


private val MemberGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.member_dark,
                RawLoyaltyColors.member_middle,
                RawLoyaltyColors.member_light
        )
)

private val SilverGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.silver_dark,
                RawLoyaltyColors.silver_middle,
                RawLoyaltyColors.silver_light
        )
)

private val GoldGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.gold_dark,
                RawLoyaltyColors.gold_middle,
                RawLoyaltyColors.gold_light
        )
)

private val PlatinumGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.platinum_dark,
                RawLoyaltyColors.platinum_middle,
                RawLoyaltyColors.platinum_light
        )
)

private val TitaniumGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.titanium_dark,
                RawLoyaltyColors.titanium_middle,
                RawLoyaltyColors.titanium_light
        )
)

private val AmbassadorGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.ambassador_dark,
                RawLoyaltyColors.ambassador_middle,
                RawLoyaltyColors.ambassador_light
        )
)

private val MemberBackgroundGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.member_light,
                RawLoyaltyColors.member_dark
        )
)

private val SilverBackgroundGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.silver_light,
                RawLoyaltyColors.silver_dark
        )
)

private val GoldBackgroundGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.gold_light,
                RawLoyaltyColors.gold_dark
        )
)

private val PlatinumBackgroundGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.platinum_light,
                RawLoyaltyColors.platinum_dark
        )
)

private val TitaniumBackgroundGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.titanium_light,
                RawLoyaltyColors.titanium_dark
        )
)

private val AmbassadorBackgroundGradient = Brush.horizontalGradient(
        listOf(
                RawLoyaltyColors.ambassador_light,
                RawLoyaltyColors.ambassador_dark
        )
)

@Preview
@Composable
internal fun AccountHubBenefitsViewPreview() {
    BonvoyTheme {
        var selectedIndex by remember { mutableIntStateOf(0) }
        AccountHubBenefitsContent(
            headerIndex = 0,
            headerItems = listOf(
                AccountHubBenefitsCarouselListItem(
                    memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_MEMBER_TITLE_MI,
                    subTitle = stringResource(
                        R.string.BENEFITS_MEMBER_DATE_JOINED,
                        "January 2024"
                    ),
                    memberIcon = R.drawable.ic_ico_elitestatus_10,
                    memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_member_10,
                    memberLevelRanking = AccountHubBenefitsViewModel.MEMBER_RANKING
                ),
                AccountHubBenefitsCarouselListItem(
                    memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_SILVER_ELITE_MEMBER_TITLE_MI,
                    subTitle = stringResource(
                        R.string.BENEFITS_NEXT_TIER_UNLOCK,
                        RewardLevelTypes.getMaximumLNights(
                            RewardLevelTypes.LevelType.BASIC_MRD_MEMBER
                        )
                    ),
                    memberIcon = R.drawable.ic_ico_elitestatus_10,
                    memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_silver_10,
                    memberLevelRanking = AccountHubBenefitsViewModel.SILVER_RANKING
                ),
                AccountHubBenefitsCarouselListItem(
                    memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_GOLD_ELITE_MEMBER_TITLE_MI,
                    subTitle = stringResource(R.string.BENEFITS_ACHIEVED_THIS_YEAR),
                    memberIcon = R.drawable.ic_ico_elitestatus_10,
                    memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_gold_10,
                    memberLevelRanking = AccountHubBenefitsViewModel.GOLD_RANKING
                ),
                AccountHubBenefitsCarouselListItem(
                    memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_ELITE_MEMBER_TITLE_MI,
                    subTitle = stringResource(R.string.BENEFITS_ACHIEVED_THIS_YEAR),
                    memberIcon = R.drawable.ic_ico_elitestatus_10,
                    memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_platinum_10,
                    memberLevelRanking = AccountHubBenefitsViewModel.PLATINUM_RANKING
                ),
                AccountHubBenefitsCarouselListItem(
                    memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_MEMBER_TITLE_MI,
                    subTitle = stringResource(R.string.BENEFITS_ACHIEVED_THIS_YEAR),
                    memberIcon = R.drawable.ic_ico_elitestatus_10,
                    memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_titanium_10,
                    memberLevelRanking = AccountHubBenefitsViewModel.TITANIUM_RANKING
                ),
                AccountHubBenefitsCarouselListItem(
                    memberLevelText = R.string.ABOUT_REWARDS_BENEFITS_REWARDS_PLATINUM_PREMIER_ELITE_AMBASSADOR_MEMBER_TITLE_MI,
                    subTitle = stringResource(R.string.BENEFITS_ACHIEVED_THIS_YEAR),
                    memberIcon = R.drawable.ic_ico_elitestatus_10,
                    memberGradientBackground = R.drawable.bg_account_tab_redesign_gradient_ambassador_10,
                    memberLevelRanking = AccountHubBenefitsViewModel.AMBASSADOR_RANKING
                )
            ),
            benefitItems = List(selectedIndex + 1, init = {
                AccountHubBenefitsTileItem(
                    R.drawable.ic_alert,
                    "$selectedIndex Welcome Gift $it",
                    null,
                    "Receive a special gift upon arrival at participating hotels.",
                    null,
                    null,
                    "",
                    true,
                    "Silver",
                    emptyList()
                )
            }),
            offerItems = emptyList(),
            isUserSignedIn = true,
            onPageSelected = { selectedIndex = it },
            onBenefitSelected = {},
            onCoBrandOfferClicked = {},
            onBack = {},
        )
    }
}

@Preview
@Composable
internal fun AccountHubBenefitsViewSkeletonPreview() {
    BonvoyTheme {
        AccountHubBenefitsContent(
            headerIndex = 0,
            headerItems = emptyList(),
            benefitItems = emptyList(),
            offerItems = emptyList(),
            isUserSignedIn = true,
            onPageSelected = {},
            onBenefitSelected = {},
            onCoBrandOfferClicked = {},
            onBack = {},
        )
    }
}