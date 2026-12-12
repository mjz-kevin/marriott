package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory

/**
 * This is item displays a horizontal list of quick actions based on guest's trip status.
 */
data class GuestExperienceQuickActionsListItem(
        val quickActionItems: List<GenericItem>
) : GenericItem() {
    companion object {
        const val ITEM_ID = 6
    }

    override fun getLayoutId() = R.layout.trips_item_guest_experience_quick_actions_10
    override fun sectionMatcher(): Int = GuestExperienceCategory.STAY_INFO.ordinal
    override fun getItemId(): Int = ITEM_ID
}
