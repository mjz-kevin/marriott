package com.marriott.mrt.v10.features.discovery.view

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.MessageToastView
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.discovery.brand.view.BrandPage
import com.marriott.mrt.v10.features.discovery.brand.view_model.DiscoverBrandEvent
import com.marriott.mrt.v10.features.discovery.inspiration.InspirationPage
import com.marriott.mrt.v10.features.discovery.inspiration.view_model.InspirationEvent
import com.marriott.mrt.v10.features.discovery.loyalty.view.LoyaltyPage
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyEvent
import com.marriott.mrt.v10.features.discovery.view_model.DiscoverViewModel
import com.marriott.mrt.v10.features.discovery.view_model.rememberSectionState

data class TabPagerItem(
        @StringRes val titleId: Int = 0,
        @DrawableRes val iconId: Int = 0,
        val content: @Composable () -> Unit = {}
)

@Composable
fun DiscoverView(
    viewModel: DiscoverViewModel,
    onDiscoverInspirationEvent: (InspirationEvent) -> Unit,
    onDiscoverLoyaltyEvent: (DiscoverLoyaltyEvent) -> Unit,
    onDiscoverBrandEvent: (DiscoverBrandEvent) -> Unit,
) {
    val discoverUIState by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    val insSectionState = rememberSectionState("")
    val loySectionState = rememberSectionState("")
    val brSectionState = rememberSectionState("")

    val tabPages = listOf(
            TabPagerItem(
                    titleId = R.string.DISCOVER_PAGE_TOP_TAB_INSPIRATION,
                    iconId = R.drawable.ic_discover_top_tap_inspiration,
                    content = {
                        InspirationPage(
                                modifier = Modifier.fillMaxSize(),
                                onDiscoverInspirationEvent = onDiscoverInspirationEvent,
                                sectionState = insSectionState
                        )
                    }
            ),
            TabPagerItem(
                    titleId = R.string.DISCOVER_PAGE_TOP_TAB_LOYALTY,
                    iconId = R.drawable.ic_discover_top_tap_loyalty,
                    content = {
                        LoyaltyPage(
                            sectionState = loySectionState,
                            onDiscoverLoyaltyEvent = onDiscoverLoyaltyEvent,
                        )
                    }
            ),
            TabPagerItem(
                    titleId = R.string.DISCOVER_PAGE_TOP_TAB_BRANDS,
                    iconId = R.drawable.ic_discover_top_tap_brands,
                    content = {
                        BrandPage(
                                onDiscoverBrandEvent = onDiscoverBrandEvent,
                                sectionState = brSectionState
                        )
                    }
            ),
    )

    val initialPage by remember(discoverUIState.tab) {
        mutableIntStateOf(discoverUIState.tab.index)
    }

    val pagerState = rememberPagerState(initialPage) { tabPages.size }

    if (discoverUIState.section.isNotEmpty()) {
        LaunchedEffect(discoverUIState.section) {
            when (pagerState.currentPage) {
                0 -> insSectionState.updateSection(discoverUIState.section)
                1 -> loySectionState.updateSection(discoverUIState.section)
                2 -> brSectionState.updateSection(discoverUIState.section)
            }
            viewModel.updateSection("")
        }
    }

    DiscoverViewContent(
            pagerState = pagerState,
            tabPages = tabPages,
            isSignedIn = discoverUIState.isSignedIn,
            onTabSelected = remember { viewModel::onTabSelected },
            onSignInClick = remember { viewModel::onSignInClick },
            onJoinClick = remember { viewModel::onJoinClick }
    )
}

@Composable
fun DiscoverViewContent(
        tabPages: List<TabPagerItem>,
        pagerState: PagerState = rememberPagerState(0) { tabPages.size },
        isSignedIn: Boolean = false,
        onTabSelected: ((TabPagerItem, Int) -> Unit)? = null,
        onSignInClick: (() -> Unit)? = null,
        onJoinClick: (() -> Unit)? = null
) {
    // workaround for fixing https://marriottcloud.atlassian.net/browse/CNAPP-2179
    // do the measure of statusBarsPadding in parent first , then load child content
    var isWindowInsetStable by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        isWindowInsetStable = true
    }
    Box(
            modifier = Modifier
                .fillMaxSize()
                .background(BonvoyTheme.colors.headerBackground)
                .statusBarsPadding()
                .semantics { testTagsAsResourceId = true },
            contentAlignment = Alignment.BottomCenter
    ) {
        if (isWindowInsetStable) {
            TabPager(
                    pagerState = pagerState,
                    tabPages = tabPages,
                    onTabSelected = onTabSelected
            )
            if (!isSignedIn) {
                MessageToastView(
                    modifier = Modifier.padding(generalDimens.space_large),
                    iconResId = R.drawable.ic_login,
                    message = stringResource(R.string.DISCOVER_LOGIN_MESSAGE),
                    primaryButtonText = stringResource(R.string.DISCOVER_LOGIN_MESSAGE_LOGIN),
                    secondaryButtonText = stringResource(R.string.DISCOVER_LOGIN_MESSAGE_REGISTER),
                    onPrimaryButtonClick = onSignInClick,
                    onSecondaryButtonClick = onJoinClick
                )
            }
        }
    }
}

@Preview(showBackground = true, locale = "zh")
@Composable
fun DiscoverViewContentPreview() {
    val tabPages = listOf(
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
    BonvoyTheme {
        DiscoverViewContent(
                tabPages = tabPages,
        )
    }
}