package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceNestedState
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem

/**
 * View state for GuestExperienceTravelInfoViewModel
 *
 * @param reservationHubItem the reservation hub item or its skeleton
 * @param travelerContentItem the traveler content item or its skeleton
 * @param promotionsItems the list of promotions items for this reservation
 */
data class GuestExperienceTravelInfoState(
        val reservationHubItem: GenericItem = SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_res_hub_skeleton_10,
                sectionMatcher = GuestExperienceCategory.TRAVEL_INFO.ordinal,
                headerLayoutId = R.layout.platform_item_divider_section_header_10
        ),
        val travelerContentItem: GenericItem? = null,
        val promotionsItems: List<GenericItem> = emptyList(),
        val coBrandPlacementItem: GenericItem? = null
) : GuestExperienceNestedState {
    override val category = GuestExperienceCategory.TRAVEL_INFO

    override val isLoadComplete: Boolean by lazy {
        reservationHubItem !is SkeletonLoaderItem
    }

    override fun getItems(): List<GenericItem> {
        val items = listOfNotNull(
                reservationHubItem,
                travelerContentItem
        ).toMutableList()

        items.addAll(promotionsItems)

        coBrandPlacementItem?.let {
            items.add(it)
        }

        return items
    }
}
