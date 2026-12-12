package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory

/**
 * The Generic Item for Dining carousel section in Guest Experience
 */
data class GuestExperienceDiningListItem(
        val diningItems: List<GenericItem>,
        private val actions: GuestExperienceDiningListActions
) : GenericItem() {
    companion object {
        const val ITEM_ID = 11
    }
    override fun getLayoutId() = R.layout.trips_item_guest_experience_dining_list_10
    override fun getItemActionCallback() = actions
    override fun getItemId(): Int = ITEM_ID
    override fun sectionMatcher(): Int = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal
    override fun getHeaderLayoutId(): Int = R.layout.platform_item_divider_section_header_10
}

/**
 * The actions supported by [GuestExperienceDiningListItem].
 */
interface GuestExperienceDiningListActions : GenericItemActionCallback {
    fun onViewAllClicked()
}
