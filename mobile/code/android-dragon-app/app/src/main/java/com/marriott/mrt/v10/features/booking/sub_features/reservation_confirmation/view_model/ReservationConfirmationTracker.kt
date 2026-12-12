package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model

import com.marriott.mrt.v10.core.analytics.service.TrackingService
import com.marriott.mrt.v10.core.analytics.tracker.BaseTracker
import com.marriott.mrt.v10.core.analytics.tracker.ReservationTrackingHelper
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import kotlinx.coroutines.CoroutineScope
import javax.inject.Inject

const val RESERVATION_CONFIRMATION_TRACKING_PAGE_NAME = "Reservation_Confirmation"
private const val EVENT_CODE_RESERVATION_CONFIRMATION = "Reservation_Confirmation"
private const val EVENT_CODE_RESERVATION_CONFIRMATION_DONE_CLICK = "reservation_confirmation_done_click"

class ReservationConfirmationTracker @Inject constructor(
    trackingService: TrackingService,
    applicationScope: CoroutineScope,
    private val reservationTrackingHelper: ReservationTrackingHelper,
) : BaseTracker(trackingService, applicationScope) {

    override val pageName = RESERVATION_CONFIRMATION_TRACKING_PAGE_NAME

    fun trackConfirmation(
        bookingModel: BookingModel,
        usedPoints: Boolean,
    ) {
        trackEvent(EVENT_CODE_RESERVATION_CONFIRMATION) {
            reservationTrackingHelper.putReservationParams(
                container = this,
                bookingModel = bookingModel,
                cart = bookingModel.reservation.finalCart,
                usedPoints = usedPoints,
                includePointsAndFnaAttributes = true
            )
        }
    }

    fun trackDoneAction() {
        trackEvent(EVENT_CODE_RESERVATION_CONFIRMATION_DONE_CLICK) {
            put("button_type", "button")
            put("button_name", "done")
        }
    }
}
