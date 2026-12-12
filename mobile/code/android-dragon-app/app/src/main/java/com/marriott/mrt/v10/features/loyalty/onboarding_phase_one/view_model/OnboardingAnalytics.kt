package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import javax.inject.Inject

class OnboardingAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
    BaseAnalytics(marriottAnalytics) {

    override fun pageName() = "Onboarding|LandingVideo"

    fun trackSignInClicked() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(pageName(), "Login").apply {
                contextData[Key.URI] = "Onboarding|Landing|Login"
                contextData[Key.LINK_CLICKS] = Value.VAL_1
            }
        )
    }

    fun trackJoinClicked() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(pageName(), "Join").apply {
                contextData[Key.URI] = "Onboarding|Landing|Join"
                contextData[Key.LINK_CLICKS] = Value.VAL_1
            }
        )
    }

    fun trackContinueAsGuestClicked() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(pageName(), "Continue as Guest").apply {
                contextData[Key.URI] = "Onboarding|Landing|ContinueAsGuest"
                contextData[Key.LINK_CLICKS] = Value.VAL_1
            }
        )
    }
}
