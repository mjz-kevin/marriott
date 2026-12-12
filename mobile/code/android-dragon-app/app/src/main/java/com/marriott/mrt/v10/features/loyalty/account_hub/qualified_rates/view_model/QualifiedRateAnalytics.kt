package com.marriott.mrt.v10.features.loyalty.account_hub.qualified_rates.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_BODY
import javax.inject.Inject

class QualifiedRateAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {
    override fun pageName(): String = "Verified Special Rates"

    fun trackManageRateClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(pageName(), "ManageVerifiedRateClick").apply {
                uri(loc = LOC_BODY, linkDescription = "Manage Verified Rate")
            }
        )
    }
}
