package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

/**
 * Analytics for Points expiration or points reminder
 */
class PointsExpirationNotificationAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val pageName = "Points Expiration Notification"
        private const val LINK_DESCRIPTION = "Book Now Button"
        private const val POINTS_EXPIRATION_ACTION = "Points Nudge Interaction - Book Now"
    }

    override fun pageName() = pageName

    /**
     * Track the eligible users click on the "Book Now" in the notification nudge
     */
    fun trackPointsExpirationNotificationAction() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), POINTS_EXPIRATION_ACTION).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_EXPIRATION_NUDGE, LINK_DESCRIPTION)
                }
        )
    }
}
