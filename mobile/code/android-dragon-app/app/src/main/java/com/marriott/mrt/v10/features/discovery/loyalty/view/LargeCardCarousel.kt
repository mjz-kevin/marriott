package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCard
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCardEvents
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCardState
import com.marriott.mrt.bonvoy_components.composables.LayeredStandardCardStyle
import com.marriott.mrt.bonvoy_components.extension.consumeHorizontalNestedScroll
import com.marriott.mrt.bonvoy_components.extension.shadow02
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.util.RewardLevelTypes.LevelType
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getLoyaltyGradientsBackgroundByLevelType
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getLoyaltyStripByLevelType
import com.marriott.mrt.v10.features.discovery.loyalty.DiscoverLoyaltyRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.AuctionQualifierTagBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageNavigationItemBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageInfo
import com.marriott.mrt.v10.features.discovery.loyalty.model.PointsPerNightTagBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PromotionCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.RegularTagBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.TAG_TYPE_AUCTION
import com.marriott.mrt.v10.features.discovery.loyalty.model.TAG_TYPE_REDEMPTION
import com.marriott.mrt.v10.features.discovery.loyalty.model.Tag
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyIntent
import java.text.NumberFormat
import java.util.Locale

@Composable
fun LargeCardCarousel(
    list: List<PromotionCardBlock>?,
    pageInfo: PageInfo,
    initialPage: Int = 0,
    levelType: String? = null,
    points: Int? = null,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    if (list.isNullOrEmpty()) return

    val pagerState = rememberPagerState(initialPage) { list.size }

    HorizontalPager(
        modifier = Modifier.consumeHorizontalNestedScroll(),
        state = pagerState,
        pageSize = PageSize.Fill,
        pageSpacing = generalDimens.space_large,
        contentPadding = PaddingValues(horizontal = generalDimens.space_xlarge),
    ) { page ->
        val item = list.getOrNull(page)
        val tag = item?.tags?.firstOrNull()
        val loyaltyStrip = if (item?.loyaltyStripInd == true) {
            levelType.getLoyaltyStripByLevelType()?.let { stringResource(it) }
        } else {
            null
        }
        val label = getTagTitle(tag, points)
        Box {
            LayeredStandardCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(1f)
                    .shadow02(),
                state = LayeredStandardCardState(
                    headlineCopy = item?.title.orEmpty(),
                    overlineCopy = item?.overline,
                    bodyCopy = item?.body,
                    leftButtonCopy = item?.leftCta?.text,
                    rightButtonCopy = item?.rightCta?.text,
                    loyaltyStrip = loyaltyStrip,
                ),
                style = LayeredStandardCardStyle(
                    backgroundImage = item?.image?.url.orEmpty(),
                    loyaltyBackgroundResId = levelType.getLoyaltyGradientsBackgroundByLevelType(),
                ),
                events = LayeredStandardCardEvents(
                    onItemClick = {
                        processIntent(
                            DiscoverLoyaltyIntent.OnMerchandisingClick(
                                tracking = item?.trackings?.firstOrNull(),
                                subTabPageName = pageInfo.pageName,
                                position = page,
                                url = item?.target.orEmpty(),
                            )
                        )
                    },
                    onItemImpression = {
                        processIntent(
                            DiscoverLoyaltyIntent.OnMerchandisingImpression(
                                tracking = item?.trackings?.firstOrNull(),
                                subTabPageName = pageInfo.pageName,
                                position = page,
                            )
                        )
                    },
                    onLeftButtonClick = {
                        processIntent(
                            DiscoverLoyaltyIntent.OnMerchandisingClick(
                                tracking = item?.trackings?.firstOrNull(),
                                subTabPageName = pageInfo.pageName,
                                position = page,
                                url = item?.leftCta?.target.orEmpty(),
                            )
                        )
                    },
                    onRightButtonClick = {
                        processIntent(
                            DiscoverLoyaltyIntent.OnMerchandisingClick(
                                tracking = item?.trackings?.firstOrNull(),
                                subTabPageName = pageInfo.pageName,
                                position = page,
                                url = item?.rightCta?.target.orEmpty(),
                            )
                        )
                    },
                ),
            )
            if (!label.isNullOrEmpty()) {
                LoyaltyTagOverlay(
                    value = label,
                    modifier = Modifier.padding(generalDimens.space_large),
                    tagType = tag?.blockType,
                    leadingIconUrl = tag?.icon?.url,
                )
            }
        }
    }
}

@Composable
private fun getTagTitle(tag: Tag?, points: Int?): String? {
    return when (tag?.blockType) {
        TAG_TYPE_REDEMPTION -> {
            val pointsPerNight = (tag as? PointsPerNightTagBlock)?.pointsPerNight.getOrDefault()
            val userPoints = points.getOrDefault()
            val numberFormat = remember { NumberFormat.getInstance(Locale.getDefault()) }
            if (pointsPerNight in 1..userPoints) {
                stringResource(
                    R.string.NUMBER_OF_ROOM_NIGHTS_REDEEMABLE,
                    numberFormat.format(userPoints / pointsPerNight)
                )
            } else {
                null
            }
        }

        TAG_TYPE_AUCTION -> {
            val entryPoints = (tag as? AuctionQualifierTagBlock)?.entryPoints.getOrDefault()
            val userPoints = points.getOrDefault()
            if (entryPoints in 1..userPoints) {
                stringResource(R.string.POINT_BALANCE_IS_ELIGIBLE)
            } else {
                null
            }
        }

        else -> (tag as? RegularTagBlock)?.text
    }
}

@MrtPreview
@Composable
private fun LargeCardCarouselPreview() {
    val cncms = DiscoverLoyaltyRepository.loadFallbackContent(LocalContext.current)
    val tabItems = cncms?.loyaltyPage?.sections?.firstOrNull()?.items
    val marketingPageNavigationItemBlock = tabItems?.filterIsInstance<MarketingPageNavigationItemBlock>()?.firstOrNull()
    val sections = marketingPageNavigationItemBlock?.page?.sections
    val cardList = sections?.flatMap { it.subSections.orEmpty() }?.flatMap { it.cardList.orEmpty() }
    val list = cardList?.filterIsInstance<PromotionCardBlock>()
    BonvoyTheme {
        LargeCardCarousel(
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
