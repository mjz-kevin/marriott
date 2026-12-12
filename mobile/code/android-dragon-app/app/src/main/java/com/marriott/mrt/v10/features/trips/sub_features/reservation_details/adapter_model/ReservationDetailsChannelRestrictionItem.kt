package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model

import com.marriott.components.generic_adapter.GenericItem

/**
 * Informative banner shown when a reservation cannot be modified or canceled in-app
 * (Fliggy or WeChat mini-program orders).
 */
data class ReservationDetailsChannelRestrictionItem(
    val headerText: String,
    val bodyText: String
) : GenericItem() {
    override fun getLayoutId() = 0
}
