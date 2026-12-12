package com.marriott.mrt.v10.features.trips.sub_features.home.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

private const val TRIPS_PAGE_PREFIX = "Active Stay"
private const val SHARE_ACTION_PREFIX = "Share"
private const val PAST_TRIPS_PAGE_NAME = "Past Stays"

enum class TripsPageName(val key: String) {
    MY_RESERVATION(key = "My Reservations"),
    CURRENT_TRIP(key = "$TRIPS_PAGE_PREFIX|Current"),
    PAST_TRIP(key = "$TRIPS_PAGE_PREFIX|$PAST_TRIPS_PAGE_NAME"),
    CANCELLED_TRIP(key = "$TRIPS_PAGE_PREFIX|Cancelled"),
    PAST_TRIP_MISSING_STAY(key = "$TRIPS_PAGE_PREFIX|$PAST_TRIPS_PAGE_NAME|Find a Missing Stay")
}

enum class TripsActions(val key: String, val linkDescription: String? = null) {
    SHARE_CURRENT(key = "$SHARE_ACTION_PREFIX|CurrentTripsTab"),
    SHARE_PAST(key = "$SHARE_ACTION_PREFIX|PastTripsTab"),
    SIGN_IN(key = "SignInClick", linkDescription = "Sign In"),
    JOIN_MARRIOTT(key = "JoinMarriottClick", linkDescription = "Join Marriott Bonvoy"),
    FIND_YOUR_RESERVATION(key = "FindYouReservationClick", linkDescription = "Find Your Reservation"),
    FIND_MISSING_STAY(key = "FindMissingStay", linkDescription = "Find Missing Stay"),
    TRIP_UPDATES(key = "TripUpdatesClick", linkDescription = "View Trip Updates")
}

class TripsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String? = null // more than one page(tab) for trips

    fun trackTripsPageView(pageName: TripsPageName) = trackPageView(pageName.key)

    fun trackTripsAction(pageName: TripsPageName, action: TripsActions) {
        val actionEvent = AnalyticsEvent.Action(pageName.key, action.key)
        action.linkDescription?.let { description ->
            actionEvent.uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, description)
        }
        marriottAnalytics.trackAction(actionEvent)
    }

}
