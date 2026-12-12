package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.LINK_CLICK
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_BODY
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_MODAL
import javax.inject.Inject

enum class ProtectYourAccountState(
        val pageName: String,
        val loc: String
) {
    MFA_NUDGE(
            pageName = "MFA Nudge",
            loc = LOC_MODAL
    ),
    MFA_ONBOARDING_SCREEN(
            pageName = "MFA Onboarding Screen",
            loc = LOC_BODY
    )
}

class ProtectYourAccountAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    private lateinit var state: ProtectYourAccountState
    fun setState(state: ProtectYourAccountState) {
        this.state = state
    }

    override fun pageName(): String = state.pageName

    fun trackSkipClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(state.pageName, LINK_CLICK).apply {
                    uri(
                            loc = state.loc,
                            linkDescription = "SkipMFA:MFA Skip"
                    )
                }
        )
    }

    fun trackEnableClicked() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(state.pageName, LINK_CLICK).apply {
                    uri(
                            loc = state.loc,
                            linkDescription = "Enable Opt-In CTA:MFA Opt-in"
                    )
                }
        )
    }
}
