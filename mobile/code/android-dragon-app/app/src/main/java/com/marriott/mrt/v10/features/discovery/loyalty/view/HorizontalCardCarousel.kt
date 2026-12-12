package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PageSize
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.marriott.mrt.bonvoy_components.card.HorizontalStandard
import com.marriott.mrt.bonvoy_components.card.HorizontalStandardSkeleton
import com.marriott.mrt.bonvoy_components.extension.consumeHorizontalNestedScroll
import com.marriott.mrt.bonvoy_components.extension.shadow02
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.discovery.loyalty.DiscoverLoyaltyRepository
import com.marriott.mrt.v10.features.discovery.loyalty.model.HotelCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.HotelCode
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageNavigationItemBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MerchandiseTrackingBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageInfo
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.DiscoverLoyaltyIntent
import com.marriott.mrt.v10.features.discovery.loyalty.view_model.PropertyInfo

@Composable
fun HorizontalCardCarousel(
    subSectionId: String?,
    list: List<HotelCardBlock>?,
    pageInfo: PageInfo,
    propertySubSectionMap: Map<String, Map<String, PropertyInfo>>,
    initialPage: Int = 0,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    val hotelCodes = list?.firstOrNull()?.hotelCodes?.filter { !it.code.isNullOrEmpty() }
    val propertyInfoMap = propertySubSectionMap[subSectionId]
    if (hotelCodes.isNullOrEmpty() || subSectionId.isNullOrEmpty()) return

    HorizontalCardCarouselInner(
        subSectionId = subSectionId,
        hotelCodes = hotelCodes,
        pageInfo = pageInfo,
        propertyInfoMap = propertyInfoMap.orEmpty(),
        initialPage = initialPage,
        processIntent = processIntent,
    )
}

@Composable
private fun HorizontalCardCarouselInner(
    subSectionId: String,
    hotelCodes: List<HotelCode>,
    pageInfo: PageInfo,
    propertyInfoMap: Map<String, PropertyInfo>,
    initialPage: Int = 0,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    val pagerState = rememberPagerState(initialPage) { hotelCodes.size }

    HorizontalPager(
        modifier = Modifier.consumeHorizontalNestedScroll(),
        state = pagerState,
        pageSize = PageSize.Fill,
        pageSpacing = generalDimens.space_large,
        contentPadding = PaddingValues(horizontal = generalDimens.space_xlarge),
    ) { page ->
        if (propertyInfoMap.isEmpty()) {
            HorizontalStandardSkeleton(modifier = Modifier.fillMaxWidth())
        } else {
            val item = hotelCodes.getOrNull(page)
            val propertyInfo = propertyInfoMap[item?.code]
            HorizontalCard(
                index = page,
                propertyInfo = propertyInfo,
                pageInfo = pageInfo,
                tracking = item?.trackings?.firstOrNull(),
                processIntent = processIntent,
            )
        }
    }
    if (propertyInfoMap.isEmpty()) {
        LaunchedEffect(Unit) {
            processIntent(DiscoverLoyaltyIntent.LoadProperty(subSectionId, hotelCodes.mapNotNull { it.code }))
        }
    }
}

@Composable
private fun HorizontalCard(
    index: Int,
    propertyInfo: PropertyInfo?,
    pageInfo: PageInfo,
    tracking: MerchandiseTrackingBlock?,
    processIntent: (DiscoverLoyaltyIntent) -> Unit,
) {
    propertyInfo ?: return

    LaunchedEffect(index) {
        processIntent.invoke(
            DiscoverLoyaltyIntent.OnMerchandisingImpression(
                tracking = tracking,
                subTabPageName = pageInfo.pageName,
                position = index,
            )
        )
    }
    HorizontalStandard(
        leadingImage = propertyInfo.image.orEmpty(),
        title = propertyInfo.title.orEmpty(),
        body = propertyInfo.subTitle,
        modifier = Modifier
            .fillMaxWidth()
            .shadow02(),
    ) {
        processIntent(
            DiscoverLoyaltyIntent.OnMerchandisingClick(
                tracking = tracking,
                subTabPageName = pageInfo.pageName,
                position = index,
                url = propertyInfo.destination.orEmpty(),
            )
        )
    }
}

@MrtPreview
@Composable
private fun HorizontalCardCarouselInnerPreview() {
    val cncms = DiscoverLoyaltyRepository.loadFallbackContent(LocalContext.current)
    val tabItems = cncms?.loyaltyPage?.sections?.firstOrNull()?.items
    val marketingPageNavigationItemBlock = tabItems?.filterIsInstance<MarketingPageNavigationItemBlock>()?.firstOrNull()
    val sections = marketingPageNavigationItemBlock?.page?.sections
    val cardList = sections?.flatMap { it.subSections.orEmpty() }?.flatMap { it.cardList.orEmpty() }
    val list = cardList?.filterIsInstance<HotelCardBlock>()
    val hotelCodes = list?.firstOrNull()?.hotelCodes?.filter { !it.code.isNullOrEmpty() }
    val propertyInfoMap = mapOf(
        "SHAJW" to PropertyInfo(
            code = "SHAJW",
            title = "上海明天广场JW万豪酒店",
            subTitle = "53,000 积分 / 住宿",
            image = "https://cache.marriott.com/is/image/marriotts7prod/rz-rcr-rissai-valley-39668-18383:Wide-Ver",
            destination = "",
        ),
        "HKGAK" to PropertyInfo(
            code = "HKGAK",
            title = "香港傲途格精选酒店",
            subTitle = "53,000 积分 / 住宿",
            image = "https://cache.marriott.com/is/image/marriotts7prod/rz-rcr-rissai-valley-39668-18383:Wide-Ver",
            destination = "",
        ),
        "JZHRZ" to PropertyInfo(
            code = "JZHRZ",
            title = "日赛谷丽思卡尔顿隐世酒店",
            subTitle = "53,000 积分 / 住宿",
            image = "https://cache.marriott.com/is/image/marriotts7prod/rz-rcr-rissai-valley-39668-18383:Wide-Ver",
            destination = "",
        ),
    )
    BonvoyTheme {
        Column {
            HorizontalCardCarouselInner(
                subSectionId = "1",
                hotelCodes = hotelCodes.orEmpty(),
                pageInfo = PageInfo(
                    showStickySection = false,
                    selectedTabContent = null,
                    bottomSheetModel = null,
                    sections = null,
                    pageName = null,
                ),
                propertyInfoMap = emptyMap()
            ) {}
            HorizontalCardCarouselInner(
                subSectionId = "2",
                hotelCodes = hotelCodes.orEmpty(),
                pageInfo = PageInfo(
                    showStickySection = false,
                    selectedTabContent = null,
                    bottomSheetModel = null,
                    sections = null,
                    pageName = null,
                ),
                propertyInfoMap = propertyInfoMap,
            ) {}
        }
    }
}
