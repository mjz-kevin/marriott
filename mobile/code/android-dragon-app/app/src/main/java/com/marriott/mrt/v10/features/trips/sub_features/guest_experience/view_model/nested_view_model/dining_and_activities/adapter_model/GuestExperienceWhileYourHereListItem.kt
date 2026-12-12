package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.adapter_model.GridTileItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory

/**
 * While your here grid items. Spa, Golf, Fitness
 * If property is Ritz and has attractions display attractions card.
 *
 * @param gridItem - the grid layout with the items
 * @param sectionMatcher - Int for displaying this section in order in the view
 */
data class GuestExperienceWhileYourHereListItem(
        val gridItem: GridTileItem
) : GenericItem() {
    companion object {
        const val ITEM_ID = 12
    }
    override fun getLayoutId() = R.layout.trips_item_guest_experience_while_your_here_list_10
    override fun getItemId(): Int = ITEM_ID
    override fun sectionMatcher(): Int = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal
    override fun getHeaderLayoutId(): Int = R.layout.platform_item_divider_section_header_10
}
