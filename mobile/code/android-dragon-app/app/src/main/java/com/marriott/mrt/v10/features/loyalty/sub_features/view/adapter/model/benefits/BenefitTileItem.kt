package com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.benefits

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem

/**
 * Model class which contains the data for Benefit Tile item
 */
data class BenefitTileItem(
        override val adobeTargetKey: String = "",
        override val headlineText: String? = null,
        override val imageUrl: String = "",
        override val category: String = "",
        override val metaTags: String = "",
        override val destinationUrl: String? = null,
        override val analyticsName: String? = null,
        override val baseUrl: String? = null,
        override val isBrowserAuthRequired: Boolean = false,
        val benefitText: String = "",
        val nightToAchieve: Int = 0,
        val nightToRenew: Int = 0,
        val textColor: Int = 0,
        val tint: Int = 0,
        val isCobrand: Boolean = false,
        val isLoading: Boolean = false,
        private val analytics: BaseAnalytics? = null,
        val event: (url: BaseDEMTileItem) -> Unit
) : BaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = 1,
        baseAnalytics = analytics,
        action = event,
        isBrowserAuthRequired = isBrowserAuthRequired
) {

    // linkDescription only used for cobrand tile items, so return null to avoid sending
    // cobrand analytics data for regular Adobe Target placements
    override val linkDescription: String? = if (isCobrand) super.linkDescription else null

    companion object {
        const val META_TAG_IMAGE_RIGHT = "imageOnRight"
    }

    override fun getLayoutId(): Int = if (metaTags.equals(META_TAG_IMAGE_RIGHT, true)) {
        R.layout.loyalty_list_item_my_account_benefit_tile_right_icon_10
    } else {
        R.layout.loyalty_list_item_my_account_benefit_tile_10
    }

    override fun trackAnalyticsClick() {
        if (isCobrand) {
            analytics?.trackCoBrandTileClick(
                    baseAdobeTargetKey.getOrDefault(),
                    linkDescription.getOrDefault(),
                    metaTags.getOrDefault(),
                    category.getOrDefault()
            )
        } else {
            super.trackAnalyticsClick()
        }
    }

    override fun trackAnalyticsImpression(): String? {
        if (isCobrand) {
            analytics?.trackCoBrandTileImpression(
                    baseAdobeTargetKey.getOrDefault(),
                    linkDescription.getOrDefault(),
                    metaTags.getOrDefault(),
                    category.getOrDefault()
            )
        }
        return super.trackAnalyticsImpression()
    }
}

/**
 * Extension function to create a [BenefitTileItem] from the [DEMContent] we receive. This
 * reduces duplicate code since about half of the data comes directly from DEM, so only the optional
 * and dynamic fields need to be provided.
 */
fun DEMContent.toBenefitTileItem(
        imageUrl: String,
        benefitText: String,
        nightToAchieve: Int = 0,
        nightToRenew: Int = 0,
        textColor: Int = 0,
        tint: Int = 0,
        isCobrand: Boolean = false,
        analytics: BaseAnalytics?,
        event: (url: BaseDEMTileItem) -> Unit
) = BenefitTileItem(
        adobeTargetKey = adobeTargetKey,
        headlineText = getHeaderShort(),
        imageUrl = imageUrl,
        category = category,
        metaTags = metaTag,
        destinationUrl = destinationUrl,
        analyticsName = analyticsName,
        baseUrl = baseUrl,
        isBrowserAuthRequired = isBrowserAuthRequired,
        benefitText = benefitText,
        nightToAchieve = nightToAchieve,
        nightToRenew = nightToRenew,
        textColor = textColor,
        tint = tint,
        isCobrand = isCobrand,
        analytics = analytics,
        event = event
)
