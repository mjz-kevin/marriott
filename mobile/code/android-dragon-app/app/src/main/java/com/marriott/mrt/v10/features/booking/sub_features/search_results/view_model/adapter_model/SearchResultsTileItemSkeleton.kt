package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.util.DeviceUtils.px

class SearchResultsTileItemSkeleton(
        val paddingTop: Int = 0.px()
) : GenericItem() {
    override fun getLayoutId() = R.layout.list_item_booking_search_result_skeleton_10

    override fun sectionMatcher() = this.hashCode()
}
