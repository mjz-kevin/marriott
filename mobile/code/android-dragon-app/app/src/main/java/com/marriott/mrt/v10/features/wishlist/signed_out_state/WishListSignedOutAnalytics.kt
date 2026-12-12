package com.marriott.mrt.v10.features.wishlist.signed_out_state

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class WishListSignedOutAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseAnalytics(
        marriottAnalytics
) {

    companion object {
        private const val WISHLIST_SIGNED_OUT_PAGE_NAME = "WishlistsSignedOut"
    }

    override fun pageName(): String = WISHLIST_SIGNED_OUT_PAGE_NAME

    /**
     * Analytics to track join click
     */
    fun trackWishlistSignedOutStateJoinClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Create an Account")
                }
        )
    }

    fun trackWishlistSignedOutStateSignInClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action("Wishlists", "SignInClick").apply {
                uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Sign In")
            }
        )
    }

}
