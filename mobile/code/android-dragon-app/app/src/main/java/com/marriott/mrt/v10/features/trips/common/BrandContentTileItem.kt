package com.marriott.mrt.v10.features.trips.common

import com.marriott.mrt.R
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.persistence.models.dem.DEMContent
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.BaseDEMTileItem

/**
 * A CardView Tile with headline, body and Image
 */
data class BrandContentTileItem(
        override val adobeTargetKey: String,
        override val headlineText: String,
        override val analyticsName: String?,
        override val metaTags: String,
        override val category: String,
        override val bodyText: String,
        override val imageUrl: String,
        private val analytics: BaseAnalytics?,
        override val callToActionText: String,
        override val destinationUrl: String,
        private val event: (url: BaseDEMTileItem) -> Unit,
        val marginTop: Int = 0,
        val marginBottom: Int = 0,
        private val isSMB: Boolean = false,
        private val sectionMatcher: Int? = null
) : BaseDEMTileItem(
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        baseAdobeTargetKey = adobeTargetKey,
        baseItemIndex = 1,
        baseAnalytics = analytics,
        action = event
) {
    override fun getLayoutId() = if (isSMB) {
        R.layout.trips_item_res_details_smb_reservation_mbox_10
    } else {
        R.layout.trips_item_brand_content_10
    }

    override fun getHeaderLayoutId(): Int? = sectionMatcher?.let {
            R.layout.platform_item_divider_section_header_10
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false

        other as BrandContentTileItem

        return adobeTargetKey == other.adobeTargetKey &&
                headlineText == other.headlineText &&
                metaTags == other.metaTags &&
                category == other.category &&
                bodyText == other.bodyText &&
                imageUrl == other.imageUrl &&
                callToActionText == other.callToActionText &&
                destinationUrl == other.destinationUrl
    }

    override fun hashCode(): Int {
        var result = super.hashCode()
        result = 31 * result + adobeTargetKey.hashCode()
        result = 31 * result + headlineText.hashCode()
        result = 31 * result + metaTags.hashCode()
        result = 31 * result + category.hashCode()
        result = 31 * result + bodyText.hashCode()
        result = 31 * result + imageUrl.hashCode()
        result = 31 * result + callToActionText.hashCode()
        result = 31 * result + destinationUrl.hashCode()
        return result
    }

}

/**
 * Map [DEMContent] to an [BrandContentTileItem]
 *
 * @param event the lambda to execute when the tile is clicked.
 */
fun DEMContent.toBrandContentTileItem(
        analytics: BaseAnalytics,
        isSMB: Boolean = false,
        marginTop: Int = 0,
        marginBottom: Int = 0,
        sectionMatcher: Int? = null,
        event: (url: BaseDEMTileItem) -> Unit,
) = BrandContentTileItem(
        adobeTargetKey = adobeTargetKey,
        headlineText = headLineText,
        analyticsName = analyticsName,
        metaTags = metaTag,
        category = category,
        bodyText = bodyText,
        imageUrl = imageUrl,
        analytics = analytics,
        callToActionText = callToActionText,
        destinationUrl = destinationUrl,
        event = event,
        marginTop = marginTop,
        marginBottom = marginBottom,
        isSMB = isSMB,
        sectionMatcher = sectionMatcher
)
