package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class ActivateCustomerAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Activate Account|2"

    fun trackActivateAccountClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "ActivateAccountPage2Click").apply {
                    contextData[MarriottAnalyticsConstants.MHR + "rewardsAccountActivation"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }
}
