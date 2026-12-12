package com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class LifetimeStatusAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {
    override fun pageName() = "Rewards Summary|Lifetime Rewards Detail"
    fun trackDoneButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "DoneButtonClick").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_FOOTER, "Done")
                }
        )
    }
}
