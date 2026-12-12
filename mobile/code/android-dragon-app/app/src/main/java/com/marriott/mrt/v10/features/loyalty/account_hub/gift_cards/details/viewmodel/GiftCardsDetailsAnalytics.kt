package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class GiftCardsDetailsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Gift card detail"

    fun trackRedeemButtonClicked() {
        trackClick(
            action = "use card CTA",
            uriAction = "use card CTA"
        )
    }

    fun trackLockCardClicked() {
        trackClick(
            action = "Lock CTA",
            uriAction = "lock card CTA"
        )
    }

    fun trackReportLostCardClicked() {
        trackClick(
            action = "report lost CTA click",
            uriAction = "report lost CTA"
        )
    }

    fun trackRemoveCardClicked() {
        trackClick(
            action = "remove card CTA click",
            uriAction = "remove card CTA"
        )
    }

    private fun trackClick(
        action: String,
        uriAction: String = action,
    ) {
        trackClick(
            action = action,
            uriPageName = "Gift card detail",
            uriAction = uriAction,
        )
    }
}
