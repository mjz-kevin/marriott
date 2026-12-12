package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marriott.mrt.bonvoy_components.card.creditcard.CreditCardCardLarge
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.discovery.loyalty.DiscoverLoyaltyRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.BODY_TYPE_CIRCULAR_CARD
import com.marriott.mrt.v10.features.discovery.loyalty.model.BODY_TYPE_COBRAND_CARD
import com.marriott.mrt.v10.features.discovery.loyalty.model.BODY_TYPE_HOTEL_CARD
import com.marriott.mrt.v10.features.discovery.loyalty.model.BODY_TYPE_MINI_CARD
import com.marriott.mrt.v10.features.discovery.loyalty.model.BODY_TYPE_PROMOTION_CARD
import com.marriott.mrt.v10.features.discovery.loyalty.model.BODY_TYPE_VERTICAL_CARD
import com.marriott.mrt.v10.features.discovery.loyalty.model.CampaignPageNavigationItemBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.CardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.CircularCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.CncmsData
import com.marriott.mrt.v10.features.discovery.loyalty.model.CobrandCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.HotelCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageNavigationItemBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MiniCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MoreChoicesPage
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageInfo
import com.marriott.mrt.v10.features.discovery.loyalty.model.PromotionCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.VerticalCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyEvent
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyIntent
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyState
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyViewModel
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.LoyaltyPageUiState
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.rememberLoyaltyPageUiState
import com.marriott.mrt.v10.features.discovery.utils.DiscoverConstants
import com.marriott.mrt.v10.features.discovery.utils.ScrollStateObserver
import com.marriott.mrt.v10.features.discovery.view_model.SectionState
import com.marriott.mrt.v10.features.discovery.view_model.rememberSectionState
import com.marriott.mrt.v10.features.web.ex.ExComposeWebView

private const val START_INDEX_OF_STICKY_HEADER = 1

@Composable
internal fun LoyaltyPage(
    sectionState: SectionState = rememberSectionState(),
    onDiscoverLoyaltyEvent: (DiscoverLoyaltyEvent) -> Unit,
) {
    val viewModel: DiscoverLoyaltyViewModel = viewModel()
    viewModel.observeEvents(LocalLifecycleOwner.current.lifecycle) {
        onDiscoverLoyaltyEvent(it)
    }
    val state = viewModel.getCurrentComposeState()
    if (state.isLoading) {
        LoyaltyPageSkeletonView()
    } else {
        LoyaltyPageContent(
            state = state,
            sectionState = sectionState,
            processIntent = viewModel::processIntent,
        )
    }
}

@Composable
fun LoyaltyPageContent(
    state: DiscoverLoyaltyState,
    sectionState: SectionState = rememberSectionState(),
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    state.discoverLoyaltyData?.let { loyaltyData ->
        val uiState = rememberLoyaltyPageUiState()
        val pageInfo = loyaltyData.extractPageInfo(uiState.selectedTabIndex)
        val listState = rememberLazyListState()
        var headerHeight by remember { mutableIntStateOf(0) }
        var containerHeight by remember { mutableIntStateOf(0) }
        val loaderHeight by remember(headerHeight, containerHeight) {
            derivedStateOf {
                (containerHeight - headerHeight).coerceAtLeast(0)
            }
        }

        if (sectionState.section.isNotEmpty()) {
            LaunchedEffect(sectionState.section) {
                if (DiscoverConstants.SECTION_TOP == sectionState.section) {
                    listState.scrollToItem(0)
                } else {
                    loyaltyData.findItemIndex(sectionState.section)?.let { index ->
                        uiState.updateSelectedTabIndex(index)
                    }
                }
                sectionState.updateSection()
            }
        }
        ScrollStateObserver(listState) { scrollMoved ->
            processIntent(DiscoverLoyaltyIntent.ScrollMoved(scrollMoved))
        }
        StickySectionSyncList(
            modifier = Modifier.onSizeChanged {
                containerHeight = it.height
            },
            listState = listState,
            showStickySection = pageInfo.showStickySection,
            startIndexOfStickyHeader = START_INDEX_OF_STICKY_HEADER,
            lazyListContent = {
                item(contentType = "header") {
                    LoyaltyHeader(
                        modifier = Modifier
                            .fillMaxWidth()
                            .onSizeChanged {
                                headerHeight = it.height
                            },
                        loyaltyData = loyaltyData,
                        levelType = state.levelType,
                        processIntent = processIntent,
                        uiState = uiState
                    )
                }
                pageInfo.selectedTabContent?.apply {
                    when (this.blockType) {
                        DiscoverConstants.PAGE_NAVIGATION_ITEM_CAMPAIGN -> loyaltyWebViewSection(
                            tabItem = this as? CampaignPageNavigationItemBlock,
                            loaderHeight = loaderHeight,
                            processIntent = processIntent,
                        )

                        DiscoverConstants.PAGE_NAVIGATION_ITEM_MARKETING -> loyaltyNativeSection(
                            nativeContent = this as? MarketingPageNavigationItemBlock,
                            moreChoicesPage = loyaltyData.moreChoicesPage,
                            pageInfo = pageInfo,
                            state = state,
                            displayBottomSheet = {
                                uiState.showBottomSheet(it)
                            },
                            processIntent = processIntent,
                        )
                    }
                }
            },
            stickyContent = { index, handleItemClick ->
                HorizontalNavigatorBar(
                    navigators = pageInfo.sections?.map { NavigatorItem(it.title.orEmpty()) }.orEmpty(),
                    levelType = state.levelType,
                    points = state.points,
                    initial = index,
                ) { index, _ ->
                    handleItemClick(index)
                }
            },
        )
        BottomSheet(
            uiState = uiState,
            pageInfo = pageInfo,
            levelType = state.levelType,
            processIntent = processIntent,
        )
    }
}

@Composable
private fun LoyaltyHeader(
    loyaltyData: CncmsData,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
    uiState: LoyaltyPageUiState,
    levelType: String?,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        DiscoverLoyaltyHero(
            heroes = loyaltyData.carouselItems.orEmpty(),
            processIntent = processIntent
        )
        DiscoverLoyaltyTabs(
            tabTitles = loyaltyData.tabs.orEmpty(),
            selectedTabIndex = uiState.selectedTabIndex,
            levelType = levelType,
            onTabSelected = {
                processIntent(
                    DiscoverLoyaltyIntent.OnPageView(
                        tracking = loyaltyData.sectionItems?.getOrNull(it)?.trackings?.firstOrNull(),
                    )
                )
                uiState.updateSelectedTabIndex(it)
            }
        )
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            color = BonvoyTheme.colors.divider
        )
    }
}

@Composable
private fun BottomSheet(
    uiState: LoyaltyPageUiState,
    pageInfo: PageInfo,
    levelType: String?,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    if (uiState.showBottomSheet) {
        pageInfo.bottomSheetModel?.let { bottomSheetModel ->
            LaunchedEffect(Unit) {
                processIntent(
                    DiscoverLoyaltyIntent.OnMerchandisingImpression(
                        tracking = bottomSheetModel.trackings?.firstOrNull(),
                        subTabPageName = pageInfo.pageName,
                        position = 0,
                    )
                )
            }
            LoyaltyBottomSheet(
                levelType = levelType,
                bottomSheetModel = bottomSheetModel,
                bottomSheetItemId = uiState.bottomSheetItemId,
                onDismiss = {
                    uiState.hideBottomSheet()
                },
                action = {
                    processIntent(
                        DiscoverLoyaltyIntent.OnMerchandisingClick(
                            tracking = bottomSheetModel.trackings?.firstOrNull(),
                            subTabPageName = pageInfo.pageName,
                            position = 0,
                            url = it,
                        )
                    )
                }
            )
        } ?: uiState.hideBottomSheet()
    }
}

private fun LazyListScope.loyaltyWebViewSection(
    tabItem: CampaignPageNavigationItemBlock?,
    loaderHeight: Int = 0,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    tabItem?.url?.takeIf { it.isNotBlank() }?.let { url ->
        item(
            key = url,
            contentType = DiscoverConstants.PAGE_NAVIGATION_ITEM_CAMPAIGN,
        ) {
            ExComposeWebView(
                url = url,
                loaderHeight = loaderHeight,
                onJsBridgeHandlerCreated = {
                    processIntent(DiscoverLoyaltyIntent.OnJsBridgeHandlerCreated(it))
                },
            )
        }
    }
}

private fun LazyListScope.loyaltyNativeSection(
    nativeContent: MarketingPageNavigationItemBlock?,
    moreChoicesPage: MoreChoicesPage?,
    pageInfo: PageInfo,
    state: DiscoverLoyaltyState,
    displayBottomSheet: (String) -> Unit,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    nativeContent?.let {
        val sections = nativeContent.page?.sections.orEmpty()
        items(
            count = sections.size,
            contentType = { "section" },
            key = { sections.getOrNull(it) ?: it },
        ) {
            val item = sections[it]
            if (it == 0) {
                Spacer(modifier = Modifier.height(generalDimens.space_large))
            }
            Column(modifier = Modifier.padding(bottom = generalDimens.space_xlarge)) {
                SectionHeader(
                    section = item,
                    pageInfo = pageInfo,
                    processIntent = processIntent,
                )
                item.subSections?.forEach { subSection ->
                    if (shouldHiddenSubsection(subSection.id, state.hiddenPropertySubSectionIds).not()) {
                        Spacer(modifier = Modifier.height(generalDimens.space_demi_xlarge))
                        if (subSection.title.isNullOrEmpty().not()) {
                            SubsectionHeader(
                                subSection = subSection,
                                pageInfo = pageInfo,
                                processIntent = processIntent,
                            )
                            Spacer(modifier = Modifier.height(generalDimens.space_large))
                        }
                        val content = subSection.cardList
                        if (!content.isNullOrEmpty()) {
                            SubsectionContentView(
                                subSectionId = subSection.id,
                                sectionBodyType = subSection.cardList.firstOrNull()?.blockType,
                                content = content,
                                pageInfo = pageInfo,
                                state = state,
                                displayBottomSheet = displayBottomSheet,
                                processIntent = processIntent
                            )
                        }
                    }
                }
            }
        }
        item(contentType = "more") {
            MoreOptionsList(
                modifier = Modifier.fillMaxWidth(),
                more = moreChoicesPage,
                pageInfo = pageInfo,
                processIntent = processIntent,
            )
        }
    }
}

private fun shouldHiddenSubsection(
    subSectionId: String?,
    hiddenPropertySubSectionIds: List<String>,
): Boolean {
    if (subSectionId == null) return false
    return hiddenPropertySubSectionIds.any { it == subSectionId }
}

@Composable
private fun SubsectionContentView(
    subSectionId: String?,
    sectionBodyType: String?,
    content: List<CardBlock>?,
    pageInfo: PageInfo,
    state: DiscoverLoyaltyState,
    displayBottomSheet: (String) -> Unit,
    processIntent: (DiscoverLoyaltyIntent) -> Unit
) {
    when (sectionBodyType) {
        BODY_TYPE_PROMOTION_CARD -> LargeCardCarousel(
            list = content?.filterIsInstance<PromotionCardBlock>(),
            pageInfo = pageInfo,
            levelType = state.levelType,
            points = state.points,
            processIntent = processIntent,
        )

        BODY_TYPE_MINI_CARD -> MiniCardLazyRow(
            list = content?.filterIsInstance<MiniCardBlock>(),
            pageInfo = pageInfo,
            levelType = state.levelType,
            displayBottomSheet = displayBottomSheet,
            processIntent = processIntent
        )

        BODY_TYPE_VERTICAL_CARD -> SmallCardLazyRow(
            list = content?.filterIsInstance<VerticalCardBlock>(),
            pageInfo = pageInfo,
            processIntent = processIntent
        )

        BODY_TYPE_CIRCULAR_CARD -> VerticalCardList(
            list = content?.filterIsInstance<CircularCardBlock>(),
            pageInfo = pageInfo,
            levelType = state.levelType,
            processIntent = processIntent,
        )

        BODY_TYPE_HOTEL_CARD -> HorizontalCardCarousel(
            subSectionId = subSectionId,
            list = content?.filterIsInstance<HotelCardBlock>(),
            pageInfo = pageInfo,
            propertySubSectionMap = state.propertySubSectionMap,
            processIntent = processIntent,
        )

        BODY_TYPE_COBRAND_CARD -> CobrandCard(content?.filterIsInstance<CobrandCardBlock>(), pageInfo, processIntent)
    }
}

@Composable
private fun CobrandCard(
    list: List<CobrandCardBlock>?,
    pageInfo: PageInfo,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    list?.firstOrNull()?.let { cobrand ->
        LaunchedEffect(Unit) {
            processIntent.invoke(
                DiscoverLoyaltyIntent.OnMerchandisingImpression(
                    tracking = cobrand.trackings?.firstOrNull(),
                    subTabPageName = pageInfo.pageName,
                    position = 0,
                )
            )
        }
        CreditCardCardLarge(
            creditCardImageUrl = cobrand.image?.url,
            titleText = cobrand.title.orEmpty(),
            bodyText = cobrand.body,
            buttonText = cobrand.cta?.text,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge)
        ) {
            processIntent(
                DiscoverLoyaltyIntent.OnMerchandisingClick(
                    tracking = cobrand.trackings?.firstOrNull(),
                    subTabPageName = pageInfo.pageName,
                    position = 0,
                    url = cobrand.cta?.target.orEmpty(),
                )
            )
        }
    }
}

@MrtPreview
@Composable
private fun LoyaltyPagePreview() {
    val discoverLoyaltyData = DiscoverLoyaltyRepository.loadFallbackContent(LocalContext.current)
    BonvoyTheme {
        LoyaltyPageContent(
            state = DiscoverLoyaltyState(
                levelType = RewardLevelTypes.LevelType.GOLD_REFERRAL_MEMBER,
                isLoading = false,
                discoverLoyaltyData = discoverLoyaltyData
            ),
            processIntent = {},
        )
    }
}
