package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model

import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.toBinary
import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import com.marriott.mrt.v10.core.analytics.tracker.ReservationTrackingHelper
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.date.formatMs
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

const val REVIEW_RESERVATION_TRACKING_PAGE_NAME = "Review_Reservation"
private const val EVENT_CODE_REVIEW_RESERVATION_BOOK_NOW_CLICK = "review_reservation_book_now_click"
private const val EVENT_CODE_RESERVATION_MODIFICATION = "reservation_modification"
private const val MODIFICATION_STATUS_SUCCESS = "1"
private const val MODIFICATION_STATUS_FAILURE = "0"

class ReviewReservationTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope,
    dateResolver: MRTDateResolver,
    private val reservationTrackingHelper: ReservationTrackingHelper,
) : BaseTracker(trackingService, applicationScope) {

    override val pageName = REVIEW_RESERVATION_TRACKING_PAGE_NAME

    private val dateFormatter by lazy {
        dateResolver.getDateFormatter(R.string.API_DEFAULT_FORMAT)
    }

    fun trackReservation(bookingModel: BookingModel) {
        setPageProperty {
            val searchModel = bookingModel.staging
            val startDate = searchModel.startDate.getOrDefault().toCalendar()
            val endDate = searchModel.endDate.getOrDefault().toCalendar()
            val children = searchModel.childAges.size
            val isSearchingWithPets = searchModel.isSearchingWithPets
            val adults = searchModel.numberOfGuests - children
            val selectedRate = bookingModel.roomRate.selectedRate

            put("marsha_code", searchModel.propertyCode.orEmpty())
            put("checkin", dateFormatter.formatMs(searchModel.startDate))
            put("checkout", dateFormatter.formatMs(searchModel.endDate))
            put("staylength", "${startDate.calculateNumberOfNights(endDate)}")
            put("roomcount", "${searchModel.numberOfRooms}")
            put("adults", "$adults")
            put("children", "$children")
            put("pet", "${isSearchingWithPets.toBinary()}")
            put("room_type", selectedRate?.roomDescription.orEmpty())
        }
    }

    fun trackReservationModification(
        bookingModel: BookingModel,
        cart: CartModel?,
        isSuccess: Boolean,
    ) {
        trackEvent(EVENT_CODE_RESERVATION_MODIFICATION) {
            putModificationParams(bookingModel, cart, isSuccess)
        }
    }

    fun trackBookingSuccess() {
        trackBookingResult("0")
    }

    fun trackBookingFailed() {
        trackBookingResult("1")
    }

    private fun trackBookingResult(result: String) {
        trackEvent(EVENT_CODE_REVIEW_RESERVATION_BOOK_NOW_CLICK) {
            put("button_type", "button")
            put("button_name", "book_now")
            put("booking_result_code", result)
        }
    }

    private suspend fun TrackingInfoContainer.putModificationParams(
        bookingModel: BookingModel,
        cart: CartModel?,
        isSuccess: Boolean,
    ) {
        val usedPoints = cart?.grandTotalPointsRate?.points.getOrDefault() > 0
        val modificationStatus = if (isSuccess) MODIFICATION_STATUS_SUCCESS else MODIFICATION_STATUS_FAILURE

        reservationTrackingHelper.putReservationParams(
            container = this,
            bookingModel = bookingModel,
            cart = cart,
            usedPoints = usedPoints,
        )
        put("modification_status", modificationStatus)
    }
}
