package com.marriott.mrt.v10.features.discovery.loyalty.model

import android.os.Parcelable
import com.google.gson.annotations.JsonAdapter
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.indexOf
import com.marriott.mrt.v10.features.discovery.utils.DiscoverConstants
import kotlinx.parcelize.IgnoredOnParcel
import kotlinx.parcelize.Parcelize
import java.time.Instant

@Parcelize
data class Audience(
    val memberDaysSinceJoining: Int?,
    val memberLevel: String?,
    val memberNightsNextLevel: Int?,
    val memberPointsBalance: Int?,
    val profileCountry: String?,
) : Parcelable

@Parcelize
data class DiscoverLoyaltyData(
    val data: GetLoyaltyAndMoreChoicesPagesResponse?,
) : Parcelable

@Parcelize
data class GetLoyaltyAndMoreChoicesPagesResponse(
    val cncms: CncmsData?
) : Parcelable

@Parcelize
data class CncmsData(
    val serverTime: String,
    val loyaltyPage: LoyaltyPage?,
    val moreChoicesPage: MoreChoicesPage?
) : Parcelable {
    val carouselItems: List<HeroBannerBlock>?
        get() = loyaltyPage?.carousel?.items

    val sectionItems: List<PageNavigationBarBlockItems>?
        get() = loyaltyPage?.sections?.firstOrNull()?.items

    val tabs: List<String>?
        get() = sectionItems?.mapNotNull { it.name }

    fun extractPageInfo(selectedIndex: Int): PageInfo {
        val selectedTabContent = sectionItems?.getOrNull(selectedIndex)
        return PageInfo(
            showStickySection = sectionItems?.get(selectedIndex)?.isMarketingPage().getOrFalse(),
            selectedTabContent = selectedTabContent,
            bottomSheetModel = (selectedTabContent as? MarketingPageNavigationItemBlock)?.page?.bottomSheet,
            sections = (selectedTabContent as? MarketingPageNavigationItemBlock)?.page?.sections,
            pageName = selectedTabContent?.trackings?.firstOrNull()?.pageName,
        )
    }

    fun findItemIndex(targetId: String): Int? = sectionItems?.indexOf { it.targetId == targetId }
}

data class PageInfo(
    val showStickySection: Boolean,
    val selectedTabContent: PageNavigationBarBlockItems?,
    val bottomSheetModel: MarketingPageBottomSheet?,
    val sections: List<MarketingSectionBlock>?,
    val pageName: String?,
)

@Parcelize
data class LoyaltyPage(
    val sections: List<PageNavigationBarBlock>?,
    val carousel: CarouselData?,
) : Parcelable

@Parcelize
data class CarouselData(
    val items: List<HeroBannerBlock>?,
) : Parcelable

@Parcelize
data class MoreChoicesPage(
    val title: String?,
    val sections: List<OptionCardBlock>?,
) : Parcelable

@Parcelize
data class PageNavigationBarBlock(
    val items: List<PageNavigationBarBlockItems>?,
    val blockType: String?
) : Parcelable

@JsonAdapter(NavigationItemDeserializer::class)
@Parcelize
sealed class PageNavigationBarBlockItems(
    @Transient open val name: String?,
    @Transient open val blockType: String?,
    @Transient open val targetId: String?,
    @Transient open val trackings: List<PageTrackingBlock>?,
) : Parcelable {
    fun isMarketingPage() = DiscoverConstants.PAGE_NAVIGATION_ITEM_MARKETING == blockType
}

@Parcelize
data class CampaignPageNavigationItemBlock(
    override val name: String?,
    override val targetId: String?,
    val url: String?,
    override val trackings: List<PageTrackingBlock>?,
    override val blockType: String?
) : PageNavigationBarBlockItems(name, blockType, targetId, trackings)

@Parcelize
data class MarketingPageNavigationItemBlock(
    override val name: String?,
    override val targetId: String?,
    val page: MarketingPage?,
    override val trackings: List<PageTrackingBlock>?,
    override val blockType: String?
) : PageNavigationBarBlockItems(name, blockType, targetId, trackings)

@Parcelize
data class Cta(
    val layout: List<CtaLayout>?,
    val id: String?,
    val blockName: String?,
    val blockType: String?
) : Parcelable

@Parcelize
data class CtaLayout(
    val ctaText: CtaText?,
    val ctaButton: CtaButton?
) : Parcelable

@Parcelize
data class CtaText(
    val text: TextType?,
    val id: String?,
    val blockName: String?,
    val blockType: String?
) : Parcelable

@Parcelize
data class CtaButton(
    val label: String?,
    val url: String?,
    val icon: Media?,
    val id: String?,
    val blockName: String?,
    val blockType: String?
) : Parcelable

@Parcelize
data class MarketingPage(
    val sections: List<MarketingSectionBlock>?,
    val bottomSheet: MarketingPageBottomSheet?,
) : Parcelable

@Parcelize
data class MarketingSectionBlock(
    val icon: Media?,
    val title: String?,
    val description: String?,
    val subSections: List<MarketingSectionBlockSubSection>?,
    val trackings: List<MerchandiseTrackingBlock>?,
) : Parcelable

@Parcelize
data class MarketingSectionBlockSubSection(
    val title: String?,
    val cta: CommonCta?,
    val cardList: List<CardBlock>?,
    val id: String?,
    val trackings: List<MerchandiseTrackingBlock>?,
) : Parcelable

@Parcelize
data class CommonCta(
    val text: String?,
    val target: String?
) : Parcelable

@JsonAdapter(CardBlockDeserializer::class)
@Parcelize
sealed class CardBlock(
    @Transient open val blockType: String?
) : Parcelable

@Parcelize
data class CampaignCardBlock(
    val title: String?,
    val subtitle: String?,
    val description: String?,
    val ctas: List<CommonCta>?,
    val icon: Media?,
    val image: Media?,
    val imageLayout: String?,
    val descriptionLayout: String?,
    val trackings: List<MerchandiseTrackingBlock>?,
    val id: String?,
    val blockName: String?,
    override val blockType: String?
) : CardBlock(blockType)

@Parcelize
data class PromotionCardBlock(
    val tags: List<Tag>?,
    val overline: String?,
    val title: String?,
    val body: String?,
    val image: Media?,
    val target: String?,
    val ctas: List<CommonCta>?,
    val loyaltyStripInd: Boolean?,
    val trackings: List<MerchandiseTrackingBlock>?,
    override val blockType: String?
) : CardBlock(blockType) {
    val leftCta: CommonCta?
        get() = ctas?.getOrNull(1)
    val rightCta: CommonCta?
        get() = ctas?.firstOrNull()
}

@JsonAdapter(TagDeserializer::class)
@Parcelize
sealed class Tag(
    @Transient open val icon: Media?,
    @Transient open val blockType: String?
) : Parcelable

@Parcelize
data class RegularTagBlock(
    override val icon: Media?,
    val text: String?,
    override val blockType: String?
) : Tag(icon, blockType)

@Parcelize
data class PointsPerNightTagBlock(
    override val icon: Media?,
    val pointsPerNight: Int?,
    val id: String?,
    val blockName: String?,
    override val blockType: String?
) : Tag(icon, blockType)

@Parcelize
data class AuctionQualifierTagBlock(
    override val icon: Media?,
    val entryPoints: Int?,
    val id: String?,
    val blockName: String?,
    override val blockType: String?
) : Tag(icon, blockType)

@Parcelize
data class HotelCardBlock(
    val hotelCodes: List<HotelCode>?,
    override val blockType: String?
) : CardBlock(blockType)

@Parcelize
data class HotelCode(
    val code: String?,
    val trackings: List<MerchandiseTrackingBlock>?,
) : Parcelable

@Parcelize
data class MiniCardBlock(
    val style: String?,
    val icon: Media?,
    val title: String?,
    val body: String?,
    val miniCardTarget: MiniCardBlockTarget?,
    val trackings: List<MerchandiseTrackingBlock>?,
    override val blockType: String?
) : CardBlock(blockType)

@Parcelize
data class MiniCardBlockTarget(
    val type: String?,
    val value: String?
) : Parcelable

@Parcelize
data class VerticalCardBlock(
    val tags: List<Tag>?,
    val image: Media?,
    val overline: String?,
    val title: String?,
    val target: String?,
    val trackings: List<MerchandiseTrackingBlock>?,
    override val blockType: String?
) : CardBlock(blockType) {
    val tag: RegularTagBlock?
        get() = tags?.firstOrNull() as? RegularTagBlock
}

@Parcelize
data class CircularCardBlock(
    val icon: Media?,
    val image: Media?,
    val overline: String?,
    val title: String?,
    val target: String?,
    val trackings: List<MerchandiseTrackingBlock>?,
    override val blockType: String?
) : CardBlock(blockType) {
    val media: Media?
        get() = image ?: icon
}

@Parcelize
data class CobrandCardBlock(
    val title: String?,
    val body: String?,
    val image: Media?,
    val cta: CommonCta?,
    val trackings: List<MerchandiseTrackingBlock>?,
    override val blockType: String?
) : CardBlock(blockType)

@Parcelize
data class OptionCardBlock(
    val title: String?,
    val icon: Media?,
    val target: String?,
    val trackings: List<MerchandiseTrackingBlock>?,
    override val blockType: String?
) : CardBlock(blockType)

@Parcelize
data class HeroBannerBlock(
    val tags: List<Tag>?,
    val title: String?,
    val body: String?,
    val image: Media?,
    val cta: CommonCta?,
    val target: String?,
    val endDateTime: String?,
    val trackings: List<MerchandiseTrackingBlock>?,
    val blockType: String?
) : Parcelable {
    @IgnoredOnParcel
    private var _endDateTimeMills: Long? = null

    val endDateTimeMills: Long?
        get() {
            if (_endDateTimeMills == null) {
                _endDateTimeMills = endDateTime?.let { timeStr ->
                    runCatching { Instant.parse(timeStr).toEpochMilli() }.getOrNull()
                }
            }
            return _endDateTimeMills
        }
}

@Parcelize
data class Media(
    val url: String?,
) : Parcelable

@JsonAdapter(TrackingBlockDeserializer::class)
@Parcelize
sealed class TrackingBlock(
    @Transient open val blockType: String?
) : Parcelable

@Parcelize
data class MerchandiseTrackingBlock(
    val lane: String?,
    val type: String?,
    val msg: String?,
    override val blockType: String?
) : TrackingBlock(blockType)

@Parcelize
data class PageTrackingBlock(
    val pageName: String?,
    val id: String?,
    val blockName: String?,
    override val blockType: String?
) : TrackingBlock(blockType)

@Parcelize
data class MarketingPageBottomSheet(
    val title: String?,
    val items: List<MarketingPageBottomSheetItem>?,
    val termsAndCondition: MarketingPageBottomSheetTermsAndCondition?,
    val trackings: List<MerchandiseTrackingBlock>?,
) : Parcelable

@Parcelize
data class MarketingPageBottomSheetItem(
    val icon: Media?,
    val title: String?,
    val redeemIdentifier: String?,
    val body: BottomSheetItemBody?,
    val cta: CommonCta?,
) : Parcelable

@Parcelize
data class BottomSheetItemBody(
    val body: List<String>?,
    val title: String?,
    val overline: String?,
) : Parcelable

@Parcelize
data class MarketingPageBottomSheetTermsAndCondition(
    val title: String?,
    val target: String?
) : Parcelable

@Parcelize
data class TextType(
    val children: List<TextChild>?
) : Parcelable

@Parcelize
data class TextChild(
    val text: String?,
    val type: String?
) : Parcelable
