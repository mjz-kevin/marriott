package com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.nested_view_model.check_in_page_one

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem

data class CheckInPageOneState(
        val bookingDetailsItem: GenericItem = SkeletonLoaderItem(
                screenLayoutId = R.layout.nomad_item_check_in_booking_details_skeleton_10,
                headerLayoutId = R.layout.platform_item_divider_section_header_10
        )
) {
    fun getItems(): List<GenericItem> {
        return listOfNotNull(
                bookingDetailsItem
        )
    }
}
