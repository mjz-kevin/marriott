package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class RequestToCancelAndDeleteAccountAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) : BaseAnalytics(
        marriottAnalytics
) {

    override fun pageName(): String = "Account|Delete Account"

    fun trackDeleteAccountClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    contextData[MarriottAnalyticsConstants.MHR + "deleteaccount"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

}
