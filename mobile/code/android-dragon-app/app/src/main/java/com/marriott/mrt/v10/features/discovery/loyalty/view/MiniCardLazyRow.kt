package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.card.MiniCard
import com.marriott.mrt.bonvoy_components.composables.ImageSource
import com.marriott.mrt.bonvoy_components.composables.SnapLazyRow
import com.marriott.mrt.bonvoy_components.extension.consumeHorizontalNestedScroll
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import com.marriott.mrt.v10.features.discovery.loyalty.DiscoverLoyaltyRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.ACTION_TYPE_OPEN_BOTTOM_SHEET
import com.marriott.mrt.v10.features.discovery.loyalty.model.ACTION_TYPE_OPEN_DEEPLINK
import com.marriott.mrt.v10.features.discovery.loyalty.model.CARD_STYLE_BLUE
import com.marriott.mrt.v10.features.discovery.loyalty.model.CARD_STYLE_CORAL
import com.marriott.mrt.v10.features.discovery.loyalty.model.CARD_STYLE_GREEN
import com.marriott.mrt.v10.features.discovery.loyalty.model.CARD_STYLE_WHITE
import com.marriott.mrt.v10.features.discovery.loyalty.model.CARD_STYLE_YELLOW
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageNavigationItemBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MiniCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MiniCardStyle
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageInfo
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyIntent

@Composable
internal fun MiniCardLazyRow(
    list: List<MiniCardBlock>?,
    pageInfo: PageInfo,
    levelType: String?,
    displayBottomSheet: (String) -> Unit,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    if (list.isNullOrEmpty()) return

    SnapLazyRow(
        modifier = Modifier
            .fillMaxWidth()
            .consumeHorizontalNestedScroll(),
    ) {
        itemsIndexed(items = list) { index, content ->
            LaunchedEffect(Unit) {
                processIntent(
                    DiscoverLoyaltyIntent.OnMerchandisingImpression(
                        tracking = content.trackings?.firstOrNull(),
                        subTabPageName = pageInfo.pageName,
                        position = index,
                    )
                )
            }
            MiniCard(
                modifier = Modifier.size(151.dp, 100.dp),
                imageSource = ImageSource.parse(url = content.icon?.url.orEmpty()),
                title = content.title,
                body = content.body,
                backgroundColor = content.style.toBackgroundColor(),
                iconTintColor = getTintColor(content.style, levelType),
                action = {
                    content.miniCardTarget?.let { action ->
                        when (action.type) {
                            ACTION_TYPE_OPEN_BOTTOM_SHEET -> action.value?.let { destination ->
                                processIntent(
                                    DiscoverLoyaltyIntent.OnMerchandisingClick(
                                        tracking = content.trackings?.firstOrNull(),
                                        subTabPageName = pageInfo.pageName,
                                        position = index,
                                    )
                                )
                                displayBottomSheet(destination)
                            }

                            ACTION_TYPE_OPEN_DEEPLINK -> action.value?.let { destination ->
                                processIntent(
                                    DiscoverLoyaltyIntent.OnMerchandisingClick(
                                        tracking = content.trackings?.firstOrNull(),
                                        subTabPageName = pageInfo.pageName,
                                        position = index,
                                        url = destination,
                                    )
                                )
                            }
                        }
                    }
                }
            )
        }
    }
}

@Composable
private fun String?.toBackgroundColor(): Color =
    when (this) {
        CARD_STYLE_CORAL -> BonvoyTheme.colors.accentMediumCoral
        CARD_STYLE_GREEN -> BonvoyTheme.colors.accentGreen
        CARD_STYLE_BLUE -> BonvoyTheme.colors.accentBlue
        CARD_STYLE_YELLOW -> BonvoyTheme.colors.accentYellow
        else -> BonvoyTheme.colors.accentWhite
    }

@Composable
private fun getTintColor(@MiniCardStyle style: String?, levelType: String?): Color =
    when (style) {
        CARD_STYLE_WHITE -> levelType.findRewardLevelComposeColorByCode()
        else -> BonvoyTheme.colors.iconDefault.copy(alpha = 0.2f)
    }

@MrtPreview
@Composable
private fun MiniCardLazyRowPreview() {
    val cncms = DiscoverLoyaltyRepository.loadFallbackContent(LocalContext.current)
    val tabItems = cncms?.loyaltyPage?.sections?.firstOrNull()?.items
    val marketingPageNavigationItemBlock = tabItems?.filterIsInstance<MarketingPageNavigationItemBlock>()?.firstOrNull()
    val sections = marketingPageNavigationItemBlock?.page?.sections
    val cardList = sections?.flatMap { it.subSections.orEmpty() }?.flatMap { it.cardList.orEmpty() }
    val list = cardList?.filterIsInstance<MiniCardBlock>()
    BonvoyTheme {
        Column {
            MiniCardLazyRow(
                list = list,
                levelType = "MRD",
                displayBottomSheet = {},
                pageInfo = PageInfo(
                    showStickySection = false,
                    selectedTabContent = null,
                    bottomSheetModel = null,
                    sections = null,
                    pageName = null,
                ),
                processIntent = {}
            )
        }
    }
}
