package com.marriott.mrt.v10.core.repositories.cms

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.AndroidChinaLoyaltySubTabQuery
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.AuctionQualifierTagBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.CampaignPageNavigationItemBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.CircularCardBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.CobrandCardBlockCtaFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.CobrandCardBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.HeroBannerBlockCtaFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.HeroBannerBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.HotelCardBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.LoyaltyPageFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MarketingPageBottomSheetFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MarketingPageBottomSheetItemsFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MarketingPageFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MarketingPageNavigationItemBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MarketingSectionBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MarketingSectionBlockSubSectionsCtaFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MarketingSectionBlockSubSectionsFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MediaFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MerchandiseTrackingBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MiniCardBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MiniCardBlockTargetFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.MoreChoicesPageFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.PageNavigationBarBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.PageTrackingBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.PointsPerNightTagBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.PromotionCardBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.RegularTagBlockFragment
import com.marriott.mrt.bonvoy_api.apollo.cms.marriott.fragment.VerticalCardBlockFragment
import com.marriott.mrt.v10.features.discovery.loyalty.model.AuctionQualifierTagBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.BottomSheetItemBody
import com.marriott.mrt.v10.features.discovery.loyalty.model.CampaignPageNavigationItemBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.CardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.CarouselData
import com.marriott.mrt.v10.features.discovery.loyalty.model.CircularCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.CncmsData
import com.marriott.mrt.v10.features.discovery.loyalty.model.CobrandCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.CommonCta
import com.marriott.mrt.v10.features.discovery.loyalty.model.HeroBannerBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.HotelCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.HotelCode
import com.marriott.mrt.v10.features.discovery.loyalty.model.LoyaltyPage
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPage
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageBottomSheet
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageBottomSheetItem
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageBottomSheetTermsAndCondition
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingPageNavigationItemBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingSectionBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MarketingSectionBlockSubSection
import com.marriott.mrt.v10.features.discovery.loyalty.model.Media
import com.marriott.mrt.v10.features.discovery.loyalty.model.MerchandiseTrackingBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MiniCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.MiniCardBlockTarget
import com.marriott.mrt.v10.features.discovery.loyalty.model.MoreChoicesPage
import com.marriott.mrt.v10.features.discovery.loyalty.model.OptionCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageNavigationBarBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageNavigationBarBlockItems
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageTrackingBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PointsPerNightTagBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PromotionCardBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.RegularTagBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.Tag
import com.marriott.mrt.v10.features.discovery.loyalty.model.VerticalCardBlock

fun AndroidChinaLoyaltySubTabQuery.Cncms.toCncmsData(): CncmsData {
    return CncmsData(
        serverTime = serverTime.toString(),
        loyaltyPage = loyaltyPage?.toLoyaltyPage(),
        moreChoicesPage = moreChoicesPage?.toMoreChoicesPage()
    )
}

private fun AndroidChinaLoyaltySubTabQuery.LoyaltyPage.toLoyaltyPage(): LoyaltyPage {
    val fragment = loyaltyPageFragment
    return LoyaltyPage(
        sections = fragment.sections?.mapNotNull { it.toSection() },
        carousel = fragment.carousel?.toCarouselData(),
    )
}

private fun LoyaltyPageFragment.Section.toSection(): PageNavigationBarBlock? {
    val fragment = pageNavigationBarBlockFragment ?: return null
    return PageNavigationBarBlock(
        items = fragment.items?.mapNotNull { it.item() },
        blockType = fragment.blockType
    )
}

private fun AndroidChinaLoyaltySubTabQuery.MoreChoicesPage.toMoreChoicesPage(): MoreChoicesPage {
    val fragment = moreChoicesPageFragment
    return MoreChoicesPage(
        title = fragment.title,
        sections = fragment.sections?.map { it.toOptionCardBlock() },
    )
}

private fun MoreChoicesPageFragment.Section.toOptionCardBlock(): OptionCardBlock {
    val fragment = optionCardBlockFragment
    return OptionCardBlock(
        title = fragment?.title,
        icon = fragment?.icon?.mediaFragment?.toMedia(),
        target = fragment?.target,
        trackings = fragment?.trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        },
        blockType = fragment?.blockType
    )
}

private fun LoyaltyPageFragment.Carousel.toCarouselData(): CarouselData {
    return CarouselData(
        items = items?.mapNotNull { it.heroBannerBlockFragment?.toHeroBannerBlock() },
    )
}

private fun HeroBannerBlockFragment.toHeroBannerBlock(): HeroBannerBlock {
    return HeroBannerBlock(
        tags = tags?.mapNotNull { it.regularTagBlockFragment?.toRegularTagBlock() },
        title = title,
        body = body,
        image = image?.mediaFragment?.toMedia(),
        cta = cta?.heroBannerBlockCtaFragment?.toHeroBannerBlockCta(),
        target = target,
        endDateTime = endDateTime?.toString(),
        trackings = trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        },
        blockType = blockType
    )
}

private fun MediaFragment.toMedia(): Media {
    return Media(url = url)
}

private fun MerchandiseTrackingBlockFragment.toMerchandiseTrackingBlock(): MerchandiseTrackingBlock {
    return MerchandiseTrackingBlock(
        lane = lane,
        type = type,
        msg = msg,
        blockType = blockType
    )
}

private fun PageTrackingBlockFragment.toPageTrackingBlock(): PageTrackingBlock {
    return PageTrackingBlock(
        pageName = pageName,
        id = id,
        blockName = blockName,
        blockType = blockType
    )
}

private fun PageNavigationBarBlockFragment.Item.item(): PageNavigationBarBlockItems? {
    return campaignPageNavigationItemBlockFragment?.toCampaignPageNavigationItemBlock()
        ?: marketingPageNavigationItemBlockFragment?.toMarketingPageNavigationItemBlock()
}

private fun HeroBannerBlockCtaFragment.toHeroBannerBlockCta(): CommonCta {
    return CommonCta(
        text = text,
        target = target
    )
}

private fun RegularTagBlockFragment.toRegularTagBlock(): RegularTagBlock {
    return RegularTagBlock(
        icon = icon?.mediaFragment?.toMedia(),
        text = text,
        blockType = blockType
    )
}

private fun PointsPerNightTagBlockFragment.toPointsPerNightTagBlock(): PointsPerNightTagBlock {
    return PointsPerNightTagBlock(
        icon = icon?.mediaFragment?.toMedia(),
        pointsPerNight = pointsPerNight?.toInt(),
        id = id,
        blockName = blockName,
        blockType = blockType
    )
}

private fun AuctionQualifierTagBlockFragment.toAuctionQualifierTagBlock(): AuctionQualifierTagBlock {
    return AuctionQualifierTagBlock(
        icon = icon?.mediaFragment?.toMedia(),
        entryPoints = entryPoints?.toInt(),
        id = id,
        blockName = blockName,
        blockType = blockType
    )
}

private fun CampaignPageNavigationItemBlockFragment.toCampaignPageNavigationItemBlock(): CampaignPageNavigationItemBlock {
    return CampaignPageNavigationItemBlock(
        name = name,
        targetId = targetId,
        url = url,
        trackings = trackings?.mapNotNull {
            toPageTracking(it.pageTrackingBlockFragment)
        },
        blockType = blockType
    )
}

private fun toPageTracking(
    pageTrackingBlockFragment: PageTrackingBlockFragment?
): PageTrackingBlock? {
    return pageTrackingBlockFragment?.toPageTrackingBlock()
}

private fun toMerchandiseTracking(
    merchandiseTrackingBlockFragment: MerchandiseTrackingBlockFragment?,
): MerchandiseTrackingBlock? {
    return merchandiseTrackingBlockFragment?.toMerchandiseTrackingBlock()
}

private fun MarketingPageNavigationItemBlockFragment.toMarketingPageNavigationItemBlock(): MarketingPageNavigationItemBlock {
    return MarketingPageNavigationItemBlock(
        name = name,
        targetId = targetId,
        page = page?.marketingPageFragment?.toMarketingPage(),
        trackings = trackings?.mapNotNull {
            toPageTracking(it.pageTrackingBlockFragment)
        },
        blockType = blockType
    )
}

private fun MarketingPageFragment.toMarketingPage(): MarketingPage {
    return MarketingPage(
        sections = sections?.mapNotNull { it.marketingSectionBlockFragment?.toMarketingSectionBlock() },
        bottomSheet = bottomSheet?.marketingPageBottomSheetFragment?.toMarketingPageBottomSheet(),
    )
}

private fun MarketingPageBottomSheetFragment.toMarketingPageBottomSheet(): MarketingPageBottomSheet {
    return MarketingPageBottomSheet(
        title = title,
        items = items?.map { it.marketingPageBottomSheetItemsFragment.toMarketingPageBottomSheetItem() }
            ?.filter { !it.title.isNullOrEmpty() },
        termsAndCondition = termsAndCondition?.marketingPageBottomSheetTermsAndConditionFragment?.let {
            MarketingPageBottomSheetTermsAndCondition(it.title, it.target)
        },
        trackings = trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        },
    )
}

private fun MarketingPageBottomSheetItemsFragment.toMarketingPageBottomSheetItem(): MarketingPageBottomSheetItem {
    return MarketingPageBottomSheetItem(
        icon = icon?.mediaFragment?.toMedia(),
        title = title,
        redeemIdentifier = redeemIdentifier,
        body = convertJson(body),
        cta = cta?.marketingPageBottomSheetItemsCtaFragment?.let { CommonCta(it.text, it.target) },
    )
}

private fun convertJson(content: Any?): BottomSheetItemBody? {
    return try {
        if (content == null) {
            null
        } else {
            val gson = Gson()
            val jsonString = gson.toJson(content)
            gson.fromJson(jsonString, object : TypeToken<BottomSheetItemBody?>() {}.type)
        }
    } catch (_: Exception) {
        null
    }
}

private fun MarketingSectionBlockFragment.toMarketingSectionBlock(): MarketingSectionBlock {
    return MarketingSectionBlock(
        icon = icon?.mediaFragment?.toMedia(),
        title = title,
        description = description,
        subSections = subSections?.mapNotNull { it.marketingSectionBlockSubSectionsFragment.subSection() },
        trackings = trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        },
    )
}

private fun MarketingSectionBlockSubSectionsFragment.subSection(): MarketingSectionBlockSubSection? {
    return MarketingSectionBlockSubSection(
        title = title,
        cta = cta?.marketingSectionBlockSubSectionsCtaFragment?.toMarketingSectionBlockSubSectionCta(),
        cardList = cardList?.mapNotNull { it.card() },
        id = cardList.hashCode().toString(),
        trackings = trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        },
    ).takeIf { it.title != null || it.cta != null || !cardList.isNullOrEmpty() }
}

private fun MarketingSectionBlockSubSectionsCtaFragment.toMarketingSectionBlockSubSectionCta(): CommonCta {
    return CommonCta(
        text = text,
        target = target
    )
}

private fun MarketingSectionBlockSubSectionsFragment.CardList.card(): CardBlock? {
    return promotionCardBlockFragment?.toPromotionCardBlock()
        ?: hotelCardBlockFragment?.toHotelCardBlock()
        ?: miniCardBlockFragment?.toMiniCardBlock()
        ?: verticalCardBlockFragment?.toVerticalCardBlock()
        ?: circularCardBlockFragment?.toCircularCardBlock()
        ?: cobrandCardBlockFragment?.toCobrandCardBlock()
}

private fun PromotionCardBlockFragment.toPromotionCardBlock(): PromotionCardBlock {
    return PromotionCardBlock(
        tags = tags?.mapNotNull {
            it.regularTagBlockFragment?.toRegularTagBlock()
                ?: it.auctionQualifierTagBlockFragment?.toAuctionQualifierTagBlock()
                ?: it.pointsPerNightTagBlockFragment?.toPointsPerNightTagBlock()
        },
        overline = overline,
        title = title,
        body = body,
        image = image?.mediaFragment?.toMedia(),
        target = target,
        ctas = ctas?.map { it.cta() },
        loyaltyStripInd = loyaltyStripInd,
        trackings = trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        },
        blockType = blockType
    )
}

private fun PromotionCardBlockFragment.Cta.cta(): CommonCta {
    return promotionCardBlockCtasFragment.let {
        CommonCta(
            text = it.text,
            target = it.target,
        )
    }
}

private fun HotelCardBlockFragment.toHotelCardBlock(): HotelCardBlock {
    return HotelCardBlock(
        hotelCodes = hotelCodes?.map { it.hotelCode() },
        blockType = blockType
    )
}

private fun HotelCardBlockFragment.HotelCode.hotelCode(): HotelCode {
    return HotelCode(
        code = hotelCardBlockHotelCodesFragment.code,
        trackings = hotelCardBlockHotelCodesFragment.trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        }
    )
}

private fun MiniCardBlockFragment.toMiniCardBlock(): MiniCardBlock {
    return MiniCardBlock(
        style = style?.name,
        icon = icon?.mediaFragment?.toMedia(),
        title = title,
        body = body,
        miniCardTarget = miniCardTarget?.miniCardBlockTargetFragment?.toMiniCardBlockTarget(),
        trackings = trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        },
        blockType = blockType
    )
}

private fun MiniCardBlockTargetFragment.toMiniCardBlockTarget(): MiniCardBlockTarget {
    return MiniCardBlockTarget(
        type = type?.rawValue,
        value = value
    )
}

private fun VerticalCardBlockFragment.toVerticalCardBlock(): VerticalCardBlock {
    return VerticalCardBlock(
        tags = tags?.mapNotNull { it.tag() },
        image = image?.mediaFragment?.toMedia(),
        overline = overline,
        title = title,
        target = target,
        trackings = trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        },
        blockType = blockType
    )
}

private fun VerticalCardBlockFragment.Tag.tag(): Tag? {
    return regularTagBlockFragment?.toRegularTagBlock()
}

private fun CircularCardBlockFragment.toCircularCardBlock(): CircularCardBlock {
    return CircularCardBlock(
        icon = icon?.mediaFragment?.toMedia(),
        image = image?.mediaFragment?.toMedia(),
        overline = overline,
        title = title,
        target = target,
        trackings = trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        },
        blockType = blockType
    )
}

private fun CobrandCardBlockFragment.toCobrandCardBlock(): CobrandCardBlock {
    return CobrandCardBlock(
        title = title,
        body = body,
        image = image?.mediaFragment?.toMedia(),
        cta = cta?.cobrandCardBlockCtaFragment?.toCobrandCardBlockCta(),
        trackings = trackings?.mapNotNull {
            toMerchandiseTracking(it.merchandiseTrackingBlockFragment)
        },
        blockType = blockType
    )
}

private fun CobrandCardBlockCtaFragment.toCobrandCardBlockCta(): CommonCta {
    return CommonCta(
        text = text,
        target = target
    )
}
