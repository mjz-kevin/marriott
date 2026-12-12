package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class ReservationDetailsOptionsItem(
        var multiRoom: Boolean = false,
        val isCancellable: Boolean,
        val isModifiable: Boolean,
        val showBookAnotherRoom: Boolean,
        val showRequestNUA: Boolean = false,
        private val actions: ReservationDetailsOptionsActions
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.trips_item_reservation_details_options_10
    override fun getItemActionCallback(): GenericItemActionCallback = actions
}

interface ReservationDetailsOptionsActions : GenericItemActionCallback {
    fun onCancelClicked()
    fun onCancelSomeRoomClicked()
    fun onModifyClicked()
    fun onBookAnotherClicked()
    fun onRequestNUALinkClicked()
}
