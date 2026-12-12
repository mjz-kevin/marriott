package com.marriott.mrt.v10.features.booking.adapter_model

import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import kotlinx.parcelize.Parcelize

/**
 * This class consists of a text and rate text used in Summary of Charges on ReviewReservation.
 * There is also an info icon and when this row is clicked, it provides more info to the user about this charge.
 *
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/cl5rewjfh0ygj011jea7p2f1c/play
 */
@Parcelize
data class RateSplitInfoTileItem(
        val label: String,
        val rate: String
) : ParcelableGenericItem() {

    // not parcelizable
    var actions: RateSplitInfoTileActions? = null

    override fun getLayoutId() = R.layout.list_item_rate_split_info_tile_10
    override fun getItemActionCallback() = actions

    /**
     * Null-safe callback to handle onClick
     */
    fun onRateSplitInfoClicked() {
        actions?.onRateSplitInfoClicked()
    }
}

interface RateSplitInfoTileActions : GenericItemActionCallback {
    fun onRateSplitInfoClicked()
}
