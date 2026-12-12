package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.common.BrandContentTileItem
import com.marriott.mrt.v10.features.trips.common.adapter_model.BorderedMessageTileItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceNestedState
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceDatesAndCTAItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceHeaderHighlightItem
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.adapter_model.GuestExperienceQuickActionsListItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.SkeletonLoaderItem

data class GuestExperienceStayInfoState(
        val headerHighlightItem: GenericItem = SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_header_highlight_skeleton_10,
                sectionMatcher = GuestExperienceCategory.STAY_INFO.ordinal,
                itemId = GuestExperienceHeaderHighlightItem.ITEM_ID
        ),
        val datesAndCtaItem: GenericItem = SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_dates_cta_skeleton_10,
                sectionMatcher = GuestExperienceCategory.STAY_INFO.ordinal,
                itemId = GuestExperienceDatesAndCTAItem.ITEM_ID
        ),
        val brandContentItem: BrandContentTileItem? = null,
        val roomNumberToggleItem: GenericItem? = SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_room_number_toggle_skeleton_10,
                sectionMatcher = GuestExperienceCategory.STAY_INFO.ordinal
        ),
        val borderedMessageItem: BorderedMessageTileItem? = null,
        val quickActionListItem: GenericItem = SkeletonLoaderItem(
                screenLayoutId = R.layout.trips_item_guest_experience_quick_actions_skeleton_10,
                sectionMatcher = GuestExperienceCategory.STAY_INFO.ordinal,
                itemId = GuestExperienceQuickActionsListItem.ITEM_ID
        )
) : GuestExperienceNestedState {
    override val category = GuestExperienceCategory.STAY_INFO

    override val isLoadComplete: Boolean by lazy {
        listOf(
                headerHighlightItem,
                datesAndCtaItem,
                roomNumberToggleItem,
                quickActionListItem
        ).all { it !is SkeletonLoaderItem }
    }

    override fun getItems(): List<GenericItem> = listOfNotNull(
            headerHighlightItem,
            datesAndCtaItem,
            brandContentItem,
            roomNumberToggleItem,
            borderedMessageItem,
            quickActionListItem
    )

}
