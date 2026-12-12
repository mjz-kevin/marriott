package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R

/**
 * A bulleted tile item with text
 */
data class BulletTileItem(
        @StringRes val textRes: Int
) : GenericItem() {
    override fun getLayoutId() = R.layout.platform_item_bullet_tile_10
}
