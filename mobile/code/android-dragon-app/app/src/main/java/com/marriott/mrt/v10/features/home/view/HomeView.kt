package com.marriott.mrt.v10.features.home.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeView
import com.marriott.mrt.v10.features.home.view.searchhub.HomeSearchHubView
import com.marriott.mrt.v10.features.home.view_model.HomeHookItem
import com.marriott.mrt.v10.features.home.view_model.HomeUISection
import com.marriott.mrt.v10.features.home.view_model.HomeUIState
import com.marriott.mrt.v10.features.home.view_model.HomeViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model.TileCarouselView
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun HomeView(viewModel: HomeViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    // to display: not persisted, not displayed. Value will be changed when navigating back from other page
    var isDisplaySearchHubCoachTooltip by remember { mutableStateOf(!viewModel.searchHubCoachPersisted) }

    HomeViewContent(
        state,
        onHeaderLoyaltyClick = remember { viewModel::onHeaderLoyaltyClick },
        onStayActionButtonClick = remember { viewModel::onStayActionButtonClick },
        onDebugGesture = remember { viewModel::onDebugGesture },
        onLocationClick = remember { viewModel::onLocationClick },
        onNearbyClick = remember { viewModel::onNearbyClick },
        onDateSelectClick = remember { viewModel::onDateSelectClick },
        onGuestInfoClick = remember { viewModel::onGuestInfoClick },
        onSpecialRateClick = remember { viewModel::onSpecialRateClick },
        onPointsSelectionClick = remember { viewModel::onPointsSelectionClick },
        onSearchHotelClick = remember { viewModel::onSearchHotelClick },
        onSearchHubExpandOrCollapse = remember { viewModel::onSearchHubExpandOrCollapse },
        onPromotionDetailsButtonClick = remember { viewModel::onPromotionDetailsButtonClick },
        onPromotionRegisterButtonClick = remember { viewModel::onRegisterButtonClick },
        navigateToHeroDestination = remember { viewModel::navigateToHeroDestination },
        navigateToHeroCategorySearchChip = remember { viewModel::onCategorySearchItemClick },
        onDisplaySearchHubCoachTooltip = remember { viewModel::persistSearchHubCoach },
        onSearchHubCoachTooltipDisplayDone = remember { { isDisplaySearchHubCoachTooltip = false } },
        onHookCardClick = remember { viewModel::onHomeHookCardClick },
        isDisplaySearchHubCoachTooltip = isDisplaySearchHubCoachTooltip,
        onNoticeHyperLickClick = remember { viewModel::onNoticeHyperlinkClick },
        onNoticerCtaClick = remember { viewModel::onNoticeCtaClick },
        onNoticeClose = remember { viewModel::onNoticeClose },
    )
}

@SuppressWarnings("LongParameterList")
@Composable
private fun HomeViewContent(
        state: HomeUIState,
        onHeaderLoyaltyClick: () -> Unit,
        onStayActionButtonClick: () -> Unit,
        onDebugGesture: () -> Unit,
        onLocationClick: () -> Unit,
        onNearbyClick: () -> Unit,
        onDateSelectClick: () -> Unit,
        onGuestInfoClick: () -> Unit,
        onSpecialRateClick: () -> Unit,
        onPointsSelectionClick: () -> Unit,
        onSearchHotelClick: () -> Unit,
        onSearchHubExpandOrCollapse: (Boolean) -> Unit,
        onPromotionDetailsButtonClick: (promotionId: String) -> Unit,
        onPromotionRegisterButtonClick: (promotionId: String, promotionTitle: String) -> Unit,
        navigateToHeroDestination: (destinationUrl: String, ctaText: String?) -> Unit,
        navigateToHeroCategorySearchChip: (ctaText: String, destinationUrl: String, analyticsLocation: String) -> Unit,
        onDisplaySearchHubCoachTooltip: () -> Unit,
        onSearchHubCoachTooltipDisplayDone: () -> Unit,
        onHookCardClick: (HomeHookItem) -> Unit,
        isDisplaySearchHubCoachTooltip: Boolean,
        onNoticeHyperLickClick: (String) -> Unit,
        onNoticerCtaClick: (String) -> Unit,
        onNoticeClose: () -> Unit
) {
    Box(
        Modifier
            .fillMaxSize()
            .background(BonvoyTheme.colors.baseBackground)
    ) {
        Column(
                Modifier
                    .verticalScroll(rememberScrollState())
                    .multiFingerTrigger(rememberCoroutineScope()) {
                        onDebugGesture()
                    }
                    .semantics { testTagsAsResourceId = true }
                    .testTag("homePageScroll")
        ) {
            if (state.loading) {
                HomeSkeletonLoaderView()
            } else {
                val homeSearchHubOffset = BonvoyTheme.generalDimens.space_xlarge
                state.sections.entries.forEach { entry ->
                    key(entry.key) {
                        when (val section = entry.value) {
                            is HomeUISection.Carousel -> TileCarouselView(
                                    section.item, onPromotionDetailsButtonClick,
                                    onPromotionRegisterButtonClick, Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_medium,
                                    bottom = BonvoyTheme.generalDimens.space_large
                            )
                            )

                            is HomeUISection.SearchHub -> HomeSearchHubView(
                                modifier = Modifier.layout { measure, constraint ->
                                    val placeable = measure.measure(constraint)
                                    layout(
                                        placeable.width,
                                        placeable.height - homeSearchHubOffset.roundToPx()
                                    ) {
                                        placeable.place(0, -homeSearchHubOffset.roundToPx())
                                    }
                                },
                                searchHubInfo = section,
                                onLoyaltyHeaderClick = onHeaderLoyaltyClick,
                                onLocationClick = onLocationClick,
                                onNearbyClick = onNearbyClick,
                                onDateSelectClick = onDateSelectClick,
                                onGuestInfoClick = onGuestInfoClick,
                                onSpecialRateClick = onSpecialRateClick,
                                onPointsSelectionClick = onPointsSelectionClick,
                                onSearchHotelClick = onSearchHotelClick,
                                onSearchHubExpandOrCollapse = onSearchHubExpandOrCollapse,
                                onDisplaySearchHubCoachTooltip = onDisplaySearchHubCoachTooltip,
                                onSearchHubCoachTooltipDisplayDone = onSearchHubCoachTooltipDisplayDone,
                                onJoinOrLoginClick = { },
                                isDisplaySearchHubCoachTooltip = isDisplaySearchHubCoachTooltip,
                                isGuest = false,
                            )

                            is HomeUISection.HomeHeroWrapper -> HomeHeroView(
                                    section.item, navigateToHeroDestination,
                                    navigateToHeroCategorySearchChip
                            )

                            is HomeUISection.Trip -> HomeTripView(section, onStayActionButtonClick)
                            is HomeUISection.Legacy -> HomeLegacyGenericItemView(section.item)

                            is HomeUISection.PrimaryOffersCarousel -> PrimaryOffersSectionView(section.item)

                            is HomeUISection.Hook -> HomeHookCarouselView(section.hookItems, onHookCardClick)

                            is HomeUISection.NoticeBanner -> HomeNoticeView(
                                noticeUIState = section.noticeState,
                                onHyperLickClick = onNoticeHyperLickClick,
                                onCtaClick = onNoticerCtaClick,
                                onClose = onNoticeClose
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun Modifier.multiFingerTrigger(
        scope: CoroutineScope,
        minPointers: Int = 4,
        minDuration: Long = 5000,
        action: () -> Unit
): Modifier = this.pointerInput(Unit) {
    var activePointers = 0
    var isDown = false

    awaitPointerEventScope {
        while (true) {
            val event = awaitPointerEvent()

            when (event.type) {
                PointerEventType.Press -> {
                    activePointers++
                    if (activePointers >= minPointers && !isDown) {
                        isDown = true

                        scope.launch {
                            delay(minDuration)
                            if (isDown && activePointers >= minPointers) {
                                action()
                            }
                        }
                    }
                }

                PointerEventType.Release -> {
                    activePointers--
                    if (activePointers < minPointers) {
                        isDown = false
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun HomeViewContentPreview() {
    BonvoyTheme {
        HomeViewContent(
                HomeUIState(),
                {},
                {},
                {},
                {},
                {},
                {},
                {},
                {},
                {},
                {},
                {},
                {},
                { _, _ -> },
                { _, _ -> },
                { _, _, _ -> },
                {},
                {},
                {},
                false,
                onNoticeHyperLickClick = {},
                onNoticerCtaClick = {},
                onNoticeClose = {},
        )
    }
}