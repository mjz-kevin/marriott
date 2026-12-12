package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class AccountActivityAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Rewards Summary|Account Activity"

    fun trackStayAgainClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "StayAgainClick").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Stay Again Button")
                }
        )
    }

    fun trackOpenMonthlyDropDown(selectedOption: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "MonthlyBalancesModalView").apply {
                    contextData[MarriottAnalyticsConstants.MHR + "modalName:Account Activity"] = selectedOption
                    contextData[MarriottAnalyticsConstants.MHR + "modalView"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackOpenTypeDropDown(typeValue: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "TypesModalView").apply {
                    contextData[MarriottAnalyticsConstants.MHR + "modalName:Account Activity:Types"] = typeValue
                    contextData[MarriottAnalyticsConstants.MHR + "modalView"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackMissingStayOrBillClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "Missing Stay/Bill Tooltip").apply {
                    uri(pageName(), "Missing Stay / Bill Tooltip")
                }
        )
    }

}
