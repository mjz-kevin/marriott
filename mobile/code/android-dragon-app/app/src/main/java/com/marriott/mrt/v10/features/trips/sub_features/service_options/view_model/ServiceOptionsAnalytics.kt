package com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

class ServiceOptionsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName() = "Active Stay|Service Requests|"

    override fun trackPageView(pageName: String) {
        //overriding to do nothing since we're tracking page view manually on this page
    }

    fun trackState(categoryDescription: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName() + categoryDescription).apply {
                    contextData[MarriottAnalyticsConstants.MHR + "servicerequest.category"] = categoryDescription
                }
        )
    }

    fun trackSubmitServiceRequestAction(categoryDescription: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName() + categoryDescription, "").apply {
                    contextData[MarriottAnalyticsConstants.MHR + "servicerequest.category"] = categoryDescription
                    contextData[MarriottAnalyticsConstants.MHR + ".servicerequest.servicerequestsubmitted"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackAPIError(error: String?, categoryDescription: String) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(
                        pageName() + categoryDescription,
                        MarriottAnalyticsConstants.Common.Value.ACTION_API_ERROR
                ).apply {
                    errorDetails(error ?: "")
                }
        )
    }
}
