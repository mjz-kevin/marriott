package com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.LINK_CLICK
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
        private const val ROOM_LIST = "Booking Path|Room List"
    }

    private val dateFormater by lazy {
        dateResolver.getDateFormatter(R.string.MONTH_DATE_YEAR)
    }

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
                    contextData[MHR + "advancePurchaseWindow"] = (bookingDate.calculateNumberOfNights(startDate, defaultNights = 0)).toString()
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
