package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.celebration.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class OnboardingPhaseOneWelcomeAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val START_YOUR_JOURNEY_CLICK_CONTEXT = "Start Your Journey"
    }

    override fun pageName(): String = "Welcome Screen - Logged In"

    fun trackSaveButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), START_YOUR_JOURNEY_CLICK_CONTEXT).apply {
                    uri(
                            MarriottAnalyticsConstants.Common.Value.LOC_BODY,
                            "$pageName:Modal:$START_YOUR_JOURNEY_CLICK_CONTEXT"
                    )
                }
        )
    }
}
