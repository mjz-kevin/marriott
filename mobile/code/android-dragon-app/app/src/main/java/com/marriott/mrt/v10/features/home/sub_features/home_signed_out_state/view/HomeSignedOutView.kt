package com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.core.repositories.dem.TargetMbox
import com.marriott.mrt.v10.features.home.inapp_notice.HomeNoticeView
import com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view_model.HomeSignedOutUIState
import com.marriott.mrt.v10.features.home.sub_features.home_signed_out_state.view_model.HomeSignedOutViewModel
import com.marriott.mrt.v10.features.home.view.HomeHeroView
import com.marriott.mrt.v10.features.home.view.HomeLegacyGenericItemView
import com.marriott.mrt.v10.features.home.view.HomeSkeletonLoaderView
import com.marriott.mrt.v10.features.home.view.PrimaryOffersSectionView
import com.marriott.mrt.v10.features.home.view.searchhub.HomeSearchHubView
import com.marriott.mrt.v10.features.home.view_model.HomeUISection

@Composable
fun HomeSignedOutView(viewModel: HomeSignedOutViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    // to display: not persisted, not displayed. Value will be changed when navigating back from other page
    var isDisplaySearchHubCoachTooltip by remember { mutableStateOf(!viewModel.searchHubCoachPersisted) }

    HomeSignedOutViewContent(
        state = state,
        onLocationClick = remember { viewModel::onLocationClick },
        onNearbyClick = remember { viewModel::onNearbyClick },
        onDateSelectClick = remember { viewModel::onDateSelectClick },
        onGuestInfoClick = remember { viewModel::onGuestInfoClick },
        onSpecialRateClick = remember { viewModel::onSpecialRateClick },
        onPointsSelectionClick = remember { viewModel::onPointsSelectionClick },
        onSearchHotelClick = remember { viewModel::onSearchHotelClick },
        onSearchHubExpandOrCollapse = remember { viewModel::onSearchHubExpandOrCollapse },
        onJoinCtaClick = remember { viewModel::onJoinCtaClick },
        onDisplaySearchHubCoachTooltip = remember { viewModel::persistSearchHubCoach },
        onSearchHubCoachTooltipDisplayDone = remember { { isDisplaySearchHubCoachTooltip = false } },
        navigateToHeroDestination = remember { viewModel::navigateToHeroDestination },
        navigateToHeroCategorySearchChip = remember { viewModel::onCategorySearchItemClick },
        isDisplaySearchHubCoachTooltip = isDisplaySearchHubCoachTooltip,
        onNoticeHyperLickClick = remember { viewModel::onNoticeHyperlinkClick },
        onNoticerCtaClick = remember { viewModel::onNoticeCtaClick },
        onNoticeClose = remember { viewModel::onNoticeClose },
    )
}

@SuppressWarnings("LongParameterList")
@Composable
private fun HomeSignedOutViewContent(
    state: HomeSignedOutUIState,
    onLocationClick: () -> Unit,
    onNearbyClick: () -> Unit,
    onDateSelectClick: () -> Unit,
    onGuestInfoClick: () -> Unit,
    onSpecialRateClick: () -> Unit,
    onPointsSelectionClick: () -> Unit,
    onSearchHotelClick: () -> Unit,
    onSearchHubExpandOrCollapse: (Boolean) -> Unit,
    onJoinCtaClick: () -> Unit,
    onDisplaySearchHubCoachTooltip: () -> Unit,
    onSearchHubCoachTooltipDisplayDone: () -> Unit,
    navigateToHeroDestination: (destinationUrl: String, ctaText: String?) -> Unit,
    navigateToHeroCategorySearchChip: (ctaText: String, destinationUrl: String, analyticsLocation: String) -> Unit,
    isDisplaySearchHubCoachTooltip: Boolean,
    onNoticeHyperLickClick: (String) -> Unit,
    onNoticerCtaClick: (String) -> Unit,
    onNoticeClose: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BonvoyTheme.colors.baseBackground)
            .verticalScroll(rememberScrollState())
            .semantics { testTagsAsResourceId = true }
            .testTag("signOutHomePageScroll"),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        if (state.loading) {
            HomeSkeletonLoaderView()
        } else {
            val homeSearchHubOffset = BonvoyTheme.generalDimens.space_large
            state.sections.entries.forEach { entry ->
                key(entry.key) {
                    when (val section = entry.value) {
                        is HomeUISection.HomeHeroWrapper -> HomeHeroView(
                            item = section.item,
                            onCtaClicked = navigateToHeroDestination,
                            onCategorySearchChipClicked = navigateToHeroCategorySearchChip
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
                            onLoyaltyHeaderClick = {},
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
                            onJoinOrLoginClick = onJoinCtaClick,
                            isDisplaySearchHubCoachTooltip = isDisplaySearchHubCoachTooltip,
                            isGuest = true,
                        )

                        is HomeUISection.Legacy -> HomeLegacyGenericItemView(section.item)

                        is HomeUISection.PrimaryOffersCarousel -> PrimaryOffersSectionView(section.item)

                        is HomeUISection.NoticeBanner -> HomeNoticeView(
                            noticeUIState = section.noticeState,
                            onHyperLickClick = onNoticeHyperLickClick,
                            onCtaClick = onNoticerCtaClick,
                            onClose = onNoticeClose
                        )

                        else -> Unit
                    }
                }
            }
        }
    }
}

@Preview(locale = "zh", uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun HomeViewContentPreview() {
    BonvoyTheme {
        HomeSignedOutViewContent(
            state = HomeSignedOutUIState(
                isFirstSignIn = false,
                sections = mapOf(
                    TargetMbox.POSITION_HOME_HERO to HomeUISection.SearchHub(
                        searchInfo = HomeUISection.SearchHub.SearchInfo()
                    )
                )
            ),
            onLocationClick = {},
            onNearbyClick = {},
            onDateSelectClick = {},
            onGuestInfoClick = {},
            onSpecialRateClick = {},
            onPointsSelectionClick = {},
            onSearchHotelClick = {},
            onSearchHubExpandOrCollapse = {},
            onJoinCtaClick = {},
            onDisplaySearchHubCoachTooltip = {},
            onSearchHubCoachTooltipDisplayDone = {},
            navigateToHeroDestination = { _, _ -> },
            navigateToHeroCategorySearchChip = { _, _, _ -> },
            isDisplaySearchHubCoachTooltip = false,
            onNoticeHyperLickClick = {},
            onNoticerCtaClick = {},
            onNoticeClose = {},
        )
    }
}