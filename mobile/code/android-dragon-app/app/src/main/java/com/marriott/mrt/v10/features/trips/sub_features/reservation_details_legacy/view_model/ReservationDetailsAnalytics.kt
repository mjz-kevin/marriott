package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

class ReservationDetailsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "My Trips|Your Reservation"

    /**
     * Returns the appropriate page name based on whether it is from Find Reservation or From Stay Details.
     *
     * @param isFromFindReservation whether this is from Find Reservation flow.
     */
    private fun pageName(isFromFindReservation: Boolean) = if (isFromFindReservation) {
        "My Trips|Your Reservation"
    } else {
        "Active Stay|Info"
    }

    override fun trackPageView(pageName: String) {}

    fun trackState(isFromFindReservation: Boolean, isOTAReservation: Boolean, agentId: String, creatorId: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName(isFromFindReservation)).apply {
                    if (isOTAReservation) {
                        contextData[MHR + "ota_flag"] = "Y"
                        contextData[MHR + "ota_res_details"] = "$agentId|$creatorId"
                    } else {
                        contextData[MHR + "ota_flag"] = "N"
                    }
                }
        )
    }

    fun trackAddToTripsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "AddToTripsClicked").apply {
                    uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, "Add to Trips")
                }
        )
    }

    fun trackRequestNUALinkClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "Request Nightly Upgrade Award(s)")
        )
    }

    fun trackAddToTripsSuccess(isOTAReservation: Boolean, agentId: String, creatorId: String) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(pageName()).apply {
                    contextData[MHR + "resimport"] = MarriottAnalyticsConstants.Common.Value.VAL_1
                    if (isOTAReservation) {
                        contextData[MHR + "ota_flag"] = "Y"
                        contextData[MHR + "ota_res_details"] = "$agentId|$creatorId"
                    } else {
                        contextData[MHR + "ota_flag"] = "N"
                    }
                }
        )
    }
}
