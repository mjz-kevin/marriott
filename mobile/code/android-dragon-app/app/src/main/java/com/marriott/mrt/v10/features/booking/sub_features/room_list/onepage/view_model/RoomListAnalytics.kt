package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.LINK_CLICK
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_BODY
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import java.util.Calendar
import javax.inject.Inject

class RoomListAnalytics @Inject constructor(
    marriottAnalytics: MarriottAnalytics,
    private val dateResolver: MRTDateResolver
) : BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val ROOM_LIST = "Booking Path|Room and Rate List"
    }

    private val dateFormater by lazy {
        dateResolver.getDateFormatter(R.string.MONTH_DATE_YEAR)
    }

    private var hasTrackedIncludeTaxesAndFeesClick = false

    override fun pageName(): String = ROOM_LIST

    fun trackState(marshaCode: String?, booking: BookingModel) {
        marriottAnalytics.trackState(
            AnalyticsEvent.State(ROOM_LIST).apply {
                val bookingDate = Calendar.getInstance()
                val startDate: Calendar = Calendar.getInstance().apply {
                    timeInMillis = booking.search.startDate.getOrDefault()
                }
                val endDate = Calendar.getInstance().apply {
                    timeInMillis = booking.search.endDate.getOrDefault()
                }

                productsWithROOM(marshaCode.getOrDefault())
                contextData[MHR + "channel"] = "Booking Path"
                contextData[MHR + "clusterCode"] = booking.search.getRateCodes().joinToString(separator = ",")
                contextData[MHR + "search.checkinDate"] = dateFormater.formatMs(booking.search.startDate)
                contextData[MHR + "search.checkOutDate"] = dateFormater.formatMs(booking.search.endDate)
                contextData[MHR + "advancePurchaseWindow"] =
                    (bookingDate.calculateNumberOfNights(startDate, defaultNights = 0)).toString()
                contextData[MHR + "bookingLengthOfStay "] = startDate.calculateNumberOfNights(endDate).toString()
                booking.search.fusionSearchId?.let {
                    contextData[MHR + "search.fusionSearchId"] = it
                }
            }
        )
    }

    fun trackFilterClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                uri(LOC_BODY, "Filter Menu Opened")
            }
        )
    }

    fun trackPicClick() {
        trackAction("Enter Room Gallery")
    }

    fun trackRoomDetailClick() {
        trackAction("View Room Details")
    }

    fun trackRateDetailClick() {
        trackAction("View Rate Details")
    }

    fun trackExpandRateList(wasExpanded: Boolean) {
        val linkDescription = if (wasExpanded) "Collapse Rate List" else "Expand Rate List"
        trackAction(linkDescription)
    }

    fun trackRateSectionExpanded() {
        trackAction("Expand More Rates")
    }

    fun trackRateSelected() {
        trackAction("Book")
    }

    fun trackBackToTop() {
        trackAction("Back to Top")
    }

    fun trackHotelDetailsClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                uri(LOC_BODY, "Hotel Details Viewed")
            }
        )
    }

    fun trackCalendarClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                uri(LOC_BODY, "Date Selector Opened")
            }
        )
    }

    fun trackPointsClick(isPointsChecked: Boolean) {
        val linkDescription = if (isPointsChecked) "Use Points Checked" else "Use Points Unchecked"
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                uri(LOC_BODY, linkDescription)
            }
        )
    }

    private fun trackAction(linkDescription: String) {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                uri(LOC_BODY, linkDescription)
            }
        )
    }

    /**
     * Only fire once (even if user taps multiple times)
     */
    fun trackIncludeTaxesAndFeesClick() {
        if (hasTrackedIncludeTaxesAndFeesClick) return
        hasTrackedIncludeTaxesAndFeesClick = true
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                toggleType("Taxes and Fees")
            }
        )
    }

    /**
     * Report the final status of 'Include Taxes & Fees 包含税费' before leaving RLM
     */
    fun trackIncludeTaxesAndFeesState(isChecked: Boolean) {
        val toggleState = if (isChecked) Value.ENABLE else Value.DISABLE
        marriottAnalytics.trackState(
            AnalyticsEvent.State(ROOM_LIST).apply {
                contextData[MHR + "taxesAndFeesToggle"] = toggleState
                toggleFinalState()
            }
        )
    }

    fun trackStandardRatesClick(isStandardRatesChecked: Boolean) {
        val linkDescription = if (isStandardRatesChecked) "Standard Rates Checked" else "Standard Rates Unchecked"
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                uri(LOC_BODY, linkDescription)
            }
        )
    }

    fun trackSelectRoomClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                uri(LOC_BODY, "Select Room Rates")
            }
        )
    }

    fun trackSpecialRatesClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                uri(LOC_BODY, "Special Rates Input Opened")
            }
        )
    }

    fun trackRoomsAndGuestClick() {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                uri(LOC_BODY, "Rooms and Guest Menu Opened")
            }
        )
    }

    fun trackCustomBrandsHeaderButtonClick(brand: String) {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action(ROOM_LIST, LINK_CLICK).apply {
                uri(LOC_BODY, "RLM $brand Banner:Know Before You Book")
            }
        )
    }

    fun trackFilterApply(appliedFilters: String?) {
        marriottAnalytics.trackAction(
            AnalyticsEvent.Action("$ROOM_LIST|Filters Menu", "Filters Applied").apply {
                uri(LOC_BODY, "Filters Applied")
                contextData[MHR + "roomfiltersapplied"] = appliedFilters.orEmpty()
            }
        )
    }
}
