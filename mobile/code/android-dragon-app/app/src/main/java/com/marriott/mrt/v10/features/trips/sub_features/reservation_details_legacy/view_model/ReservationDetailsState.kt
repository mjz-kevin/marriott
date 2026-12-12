package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

@Deprecated("Use the ReservationDetailsState under the reservation_details package.")
data class ReservationDetailsState(
        val reservationDetailsItemList: List<GenericItem> = listOf(),
        val primaryButtonText: Int = R.string.ATTACH_RESERVATION_CONTINUE_BUTTON_TITLE,
        val primaryButtonVisibility: Boolean = false
)
