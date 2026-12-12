package com.marriott.mrt.v10.features.common.header_tile

import androidx.annotation.LayoutRes
import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * A header tile item for showing title and view all button
 */
data class HeaderTileItem(
        @StringRes val titleRes: Int,
        val isViewAllVisible: Boolean = false,
        val isTopDividerVisible: Boolean = false,
        val isBottomDividerVisible: Boolean = false,
        private val sectionMatcher: Int? = null,
        private val action: HeaderTileActions?,
        @LayoutRes val sectionDividerLayoutRes: Int = R.layout.platform_item_divider_header_10
) : GenericItem() {
    override fun getItemActionCallback(): GenericItemActionCallback? = action
    override fun getLayoutId(): Int = R.layout.platform_list_item_header_tile_10
    override fun getHeaderLayoutId(): Int? = sectionMatcher?.let {
        return sectionDividerLayoutRes
    }

    override fun sectionMatcher(): Int = sectionMatcher ?: super.sectionMatcher()
}

interface HeaderTileActions : GenericItemActionCallback {
    fun onViewAllClicked(@StringRes title: Int)
}
