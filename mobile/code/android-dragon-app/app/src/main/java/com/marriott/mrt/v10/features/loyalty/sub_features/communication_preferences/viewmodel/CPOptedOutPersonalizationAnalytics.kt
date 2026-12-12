package com.marriott.mrt.v10.features.loyalty.sub_features.communication_preferences.viewmodel

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class CPOptedOutPersonalizationAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) :
        BaseAnalytics(marriottAnalytics) {
    override fun pageName() = "Personalized Stays Modal"

    /**
     * This function is responsible to track for saving preferences(GPC8) of personalized stays
     */
    fun trackSaveButtonClickForGPC8Preferences() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action("allowNotificationmodalLoad", "").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "allow_notifications_modal ")
                }
        )
    }

    /**
     * This function is responsible to track for saving preferences(GPC9) of personalized stays
     */
    fun trackSaveButtonClickForGPC9Preferences() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action("allowNotificationmodalClick", "").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "allow_notifications_modal ")
                }
        )
    }
}
