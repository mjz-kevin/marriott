package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.view_extensions.LayoutSize
import com.marriott.mrt.R

/**
 * An empty item for spacing
 */
data class SpacingItem(
        val width: LayoutSize = LayoutSize.PX(0f),
        val height: LayoutSize = LayoutSize.PX(0f),
) : GenericItem() {
    override fun getLayoutId() = R.layout.platform_item_spacing_10
}
