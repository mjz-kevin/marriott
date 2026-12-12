package com.marriott.mrt.v10.features.trips.common.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

class ReservationNumberItem(
        val reservationNumber: String
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.trips_item_trips_reservation_number_10
}
