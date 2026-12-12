package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.marriott.mrt.bonvoy_components.card.QuickActionCircular
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import com.marriott.mrt.v10.features.discovery.loyalty.DiscoverLoyaltyRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.CircularCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageNavigationItemBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageInfo
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyIntent

@Composable
fun VerticalCardList(
    list: List<CircularCardBlock>?,
    pageInfo: PageInfo,
    levelType: String? = null,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    list?.forEachIndexed { index, content ->
        if (index > 0) {
            Spacer(modifier = Modifier.height(generalDimens.space_large))
        }
        val tint = if (content.icon != null) {
            levelType.findRewardLevelComposeColorByCode()
        } else {
            null
        }
        LaunchedEffect(Unit) {
            processIntent.invoke(
                DiscoverLoyaltyIntent.OnMerchandisingImpression(
                    tracking = content.trackings?.firstOrNull(),
                    subTabPageName = pageInfo.pageName,
                    position = index,
                )
            )
        }
        QuickActionCircular(
            leadingImage = content.media?.url.orEmpty(),
            title = content.overline.orEmpty(),
            body = content.title,
            tint = tint,
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
        ) {
            processIntent(
                DiscoverLoyaltyIntent.OnMerchandisingClick(
                    tracking = content.trackings?.firstOrNull(),
                    subTabPageName = pageInfo.pageName,
                    position = index,
                    url = content.target.orEmpty()
                )
            )
        }
    }
}

@MrtPreview
@Composable
private fun VerticalCardListPreview() {
    val cncms = DiscoverLoyaltyRepository.loadFallbackContent(LocalContext.current)
    val tabItems = cncms?.loyaltyPage?.sections?.firstOrNull()?.items
    val marketingPageNavigationItemBlock = tabItems?.filterIsInstance<MarketingPageNavigationItemBlock>()?.firstOrNull()
    val sections = marketingPageNavigationItemBlock?.page?.sections
    val cardList = sections?.flatMap { it.subSections.orEmpty() }?.flatMap { it.cardList.orEmpty() }
    val list = cardList?.filterIsInstance<CircularCardBlock>()
    BonvoyTheme {
        Column {
            VerticalCardList(
                list = list,
                pageInfo = PageInfo(
                    showStickySection = false,
                    selectedTabContent = null,
                    bottomSheetModel = null,
                    sections = null,
                    pageName = null,
                ),
                levelType = LevelType.BASIC_MRD_MEMBER,
            ) {}
        }
    }
}
