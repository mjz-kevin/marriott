package com.marriott.mrt.v10.features.loyalty.account_hub.earn_summary.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class EarnSummaryAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(
            marriottAnalytics
    ) {

    override fun pageName(): String = "EarningsSummary"

    companion object {
        private const val EARN_SUMMARY_SHOP_ACTION_NAME = "EarningsSummaryShopPlacement"
    }

    fun trackEarnSummaryShopClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName = pageName(),
                        action = EARN_SUMMARY_SHOP_ACTION_NAME
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                            MarriottAnalyticsConstants.Common.Value.uri(
                                    pageName = "EarningsSummaryShopPlacementClick",
                                    location = pageName(),
                                    linkDescription = "Shop Click"
                            )
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }
}
