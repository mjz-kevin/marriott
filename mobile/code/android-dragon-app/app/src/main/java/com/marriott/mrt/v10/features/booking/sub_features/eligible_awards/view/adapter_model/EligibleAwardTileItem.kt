package com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view.adapter_model

/**
 * Tile item showing eligible award item with Image view, award title, expiry.
 * On click of Redeem button and Remove button, toggles the award applied state.
 * */
data class EligibleAwardTileItem(
        val awardTitle: String,
        val expiry: String,
        val awardCode: String,
        val certificateNumber: Int,
        val topOffPointsMessage: String? = null,
        val awardApplied: Boolean = false
) {
    val tileDescription = mutableListOf<String>().apply {
        add(awardTitle)
        add(expiry)
        topOffPointsMessage?.let {
            add(it)
        }
    }.joinToString()
}