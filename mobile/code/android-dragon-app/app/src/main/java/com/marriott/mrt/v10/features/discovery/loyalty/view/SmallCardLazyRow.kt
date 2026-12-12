package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.card.VerticalSmallCard
import com.marriott.mrt.bonvoy_components.composables.SnapLazyRow
import com.marriott.mrt.bonvoy_components.extension.consumeHorizontalNestedScroll
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.discovery.loyalty.DiscoverLoyaltyRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageNavigationItemBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageInfo
import com.marriott.mrt.v10.features.discovery.loyalty.model.VerticalCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyIntent

@Composable
fun SmallCardLazyRow(
    list: List<VerticalCardBlock>?,
    pageInfo: PageInfo,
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
            Box {
                VerticalSmallCard(
                    modifier = Modifier.size(171.dp, 259.dp),
                    imageUrl = content.image?.url.orEmpty(),
                    overline = content.overline.orEmpty(),
                    title = content.title.orEmpty(),
                    action = {
                        content.target?.let { destination ->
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
                )
                if (!content.tag?.text.isNullOrEmpty()) {
                    LoyaltyTagOverlay(
                        value = content.tag?.text.orEmpty(),
                        modifier = Modifier.padding(BonvoyTheme.generalDimens.space_large),
                        leadingIconUrl = content.tag?.icon?.url
                    )
                }
            }
        }
    }
}

@MrtPreview
@Composable
fun SmallCardLazyRowPreview() {
    val cncms = DiscoverLoyaltyRepository.loadFallbackContent(LocalContext.current)
    val tabItems = cncms?.loyaltyPage?.sections?.firstOrNull()?.items
    val marketingPageNavigationItemBlock = tabItems?.filterIsInstance<MarketingPageNavigationItemBlock>()?.firstOrNull()
    val sections = marketingPageNavigationItemBlock?.page?.sections
    val cardList = sections?.flatMap { it.subSections.orEmpty() }?.flatMap { it.cardList.orEmpty() }
    val list = cardList?.filterIsInstance<VerticalCardBlock>()
    BonvoyTheme {
        Column {
            SmallCardLazyRow(
                list = list,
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
