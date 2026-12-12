package com.marriott.mrt.v10.features.discovery.loyalty.view_model

import com.marriott.mrt.v10.features.discovery.loyalty.model.MerchandiseTrackingBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageTrackingBlock
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeHandler

sealed class DiscoverLoyaltyIntent {
    data class NavigateToWeb(val url: String = "", val title: String = "") : DiscoverLoyaltyIntent()
    data class OnMerchandisingClick(
        val tracking: MerchandiseTrackingBlock?,
        val subTabPageName: String?,
        val position: Int,
        val url: String = "",
        val title: String = "",
    ) : DiscoverLoyaltyIntent()

    data class OnMerchandisingImpression(
        val tracking: MerchandiseTrackingBlock?,
        val subTabPageName: String?,
        val position: Int,
    ) : DiscoverLoyaltyIntent()

    data class OnPageView(val tracking: PageTrackingBlock?) : DiscoverLoyaltyIntent()
    data class LoadProperty(val subSectionId: String, val propertyCodes: List<String>) : DiscoverLoyaltyIntent()
    data class ScrollMoved(val scrollMoved: Boolean) : DiscoverLoyaltyIntent()
    data class OnJsBridgeHandlerCreated(val jsBridgeHandler: JsBridgeHandler) : DiscoverLoyaltyIntent()
}
