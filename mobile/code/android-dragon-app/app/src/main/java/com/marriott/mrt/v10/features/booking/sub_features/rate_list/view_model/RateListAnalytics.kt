package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.analytics.AnalyticsEvent
import com.marriott.mrt.v10.core.analytics.BaseAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalytics
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Key.LINK_CLICK
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.Common.Value.LOC_BODY
import com.marriott.mrt.v10.core.analytics.MarriottAnalyticsConstants.MHR
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import javax.inject.Inject

class RateListAnalytics @Inject constructor(marriottAnalytics: MarriottAnalytics) :
        BaseAnalytics(marriottAnalytics) {

    companion object {
        private const val GALLERY = "Booking Path|Rate List|Gallery"
        private const val ROOM_DETAILS = "Booking Path|Rate List|Room Details"
        private const val RATE_DETAILS = "Booking Path|Rate List|Rate Details"
        private const val RATE_LIST = "Booking Path|Rate List"
    }

    override fun pageName(): String? = null

    fun trackState(marshaCode: String?, bookingModel: BookingModel) {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(RATE_LIST).apply {
                    productsWithROOM(marshaCode.getOrDefault())
                    addBookingChannel()
                    bookingModel.search.fusionSearchId?.let {
                        contextData[MHR + "search.fusionSearchId"] = it
                    }
                }
        )
    }

    fun trackGalleryState() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(GALLERY).apply {
                    addBookingChannel()
                }
        )
    }

    fun trackRoomDetailsState() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(ROOM_DETAILS).apply {
                    addBookingChannel()
                }
        )
    }

    fun trackRateDetailsState() {
        marriottAnalytics.trackState(
                AnalyticsEvent.State(RATE_DETAILS).apply {
                    addBookingChannel()
                }
        )
    }

    fun trackExpandRateState() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(RATE_LIST, "Expand Rate Details").apply {
                    uri(LOC_BODY, "Show Additional Rates")
                }
        )
    }

    fun trackRatesSelectionState() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(RATE_LIST, "Rate Selected").apply {
                    uri(LOC_BODY, "Rate Selected")
                }
        )
    }

    fun trackTaxFeeSelection() {
        marriottAnalytics.trackAction(
                AnalyticsEvent.Action(RATE_LIST, LINK_CLICK).apply {
                    uri(LOC_BODY, "Taxes And Fees Toggle Tapped")
                }
        )
    }

    private fun AnalyticsEvent.State.addBookingChannel() {
        contextData[MHR + "channel"] = "Booking Path"
    }
}
