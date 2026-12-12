package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class NightsDetailAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {
    override fun pageName() = "Rewards Summary|Rewards Nights Detail"

    fun trackDoneButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "DoneButtonClick").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_FOOTER, "Done")
                }
        )
    }

    /**
     * Track Nights Stayed Tooltip click
     */
    fun trackNightsStayedClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "UserClickNightsStayed").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "UserClickNightsStayed")
                }
        )
    }

    /**
     * Track Bonus Nights Tooltip click
     */
    fun trackBonusNightsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "UserClicksBonusNights").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "UserClicksBonusNights")
                }
        )
    }

    /**
     * Track Prior Year Toggle click to open the dropdown
     */
    fun trackPriorYearToggleClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "UserClicksPriorYearToggle").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "UserClicksPriorYearToggle")
                }
        )
    }
}
