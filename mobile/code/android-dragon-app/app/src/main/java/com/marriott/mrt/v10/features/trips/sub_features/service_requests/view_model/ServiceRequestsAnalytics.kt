package com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class ServiceRequestsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Active Stay|Service Requests"

    fun trackCallFrontDeskClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Call Front Desk")
                }
        )
    }
}
