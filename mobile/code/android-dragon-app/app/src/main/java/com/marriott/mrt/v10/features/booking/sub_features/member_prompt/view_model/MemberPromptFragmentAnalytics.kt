package com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class MemberPromptFragmentAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Booking Path"

    // To track displaying of Member Prompt dialog
    fun trackMemberPromptState(pageName: String) {
        val pageNameString = pageName().plus("|").plus(pageName)
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageNameString).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "One Click Join Modal"
                }
        )
    }

    // Track on join click in Member Prompt dialog
    fun trackMemberPromptJoinClick(pageName: String) {
        val pageNameString = pageName().plus("|").plus(pageName)
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageNameString, "").apply {
                    uri("One Click Join Modal", "Join")
                }
        )
    }

    // Track on Sign In click in Member Prompt dialog
    fun trackMemberPromptSignInClick(pageName: String) {
        val pageNameString = pageName().plus("|").plus(pageName)
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageNameString, "").apply {
                    uri("One Click Join Modal", "Sign In")
                }
        )
    }

    // Track on Cancel click in Member Prompt dialog
    fun trackMemberPromptCancelClick(pageName: String) {
        val pageNameString = pageName().plus("|").plus(pageName)
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageNameString, "").apply {
                    uri("One Click Join Modal", "Close")
                }
        )
    }

}
