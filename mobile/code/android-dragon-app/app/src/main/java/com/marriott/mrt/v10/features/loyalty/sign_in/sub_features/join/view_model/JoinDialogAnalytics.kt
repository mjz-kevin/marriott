package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import io.branch.referral.util.BRANCH_STANDARD_EVENT
import javax.inject.Inject

class JoinDialogAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {
    override fun pageName(): String = "Join"

    fun trackToggleFaceID() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "EnabledFaceIDTapped").apply {
                    toggleType("Enable Face ID")
                }
        )
    }

    fun trackAPIError(error: String?) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName(),
                        MarriottAnalyticsConstants.Common.Value.ACTION_API_ERROR
                ).apply {
                    errorDetails(error ?: "")
                }
        )
    }

    /**
     * Send the event as mhr.rewardsenrollments = 1 and mhr.rewards.customerid = "customerId"
     */
    fun trackJoinButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "Join Button Click").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_FOOTER, pageName())
                    contextData[MarriottAnalyticsConstants.MHR + "rewardsEnrollments"] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackSignInButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "Login CTA").apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = "$pageName|Login CTA"
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackJoinSuccess() {
        logBranchEvent(BRANCH_STANDARD_EVENT.ADD_TO_CART)
    }

    fun trackJoinState() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName())
        )
    }

}
