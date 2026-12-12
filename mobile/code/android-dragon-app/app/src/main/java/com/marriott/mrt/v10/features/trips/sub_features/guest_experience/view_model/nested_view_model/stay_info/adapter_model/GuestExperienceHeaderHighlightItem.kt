package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory

/**
 * Header Highlight item in Guest Experience
 */
data class GuestExperienceHeaderHighlightItem(
        val title: String
) : GenericItem() {
    companion object {
        const val ITEM_ID = 1
    }
    override fun getLayoutId(): Int = R.layout.trips_item_guest_experience_header_highlight_10
    override fun sectionMatcher(): Int = GuestExperienceCategory.STAY_INFO.ordinal
    override fun getItemId(): Int = ITEM_ID
}
