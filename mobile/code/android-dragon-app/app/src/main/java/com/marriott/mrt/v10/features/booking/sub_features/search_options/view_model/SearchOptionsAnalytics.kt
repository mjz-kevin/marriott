package com.marriott.mrt.v10.features.booking.sub_features.search_options.view_model

import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import javax.inject.Inject

class SearchOptionsAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    override fun pageName(): String = "Booking Path|Modify Search Selection"

    fun trackBackButtonClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "CancelClick").apply {
                    uri(Value.LOC_HEADER, "Cancel")
                }
        )
    }

    fun trackLocationFieldClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "LocationClick").apply {
                    uri(Value.LOC_BODY, "Location")
                    modal("Location Modal")
                }
        )
    }

    fun trackDateFieldClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "DatesClick").apply {
                    uri(Value.LOC_BODY, "Calendar")
                    modal("Calendar Modal")
                }
        )
    }

    fun trackRoomGuestsClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "RoomAndGuestClick").apply {
                    uri(Value.LOC_BODY, "Room and Guest Selection")
                    modal("Room and Guest Selection Modal")
                }
        )
    }

    fun trackSpecialRatesClick() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "RateSelectionClick").apply {
                    uri(Value.LOC_BODY, "Rate Selection")
                    modal("Rate Selection Modal")
                }
        )
    }

    fun trackApplyClick(enable: Boolean) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "FindHotelsButtonClick").apply {
                    uri(Value.LOC_FOOTER, "Find Hotel")
                    toggleFinalState()
                    bookWithPoints(enable)
                }
        )
    }

    fun trackBookWithPointsToggle() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "EnablePointsTapped").apply {
                    toggleType("Book with Points")
                    singleTrackKeyForPage = "${pageName}_EnablePointsTapped"
                }
        )
    }

    fun trackFindHotelsButton(bookWithPoints: Boolean) {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(pageName(), "FindHotelsButtonClick").apply {
                    uri(Value.LOC_FOOTER, "Find Hotel")
                    toggleFinalState()
                    contextData[MHR + "bookWithPoints"] =
                            if (bookWithPoints) {
                                Value.ENABLE
                            } else {
                                Value.DISABLE
                            }
                }
        )
    }
}
