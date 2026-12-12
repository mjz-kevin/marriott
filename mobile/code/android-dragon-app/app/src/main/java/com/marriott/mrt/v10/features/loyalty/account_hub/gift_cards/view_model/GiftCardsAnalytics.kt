package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

class GiftCardsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Gift card homepage"

    fun trackAddACardIconClick() {
        trackAddACardCTA(action = "Add a card icon CTA")
    }

    fun trackAddACardButtonClick() {
        trackAddACardCTA(action = "Add a card button CTA")
    }

    fun trackPurchaseCardClick() {
        trackAddACardCTA(action = "Purchase card CTA")
    }

    private fun trackAddACardCTA(action: String) {
        trackClick(
            action = action,
            uriAction = "Add a card CTA",
        )
    }

    fun trackFaqClick() {
        trackClick(action = "FAQ CTA")
    }

    fun trackHideOrUnhideClick() {
        trackHideOrUnhideUriClick(action = "hide/unhide CTA")
    }

    fun trackCardCoverClick() {
        trackHideOrUnhideUriClick(action = "card cover click")
    }

    private fun trackHideOrUnhideUriClick(action: String) {
        trackClick(
            action = action,
            uriAction = "hide/unhide CTA",
        )
    }

    private fun trackClick(
        action: String,
        uriAction: String = action,
    ) {
        trackClick(
            action = action,
            uriPageName = "Gift card home",
            uriAction = uriAction,
        )
    }
}
