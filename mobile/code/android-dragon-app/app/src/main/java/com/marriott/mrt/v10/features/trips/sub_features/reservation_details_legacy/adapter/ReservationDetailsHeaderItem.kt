package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class ReservationDetailsHeaderItem(
        val propertyImageUrl: String?,
        val propertyName: String,
        val confirmationNumber: String
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.trips_item_reservation_details_header_10
}
