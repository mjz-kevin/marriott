package com.marriott.mrt.v10.features.wishlist.common

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants

abstract class BaseWishListAnalytics(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics = marriottAnalytics) {

    companion object {
        const val PAGE_NAME = "BaseWishlist"
        const val MOBILE_APP_WISHLIST = "Mobile App Wishlist"
        const val WISHLIST_ACTION_TYPE_NA = "N/A"
    }

    //Page Name getting initialized from the Source Page which does Wishlist operations.
    abstract var trackingPageName: String

    final override fun pageName() = trackingPageName

    //Track when user clicked heart icon in Book/Home/Trips pages
    fun propertyHeartClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = trackingPageName,
                        action = MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName = pageName,
                            location = MarriottAnalyticsConstants.Common.Value.LOC_BODY,
                            linkDescription = "Property Heart"
                    )
                }
        )
    }

    /**
     * Track if wishlist api has error
     */
    fun trackWishlistApiError() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(trackingPageName, MarriottAnalyticsConstants.Common.Key.TOAST_MESSAGE)
                        .apply {
                            contextData[MarriottAnalyticsConstants.Common.Key.WISHLIST_MESSAGE] = WishListAnalyticsUtils.message(
                                    loc = MOBILE_APP_WISHLIST,
                                    result = "API Failure",
                                    type = WISHLIST_ACTION_TYPE_NA,
                                    reason = "API Failure"
                            )
                        }
        )
    }

    /**
     * Rename wishlist event
     */
    fun trackRenameWishlistClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName = trackingPageName, "Rename Wishlist Click")
                        .apply {
                            contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = "Rename Wishlist"
                        }
        )
    }

}
