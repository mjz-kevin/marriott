package com.marriott.mrt.v10.features.wishlist

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.features.wishlist.common.BaseWishListAnalytics
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WishListAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseWishListAnalytics(
        marriottAnalytics
) {

    companion object {
        const val WISHLIST_LANDING_PAGE_NAME = "Wishlist Landing"
    }

    override var trackingPageName: String = WISHLIST_LANDING_PAGE_NAME

    /**
     * Delete wishlist event
     */
    fun trackDeleteWishlistClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName = trackingPageName, "Delete Wishlist Click").apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = "Delete Wishlist"
                }
        )
    }

    /**
     * Create wishlist CTA button click event
     */
    fun trackCreateWishlistCTAButtonClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName = pageName,
                            location = WISHLIST_LANDING_PAGE_NAME,
                            linkDescription = "Create First WL"
                    )
                }
        )
    }

    /**
     * Create wishlist '+' Icon click event
     */
    fun trackCreateWishlistPlusIconClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName = pageName,
                            location = WISHLIST_LANDING_PAGE_NAME,
                            linkDescription = "Create WL Plus Icon"
                    )
                }
        )
    }

    /**
     * Most loved property heart icon click event
     */
    fun trackMostLovedPropertyHeartIconClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName = pageName,
                            location = WISHLIST_LANDING_PAGE_NAME,
                            linkDescription = "Property Heart"
                    )
                }
        )
    }

}
