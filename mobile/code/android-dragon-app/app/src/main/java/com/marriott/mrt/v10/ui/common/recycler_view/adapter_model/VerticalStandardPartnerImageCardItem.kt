package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import android.content.res.Resources
import com.marriott.mrt.MainApplication
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent

/**
 * A single, contained UI component that displays content and actions on a single topic.
 *
 * [Figma](https://www.figma.com/design/6ZjdLDIEbfhpPpWTXi3nLS/Native-App-UI-Kit?node-id=22823-444443&t=RH619Ak7cwNP8rpz-0)
 */
data class VerticalStandardPartnerImageCardItem(
        override val adobeTargetKey: String? = null,
        override val headlineText: String? = null,
        override val imageUrl: String? = null,
        override val category: String? = null,
        override val metaTags: String? = null,
        override val destinationUrl: String? = null,
        override val analyticsName: String? = null,
        override val baseUrl: String? = null,
        override val isBrowserAuthRequired: Boolean = false,
        override val itemIndex: Int = Resources.ID_NULL,
        override val totalCards: Int = Resources.ID_NULL,
        override val offerTag: String? = null,
        val hotelLogoImageRes: Int? = Resources.ID_NULL,
        val brandNameText: String,
        val brandSubTitle: String,
        private val analytics: BaseAnalytics? = null,
        val event: (url: BaseDEMTileItem) -> Unit
) : BaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = itemIndex,
        baseAnalytics = analytics,
        destinationUrl = destinationUrl,
        action = event,
        isBrowserAuthRequired = isBrowserAuthRequired
) {
    companion object {
        private const val NEW_PROMOTION_TAG = "newPromotion"
        private const val MEMBER_EXCLUSIVE_TAG = "memberExclusive"
        private const val LIMITED_TIME_OFFER_TAG = "limitedTimeOffer"
        private val offerTags = mapOf(
                NEW_PROMOTION_TAG to OfferTag(
                        R.string.NEW_PROMOTION_LABEL, R.drawable.ic_trophy_10
                ),
                MEMBER_EXCLUSIVE_TAG to OfferTag(
                        R.string.MEMBER_EXCLUSIVE_LABEL, R.drawable.ic_lock_10
                ),
                LIMITED_TIME_OFFER_TAG to OfferTag(
                        R.string.LIMITED_TIME_OFFER_LABEL, R.drawable.ic_alarm_10
                )
        )
    }

    override fun getLayoutId(): Int =
            R.layout.list_item_vertical_standard_card_item_10

    /**
     * Maps the [offerTag] to the corresponding icon resource id
     */
    fun getOfferTagIcon() = offerTag?.let {
        offerTags[it]?.icon
    } ?: Resources.ID_NULL

    /**
     * Maps the [offerTag] to the corresponding text resource id
     */
    fun getOfferTagText() = offerTag?.let {
        offerTags[it]?.text
    } ?: Resources.ID_NULL
}

/**
 * Maps a list of [DEMContent] to [VerticalStandardPartnerImageCardItem]s
 * @param logoResId Placeholder drawable when DEM doesn't provide icon
 * @param analytics Analytics for DEM clicks
 * @param event callback for handling event
 * @return List of Vertical Standard Items
 */
fun List<DEMContent>.toVerticalStandardPartnerImageCardItems(
        logoResId: Int? = R.drawable.mbop_default_01, //TODO: Asked UX for which resource should used for placeholder
        analytics: BaseAnalytics?,
        event: (url: BaseDEMTileItem) -> Unit
) = mapIndexed { index, demContent ->
    demContent.toVerticalStandardPartnerImageCardItem(
            itemIndex = index + 1,
            totalCards = size,
            logoResId = logoResId,
            analytics = analytics,
            event = event
    )
}

private fun DEMContent.toVerticalStandardPartnerImageCardItem(
        itemIndex: Int,
        totalCards: Int,
        logoResId: Int?,
        analytics: BaseAnalytics?,
        event: (url: BaseDEMTileItem) -> Unit
) = VerticalStandardPartnerImageCardItem(
        adobeTargetKey = adobeTargetKey,
        headlineText = getHeaderShort(),
        imageUrl = imageUrl,
        category = category,
        metaTags = metaTag,
        destinationUrl = destinationUrl,
        analyticsName = analyticsName,
        baseUrl = baseUrl,
        isBrowserAuthRequired = isBrowserAuthRequired,
        hotelLogoImageRes = MainApplication.instance.brandInfo.getBrandLogoWithoutExclusions(
                brandCode
        ) ?: logoResId,
        brandNameText = MainApplication.instance.brandInfo.getBrandName(brandCode).getOrDefault(),
        brandSubTitle = headLineText,
        offerTag = offerTag,
        analytics = analytics,
        itemIndex = itemIndex,
        totalCards = totalCards,
        event = event
)
