package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

data class ReservationDetailsSummaryOfChargesItem(
        val summaryOfChargesListItems: List<GenericItem> = listOf()
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.trips_item_reservation_details_summary_of_charges_10
}
