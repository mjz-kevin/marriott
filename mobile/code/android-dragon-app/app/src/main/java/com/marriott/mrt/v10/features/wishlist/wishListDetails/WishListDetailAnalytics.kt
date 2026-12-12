package com.marriott.mrt.v10.features.wishlist.wishListDetails

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.features.wishlist.common.BaseWishListAnalytics
import javax.inject.Inject

class WishListDetailAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseWishListAnalytics(
        marriottAnalytics
) {

    companion object {
        const val WISHLIST_DETAIL_PAGE_NAME = "Wishlist Details"
        const val WISHLIST_MAP_VIEW_PAGE_NAME = "Wishlist Map View"
    }

    override var trackingPageName: String = WISHLIST_DETAIL_PAGE_NAME

    /**
     * Delete property from wishlist
     */
    fun trackDeleteWishlistProperty() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = trackingPageName,
                        "Delete Wishlist Property Click"
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = "Delete Wishlist Property"
                }
        )
    }

    /**
     * Delete Wishlist confirmation
     */
    fun trackWishlistDeleteConfirmation() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName,
                            "Delete Wishlist Popup", "Wishlist Deleted"
                    )
                }
        )
    }

    fun trackWishlistPropertyHeartClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName,
                            "Property Details Screen", "Property Heart"
                    )
                }
        )
    }

    fun trackWishListMapViewButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName,
                            "Wishlist Details", "Map View"
                    )
                }
        )
    }

    fun trackWishlistMapViewPage() {
        marriottAnalytics.trackState(AnalyticsEvent.State(WISHLIST_MAP_VIEW_PAGE_NAME))
    }

}
