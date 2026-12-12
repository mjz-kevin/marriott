package com.marriott.mrt.v10.features.booking.common

import com.marriott.mrt.MainApplication
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

/***
 * This class is used to track First Copy API Success and Failure events for Great Landing.
 */
class FirstCopyAnalytics @Inject constructor() {

    fun trackFirstCopyAPISuccess(pageName: String) {
        val marriottAnalytics = MainApplication.getInstance().marriottAnalytics
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName, "APISuccessAction").apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] =
                            MarriottAnalyticsConstants.Common.Value.uri(
                                    pageName,
                                    "China Landing API", "Success"
                            )
                    contextData[MarriottAnalyticsConstants.MHR + "greatlandingsuccess"] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )
    }

    fun trackFirstCopyAPIError(pageName: String, url: String, errorCode: String, message: String) {
        TLogger.d("AdobeTrackAPIError", "FirstCopyAnalytics: $pageName, $url, $errorCode, $message")
        /*
        TODO - Temporarily disabling Adobe APIError tracking due to call volume issue.
             Will be investigated further as part of APP-41500.

        val marriottAnalytics = MainApplication.getInstance().marriottAnalytics
        marriottAnalytics.trackAction(
                AnalyticsEvent.ActionApiError(
                        pageName = pageName,
                        action = "APIErrorAction",
                        system = url,
                        errorCode = errorCode,
                        message = message
                ).apply {
                    contextData[MarriottAnalyticsConstants.Common.Key.URI] = MarriottAnalyticsConstants.Common.Value.uri(
                            pageName,
                            "China Landing API", "Failure"
                    )
                    contextData[MarriottAnalyticsConstants.MHR + "greatlandingerror"] =
                            MarriottAnalyticsConstants.Common.Value.VAL_1
                }
        )*/
    }
}
