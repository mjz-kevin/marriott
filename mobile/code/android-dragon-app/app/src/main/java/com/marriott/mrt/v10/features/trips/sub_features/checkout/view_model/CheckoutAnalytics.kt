package com.marriott.mrt.v10.features.trips.sub_features.checkout.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class CheckoutAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Active Stay|Check Out"

    override fun trackPageView(pageName: String) {
        //overriding to do nothing since we're tracking page view manually on this page
    }

    fun trackBackButtonClick() {
        marriottAnalytics.trackAction(AnalyticsEvent.ActionBackButton(pageName()))
    }

    fun trackCurrencyClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "CurrencyClick").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Currency")
                }
        )
    }

    fun trackState() {
        marriottAnalytics.trackState(AnalyticsEvent.State(pageName()))
    }

    fun trackStateConfirmationPage(
            currencyType: String?,
            isOTAReservation: Boolean,
            agentId: String,
            creatorId: String
    ) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName() + "|Confirmation").apply {
                    contextData[MarriottAnalyticsConstants.MHR + "currencytype"] = currencyType ?: "LOC"
                    if (isOTAReservation) {
                        contextData[MarriottAnalyticsConstants.MHR + "ota_flag"] = "Y"
                        contextData[MarriottAnalyticsConstants.MHR + "ota_res_details"] = "$agentId|$creatorId"
                    } else {
                        contextData[MarriottAnalyticsConstants.MHR + "ota_flag"] = "N"
                    }
                }
        )
    }
}
