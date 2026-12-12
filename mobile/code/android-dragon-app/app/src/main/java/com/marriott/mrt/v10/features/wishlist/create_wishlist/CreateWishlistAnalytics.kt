package com.marriott.mrt.v10.features.wishlist.create_wishlist

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.features.wishlist.common.BaseWishListAnalytics
import com.marriott.mrt.v10.features.wishlist.common.WishListAnalyticsUtils
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
open class CreateWishlistAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseWishListAnalytics(marriottAnalytics = marriottAnalytics) {

    companion object {
        private const val CREATE_WISHLIST_PAGE = "CreateWishlist"
    }

    override var trackingPageName = CREATE_WISHLIST_PAGE

    /**
     * Track event for Create Wish List Button
     */
    fun trackCreateWishListClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName,
                            "Save To Modal", "Create New Wishlist"
                    )
                }
        )
    }

    /**
     * Track event for Save Button
     */
    fun trackSaveWishlistClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName,
                            "Create Wishlist Modal", "New Wishlist Saved"
                    )
                }
        )
    }

    /**
     * User adds a property to a Wishlist in the Save To Modal
     */
    fun trackAddPropertyToWishlistSaveToModal() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName,
                            "Wishlist Save To Modal", "Property Added to Wishlist"
                    )
                }
        )
    }

    /**
     * User removed a property from a Wishlist in the Save To Modal
     */
    fun trackRemovePropertyFromWishlistSaveToModal() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName,
                            "Wishlist Save To Modal", "Property Removed from Wishlist"
                    )
                }
        )
    }

    /**
     * Send event for change button edit/ editing property already in wishlist and selected again.
     */
    fun trackEditWishlist() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName = trackingPageName, "Editing Wishlist").apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = "Edit Wishlist"
                }
        )
    }

    /**
     * Rename Wishlist Save Button click event
     */
    fun trackRenameSavedWishlist() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        trackingPageName,
                        MarriottAnalyticsConstants.Common.Key.WISHLIST_LINK_CLICK
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName,
                            "Rename Wishlist Modal", "Wishlist Renamed"
                    )
                }
        )
    }

    /**
     * Track event for Too Many Wishlists
     */
    fun trackTooManyWishlists() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(trackingPageName, MarriottAnalyticsConstants.Common.Key.TOAST_MESSAGE).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.WISHLIST_MESSAGE] = WishListAnalyticsUtils.message(
                            loc = MOBILE_APP_WISHLIST, result = "Too Many Wishlists", type = WISHLIST_ACTION_TYPE_NA, reason = "Maximum Number of Wishlists Created"
                    )
                }
        )
    }

    /**
     * Track if wishlist is full
     */
    fun trackWishlistIsFull() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(trackingPageName, MarriottAnalyticsConstants.Common.Key.TOAST_MESSAGE).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.WISHLIST_MESSAGE] = WishListAnalyticsUtils.message(
                            loc = MOBILE_APP_WISHLIST, result = "Wishlist is Full", type = WISHLIST_ACTION_TYPE_NA, reason = "Wishlist is Full"
                    )
                }
        )
    }

    /**
     * Track if wishlist name has Invalid Chars message
     */
    fun trackWishlistInvalidChars() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(trackingPageName, MarriottAnalyticsConstants.Common.Key.TOAST_MESSAGE).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.WISHLIST_MESSAGE] = WishListAnalyticsUtils.message(
                            loc = MOBILE_APP_WISHLIST, result = "Invalid Characters", type = WISHLIST_ACTION_TYPE_NA, reason = "Invalid Characters"
                    )
                }
        )
    }

    /**
     * Track if character limits exceed for wishlist name
     */
    fun trackWishlistNameLimitExceed() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(trackingPageName, MarriottAnalyticsConstants.Common.Key.TOAST_MESSAGE).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.WISHLIST_MESSAGE] = WishListAnalyticsUtils.message(
                            loc = MOBILE_APP_WISHLIST, result = "Character Limits Exceeded", type = WISHLIST_ACTION_TYPE_NA, reason = "Character Limits Exceeded"
                    )
                }
        )
    }

}
