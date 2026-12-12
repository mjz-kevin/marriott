package com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.adapter

import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.features.common.cn_browse_mode.view_model.BrowseModeAction

/**
 * An image tile for the selectable brands the user can filter by on the
 * [CnBrowseModeActivity] screen.
 */
class BrandTileItem(
        @DrawableRes val iconResId: Int,
        @ColorRes val iconColorResId: Int = R.color.icon_default,
        @ColorRes val backgroundColorResId: Int = R.color.base_background,
        val contentResolver: MRTContentResolver,
        val action: BrowseModeAction
) : GenericItem() {
    override fun getLayoutId() = R.layout.platform_list_item_browse_mode_brand_tile_10

    override fun getItemActionCallback() = action
}
