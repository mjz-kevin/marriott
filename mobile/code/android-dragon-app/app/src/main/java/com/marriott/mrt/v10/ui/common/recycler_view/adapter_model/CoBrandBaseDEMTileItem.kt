package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.BaseAnalytics

/**
 *  An abstract super class for all the item classes representing CoBrand DEM content. This class
 *  extends [BaseDEMTileItem] to take advantage of the existing app-wide impression and click
 *  analytics, but overrides the [trackAnalyticsClick] and [trackAnalyticsImpression] methods to
 *  customize the tracking for all CoBrand tiles that extend this.
 */
abstract class CoBrandBaseDEMTileItem(
        override val adobeTargetKey: String? = null,
        override val analyticsName: String?,
        override val category: String?,
        override val metaTags: String?,
        override val itemIndex: Int? = null,
        override val imageUrl: String? = null,
        override val headlineText: String? = null,
        override val bodyText: String? = null,
        override val totalCards: Int? = null,
        override val tileDescription: String? = null,
        override val callToActionText: String? = null,
        override val destinationUrl: String? = null,
        override val baseUrl: String? = null,
        override val imageAltTag: String? = null,
        override val isLoyaltyOffer: Boolean = false,
        override val layoutHint: String? = null,
        override val offerTag: String? = null,
        override val showOfferTag: Boolean = false,
        override val offerIcon: String? = null,
        override val showBadgeIcon: Boolean = false,
        baseAdobeTargetKey: String?,
        baseItemIndex: Int?,
        baseAnalytics: BaseAnalytics?,
        action: (obj: BaseDEMTileItem) -> Unit,
) : BaseDEMTileItem(
        adobeTargetKey = adobeTargetKey,
        analyticsName = analyticsName,
        category = category,
        metaTags = metaTags,
        itemIndex = itemIndex,
        imageUrl = imageUrl,
        headlineText = headlineText,
        bodyText = bodyText,
        totalCards = totalCards,
        tileDescription = tileDescription,
        callToActionText = callToActionText,
        destinationUrl = destinationUrl,
        baseUrl = baseUrl,
        imageAltTag = imageAltTag,
        isLoyaltyOffer = isLoyaltyOffer,
        layoutHint = layoutHint,
        offerTag = offerTag,
        showOfferTag = showOfferTag,
        offerIcon = offerIcon,
        showBadgeIcon = showBadgeIcon,
        baseAdobeTargetKey = baseAdobeTargetKey,
        baseItemIndex = baseItemIndex,
        baseAnalytics = baseAnalytics,
        action = action
) {

    /**
     * Overriding to prevent the default DEM click tracking and instead track CoBrand tiles with
     * different data.
     */
    override fun trackAnalyticsClick() {
        baseAnalytics?.trackCoBrandTileClick(
                baseAdobeTargetKey.getOrDefault(),
                linkDescription.getOrDefault(),
                metaTags.getOrDefault(),
                category.getOrDefault()
        )
    }

    /**
     * Overriding to track CoBrand tile impressions separately in addition to the screen-wide
     * impressions tracking done by [BaseDEMTileItem] using "mhr.dynamiccontent".
     */
    override fun trackAnalyticsImpression(): String? {
        baseAnalytics?.trackCoBrandTileImpression(
                baseAdobeTargetKey.getOrDefault(),
                linkDescription.getOrDefault(),
                metaTags.getOrDefault(),
                category.getOrDefault()
        )
        return super.trackAnalyticsImpression()
    }
}
