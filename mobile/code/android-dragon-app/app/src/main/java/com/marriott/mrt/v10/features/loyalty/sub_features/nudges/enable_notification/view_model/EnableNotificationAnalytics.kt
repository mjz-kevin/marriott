package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.enable_notification.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.LINK_CLICK
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_BODY
import javax.inject.Inject

class EnableNotificationAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    enum class EnableNotificationPageName(
            val pageName: String
    ) {
        ON_BOARDING_PUSH(
                pageName = "Onboarding Push Opt-In Screen"
        ),
        PUSH_NOTIFICATION_DUAL_NUDGE_SCREEN(
                pageName = "Push Notification Dual Nudge Screen"
        )
    }

    private lateinit var enableNotificationPageName: EnableNotificationPageName
    fun setPageName(state: EnableNotificationPageName) {
        this.enableNotificationPageName = state
    }

    override fun pageName(): String = enableNotificationPageName.pageName

    fun trackSkipState() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(enableNotificationPageName.pageName, LINK_CLICK).apply {
                    uri(LOC_BODY, "Skip")
                }
        )
    }

    /**
     * function to send track event for Offers Toggle Switch in Notification Prompt.
     */
    fun trackNotificationToggleClick() {
            marriottAnalytics.trackAction(
                    AnalyticsEvent.Action(enableNotificationPageName.pageName, LINK_CLICK).apply {
                        uri(
                                loc = LOC_BODY,
                                linkDescription = "Enable Marketing Toggle"
                        )
                    }
            )
    }

    /**
     * function to send track event for enable notification cta button
     */
    fun trackEnableNotificationClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(enableNotificationPageName.pageName, LINK_CLICK).apply {
                    uri(
                            loc = LOC_BODY,
                            linkDescription = "Enable Notifications"
                    )
                }
        )
    }

}
