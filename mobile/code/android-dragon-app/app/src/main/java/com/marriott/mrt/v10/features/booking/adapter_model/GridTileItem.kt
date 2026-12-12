package com.marriott.mrt.v10.features.booking.adapter_model

import androidx.annotation.DimenRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * A grid recyclerview with divider on bottom.
 */
data class GridTileItem(
        val gridItems: List<GenericItem> = emptyList(),
        val isDividerVisible: Boolean = false,
        val columnCount: Int,
        @DimenRes val marginBottom: Int = R.dimen.space_large,
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_grid_tile_10
}
