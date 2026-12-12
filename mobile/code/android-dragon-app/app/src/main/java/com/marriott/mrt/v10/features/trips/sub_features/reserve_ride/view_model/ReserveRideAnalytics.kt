package com.marriott.mrt.v10.features.trips.sub_features.reserve_ride.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import javax.inject.Inject

/**
 * Analytics for the Reserve Ride Bottom Sheet
 */
class ReserveRideAnalytics @Inject constructor(
        marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {
    override fun pageName(): String = "Active Stay|UberReserveSheet"

    /**
     * Track that the reserve ride button was clicked by the user
     */
    fun trackReserveRideButtonClicked() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(
                pageName = pageName(),
                action = "ReserveUberRideClick"
            ).apply {
            uri(loc = "UberReserveSheet", linkDescription = "Reserve Ride CTA")
        }
        )
    }

    /**
     * Track that the link account button was clicked by the user
     */
    fun trackLinkAccountClicked() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(
                pageName = pageName(),
                action = "LinkAccountClick"
            ).apply {
            uri(loc = "UberReserveSheet", linkDescription = "Link Account CTA")
        }
        )
    }
}
