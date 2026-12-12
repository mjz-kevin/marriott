package com.marriott.mrt.v10.features.discovery.loyalty.view_model

import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.features.discovery.loyalty.model.MerchandiseTrackingBlock
import com.marriott.mrt.v10.features.discovery.loyalty.model.PageTrackingBlock
import javax.inject.Inject

class DiscoverLoyaltyAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    companion object {
        const val PAGE_NAME = "Discover Tab|Loyalty Sub-tab"
    }

    override fun pageName() = PAGE_NAME

    fun trackMerchandiseClick(
        tracking: MerchandiseTrackingBlock?,
        subTabPageName: String?,
        position: Int = 1,
    ) {
        trackCmsMerchandiseClick(
            tracking = tracking,
            pageName = getFullSubTabPageName(subTabPageName),
            position = position,
        )
    }

    fun trackMerchandiseImpression(
        tracking: MerchandiseTrackingBlock?,
        subTabPageName: String?,
        position: Int = 1,
    ) {
        trackCmsMerchandiseImpression(
            tracking = tracking,
            pageName = getFullSubTabPageName(subTabPageName),
            position = position,
        )
    }

    fun trackPageView(tracking: PageTrackingBlock?) {
        tracking ?: return

        trackPageView(getFullSubTabPageName(tracking.pageName))
    }

    private fun getFullSubTabPageName(subTabPageName: String?): String {
        return if (subTabPageName.isNullOrEmpty()) {
            PAGE_NAME
        } else {
            "$PAGE_NAME|$subTabPageName"
        }
    }
}
