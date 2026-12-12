package com.marriott.mrt.v10.features.loyalty.sub_features.member_card.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class MemberCardAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) :
        BaseAnalytics(marriottAnalytics) {
    override fun pageName() = "Reward Summary|Member Card"

    fun trackDoneButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "DoneButtonClick").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_FOOTER, "Done")
                }
        )
    }
}
