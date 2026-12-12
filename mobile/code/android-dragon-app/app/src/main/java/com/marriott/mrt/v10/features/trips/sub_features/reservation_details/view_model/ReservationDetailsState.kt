package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class ReservationDetailsState(
        val detailsList: List<GenericItem> = listOf(),
        val primaryButtonText: Int = R.string.ATTACH_RESERVATION_CONTINUE_BUTTON_TITLE,
        val primaryButtonVisibility: Boolean = false
)
