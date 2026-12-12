package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_BODY
import javax.inject.Inject

class GroupReservationLandingAnalytics @Inject constructor(
    marriottAnalytics: MarriottAnalytics
) : BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Booking Path|Group Booking Landing"

    fun trackLinkClicked() {
        marriottAnalytics.trackAction(
            actionEvent = AnalyticsEvent.ActionCommonClick(
                pageName = pageName(),
                loc = LOC_BODY,
                linkDescription = "Event Custom Links",
                action = "EventCustomLinksClick",
            ),
        )
    }

    fun trackHotelClicked() {
        marriottAnalytics.trackAction(
            actionEvent = AnalyticsEvent.ActionCommonClick(
                pageName = pageName(),
                loc = LOC_BODY,
                linkDescription = "Property Card Tapped",
                action = "SERP Result Opened",
            ),
        )
    }

    fun trackRateClicked() {
        marriottAnalytics.trackAction(
            actionEvent = AnalyticsEvent.ActionCommonClick(
                pageName = pageName(),
                loc = LOC_BODY,
                linkDescription = "Search Result Selected",
                action = "ResultRateClick",
            ),
        )
    }
}
