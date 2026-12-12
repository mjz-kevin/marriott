package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class CommunicationPreferencesAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) :
        BaseAnalytics(marriottAnalytics) {
    companion object {
        private const val PREVENT_NOTIFICATION_OPT_OUT = "Prevent Notification Opt-Out"
        private const val PAGE_NAME = "Settings|Communication Preferences"
        private const val PAGE_NAME_FOR_NOTIFICATION = "Communication Preferences"
        private const val OK_LINK_DESCRIPTION = "OK"
        private const val CANCEL_LINK_DESCRIPTION = "Cancel"
    }

    override fun pageName() = PAGE_NAME

    /**
     * This function is responsible to track the Stay Push Notification Toggle
     */
    fun trackStayPushNotificationToggle() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        PAGE_NAME_FOR_NOTIFICATION,
                    MarriottAnalyticsConstants.Common.Key.LINK_CLICK
                ).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Enable Transactional Notifications")
                }
        )
    }

    /**
     * This function is responsible to track Marketing Push Notification Toggle
     */
    fun trackMarketingPushNotificationToggle() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        PAGE_NAME_FOR_NOTIFICATION,
                    MarriottAnalyticsConstants.Common.Key.LINK_CLICK
                ).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Enable Marketing Notifications")
                }
        )
    }

    /**
     * This function is responsible to track Prevent Notification Opt-Out dialog OK/CANCEL click
     */
    fun trackPreventNotificationOptOut(isOptOut: Boolean) {
        val linkDescription = if (isOptOut) {
            OK_LINK_DESCRIPTION
        } else {
            CANCEL_LINK_DESCRIPTION
        }
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(PREVENT_NOTIFICATION_OPT_OUT, PREVENT_NOTIFICATION_OPT_OUT).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_SYSTEM_MODAL, linkDescription)
                }
        )
    }
}
