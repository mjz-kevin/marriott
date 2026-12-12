package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants
import javax.inject.Inject

enum class DiningActions(val key: String, val linkDescription: String? = null) {
    CALL_RESTAURANT(key = "CallRestaurantClick", linkDescription = "Call Restaurant"),
    VISIT_WEBSITE(key = "VisitWebsiteClick", linkDescription = "Visit Website"),
    MAKE_RESERVATION(key = "MakeAReservationClick", linkDescription = "Make a Reservation"),
    SHARE_RESTAURANT(key = "ShareRestaurantClick", linkDescription = "Share Restaurant")
}

/**
 * Analytics class for Hotel Dining List and Dining Details screen.
 */
class HotelDiningAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    private var currentPageName: String? = null
    override fun pageName(): String = currentPageName ?: "Hotel Dining"

    override fun trackPageView(pageName: String) {
        //overriding to do nothing since we're tracking page view manually on this page
    }

    /**
     * Records the PageView from Dining List screen
     */
    fun trackStateDiningList(originPageName: String?) {
        this.currentPageName = "${originPageName ?: "Hotel Info"}|Dining List"
        marriottAnalytics.trackState(AnalyticsEvent.State(pageName()))
    }

    /**
     * Records the PageView from DiningDetails screen
     */
    fun trackStateDiningDetails(originPageName: String?) {
        this.currentPageName = "${originPageName ?: "Hotel Info"}|Dining Details"
        marriottAnalytics.trackState(AnalyticsEvent.State(pageName()))
    }

    /**
     * Records the Dining Actions from Dining List and Dining Details screen.
     */
    fun trackDiningAction(action: DiningActions) {
        val actionEvent = AnalyticsEvent.Action(pageName(), action.key)
        action.linkDescription?.let { description ->
            actionEvent.uri(MarriottAnalyticsConstants.Common.Value.LOC_BODY, description)
        }
        marriottAnalytics.trackAction(actionEvent)
    }
}
