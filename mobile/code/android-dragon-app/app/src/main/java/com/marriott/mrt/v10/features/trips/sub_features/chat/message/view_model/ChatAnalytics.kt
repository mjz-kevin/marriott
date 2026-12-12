package com.marriott.mrt.v10.features.trips.sub_features.chat.message.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

/**
 * Analytics for the Chat Message work.
 */
class ChatAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName() = "Active Stay|Chat"

    fun trackChatStarted() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    contextData[MarriottAnalyticsConstants.MHR + "servicerequest.chatinitiated"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }
}
