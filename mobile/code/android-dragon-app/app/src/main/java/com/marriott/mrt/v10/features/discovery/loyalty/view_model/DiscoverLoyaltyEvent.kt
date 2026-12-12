package com.marriott.mrt.v10.features.discovery.loyalty.view_model

import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeHandler

sealed class DiscoverLoyaltyEvent {
    data class NavigateToWeb(val url: String = "", val title: String = "") : DiscoverLoyaltyEvent()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : DiscoverLoyaltyEvent()
    data class NavigateToOfferDetails(val offerId: String, val pageName: String) : DiscoverLoyaltyEvent()
    data class ScrollMoved(val scrollMoved: Boolean) : DiscoverLoyaltyEvent()
    data class OnJsBridgeHandlerCreated(val jsBridgeHandler: JsBridgeHandler) : DiscoverLoyaltyEvent()
}
