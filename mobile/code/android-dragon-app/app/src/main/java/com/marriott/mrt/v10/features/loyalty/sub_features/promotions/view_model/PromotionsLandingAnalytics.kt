package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_BODY
import javax.inject.Inject

class PromotionsLandingAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    private val expandedPageName = "Promotions & Offers"

    override fun pageName(): String = "Rewards Summary|Promotions"

    fun mbopWishlistActionEvent() = marriottAnalytics.trackAction(actionEvent("Wishlist MBOP"))

    fun mbopRecentlyViewedActionEvent() = marriottAnalytics.trackAction(actionEvent("Recently Viewed MBOP"))

    private fun actionEvent(linkDescription: String): AnalyticsEvent.Action =
            AnalyticsEvent.Action(pageName = expandedPageName, action = "link_click").apply {
                contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                        pageName = pageName,
                        location = LOC_BODY,
                        linkDescription = linkDescription
                )
            }

}
