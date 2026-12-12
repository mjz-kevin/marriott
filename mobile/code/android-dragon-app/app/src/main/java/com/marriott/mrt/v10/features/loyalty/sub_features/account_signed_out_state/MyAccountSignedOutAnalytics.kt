package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state

import com.marriott.mrt.core.extensions.removeWhitespace
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import javax.inject.Inject

class MyAccountSignedOutAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Account|SignoutState"

    /**
     * Analytics to track join click
     */
    fun trackJoinClicked() {
        trackAction("Join")
    }

    fun trackLoginClicked() {
        trackAction("Login")
    }

    fun trackBenefitClicked() {
        trackAction("Benefit CTA")
    }

    fun trackAccountActivityClicked() {
        trackAction("Account Activity CTA")
    }

    fun trackMyRewardsClicked() {
        trackAction("My Rewards CTA")
    }

    fun trackTripsClicked() {
        trackAction("Trips CTA")
    }

    fun trackWishlistClicked() {
        trackAction("Wishlist CTA")
    }

    fun trackCustomerSupportClicked() {
        trackAction("Customer Support CTA")
    }

    private fun trackAction(action: String) {
        marriottAnalytics.trackAction(
            actionEvent = AnalyticsEvent.Action(pageName(), action).apply {
                contextData[Key.URI] = "$pageName|${action.removeWhitespace()}"
                contextData[Key.LINK_CLICKS] = Value.VAL_1
            },
        )
    }
}
