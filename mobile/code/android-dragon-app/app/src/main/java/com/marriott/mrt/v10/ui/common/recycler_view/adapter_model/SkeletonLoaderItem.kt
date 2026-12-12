package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model

import androidx.annotation.LayoutRes
import com.marriott.components.generic_adapter.GenericItem

/**
 * Skeleton item used for loading state
 * @property screenLayoutId custom skeleton layout
 * @param sectionMatcher determines if we show a divider for this item and the position
 * @param headerLayoutId layoutId for section header
 */
data class SkeletonLoaderItem(
        @LayoutRes val screenLayoutId: Int,
        private val sectionMatcher: Int? = null,
        private val headerLayoutId: Int? = null,
        private val itemId: Int? = null
) : GenericItem() {
    override fun getLayoutId() = screenLayoutId

    override fun getHeaderLayoutId(): Int? = headerLayoutId

    override fun sectionMatcher(): Int = sectionMatcher ?: super.sectionMatcher()

    override fun getItemId(): Int = itemId ?: super.getItemId()
}
