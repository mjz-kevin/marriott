package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.look_up_member_number.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.VAL_1
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

class LookUpMemberNumberAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val LOOKUP_MEMBER_NUMBER_CLICK = "LookupMemberNumberClick"
        private const val VISIT_HELP_CLICK = "VisitHelpClick"
        private const val VISIT_HELP = "Visit Help Center"
        private const val API_ERROR = "APIError"
        private const val API_SUCCESS = "APISuccess"
    }

    override fun pageName(): String = "Sign in|Need Help|Look Up Member Number"

    /**
     * This method tracks when the user open this page
     */
    fun trackLookUpMemberNumberState() {
        marriottAnalytics.trackState(AnalyticsEvent.State(pageName()))
    }

    /**
     * This method tracks when the user clicks the submit button
     */
    fun trackLookUpMemberNumberClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), LOOKUP_MEMBER_NUMBER_CLICK).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_HEADER, "Submit")
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = VAL_1
                }
        )
    }

    /**
     * This method tracks based on API call success
     */
    fun trackLookUpMemberNumberSuccess() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), API_SUCCESS).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_HEADER, "Submit")
                    contextData[MHR + "success"] = VAL_1
                }
        )
    }

    /**
     * This method tracks based on error message shown when the Api returned the error message
     */
    fun trackLookUpMemberNumberApiError(error: String?) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), API_ERROR).apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_HEADER, "Submit")
                    contextData[MarriottAnalyticsConstants.Common.Key.ERROR_DETAILS] = error.orEmpty()
                    contextData[MHR + "errors"] = VAL_1
                }
        )
    }

    /**
     * This method tracks based on when the user click the Visit Help Center button
     */
    fun trackVisitHelpClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "$VISIT_HELP_CLICK|$VISIT_HELP").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_HEADER, VISIT_HELP)
                    contextData[MarriottAnalyticsConstants.Common.Key.LINK_CLICKS] = VAL_1
                }
        )
    }
}
