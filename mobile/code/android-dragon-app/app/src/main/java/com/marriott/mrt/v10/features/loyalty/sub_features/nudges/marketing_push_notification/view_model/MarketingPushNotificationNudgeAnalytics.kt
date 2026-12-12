package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.marketing_push_notification.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.LINK_CLICK
import javax.inject.Inject

class MarketingPushNotificationNudgeAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {
    override fun pageName(): String = "Push Notification Marketing Nudge Screen"

    /**
     * For capturing the push consent when user clicks on allow notification from nudge dialog
     */
    fun trackPushConsentNotificationAllowClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), LINK_CLICK).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Enable Notifications")
                }
        )
    }

    /**
     * To track analytics for skip when user click on "X"
     */
    fun trackSkipState() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), LINK_CLICK).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Skip")
                }
        )
    }

}
