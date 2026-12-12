package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceNestedState
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceDiningListItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceHotelInfoLinksListItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model.GuestExperienceWhileYourHereListItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem

data class DiningAndActivitiesState(
        val diningListItem: GenericItem? = SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_dining_skeleton_10,
                sectionMatcher = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal,
                headerLayoutId = R.layout.platform_item_divider_section_header_10,
                itemId = GuestExperienceDiningListItem.ITEM_ID
        ),
        val whileYourHereItem: GenericItem? = SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_while_your_here_skeleton_10,
                sectionMatcher = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal,
                itemId = GuestExperienceWhileYourHereListItem.ITEM_ID
        ),
        val hotelInfoLinksItem: GuestExperienceHotelInfoLinksListItem? = null
) : GuestExperienceNestedState {
    override val category = GuestExperienceCategory.DINING_AND_ACTIVITIES

    override val isLoadComplete: Boolean by lazy {
        listOf(diningListItem, whileYourHereItem).all { it !is SkeletonLoaderItem }
    }

    override fun getItems(): List<GenericItem> = listOfNotNull(
            diningListItem,
            whileYourHereItem,
            hotelInfoLinksItem
    )
}
