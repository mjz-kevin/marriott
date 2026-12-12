package com.marriott.mrt.v10.features.trips.common.adapter_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * A clickable textview with an info icon
 */
data class InfoMessageTileItem(
        @StringRes val titleRes: Int,
        val actions: InfoMessageTileAction? = null,
) : GenericItem() {
    override fun getLayoutId() = R.layout.trips_item_info_message_tile_10
    override fun getItemActionCallback(): GenericItemActionCallback? = actions
}

interface InfoMessageTileAction : GenericItemActionCallback {
    fun onClickInfo()
}
