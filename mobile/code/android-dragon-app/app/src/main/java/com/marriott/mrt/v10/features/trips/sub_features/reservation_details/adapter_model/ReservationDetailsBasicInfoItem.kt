package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * This data class represents the basic information of a reservation.
 *
 * @property confirmationNumber The trip id of the reservation.
 * @property hotelName The name of the property
 * @property dates The dates of the reservation
 * @property roomAndGuests The room and guests details
 */
data class ReservationDetailsBasicInfoItem(
        val confirmationNumber: String,
        val hotelName: String?,
        val dates: String?,
        val roomAndGuests: String?
) : GenericItem() {
    override fun getLayoutId() = R.layout.trips_item_reservation_details_basic_info_10
}