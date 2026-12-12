package com.marriott.mrt.v10.features.discovery.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import javax.inject.Inject
import kotlin.collections.set

class DiscoverAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName() = "Discover"

    fun trackSignInClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(pageName(), "Login CTA Click").apply {
                contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName| SignInToast| Login CTA"
                contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = Value.VAL_1
            }
        )
    }

    fun trackJoinClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(pageName(), "Join CTA Click").apply {
                contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName| SignInToast| Join CTA"
                contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = Value.VAL_1
            }
        )
    }
}