package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

/**
 * Analytics for Points expiration or points reminder
 */
class PointsExpirationTipsAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val pageName = "Points Expiration Tooltip"
        private const val LINK_DESCRIPTION = "Tooltips Opened"
        private const val POINTS_EXPIRATION_ACTION = "Points Nudge Interaction"
    }

    override fun pageName() = pageName

    /**
     * Track the number of times tool tips appear
     */
    fun trackPointsExpirationTipsState() {
        marriottAnalytics.trackState(AnalyticsEvent.State(pageName()))
    }

    /**
     * Track eligible users receive 90 days and 30 days points expiration notification nudge
     */
    fun trackDaysOfPointsExpirationState(days: Int) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    contextData[MHR + "numberofdaysbeforepointsexpire "] = "$days"
                }
        )
    }

    /**
     * Track eligible users click on the points expiration tooltip
     */
    fun trackPointsExpirationTipsAction() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "$POINTS_EXPIRATION_ACTION - $LINK_DESCRIPTION").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_EXPIRATION_NUDGE, LINK_DESCRIPTION)
                }
        )
    }
}
