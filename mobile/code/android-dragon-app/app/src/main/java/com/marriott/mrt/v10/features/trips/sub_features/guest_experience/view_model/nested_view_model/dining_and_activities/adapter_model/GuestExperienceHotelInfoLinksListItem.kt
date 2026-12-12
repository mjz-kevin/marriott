package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model

import android.view.View
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory

/**
 * List items for the While You're Here section on Guest Experience
 */
data class GuestExperienceHotelInfoLinksListItem(
        val planYourStayVisibility: Boolean,
        val action: GuestExperienceHotelInfoLinksAction,
        val brandCode: String? = null
) : GenericItem() {
    override fun getLayoutId() = R.layout.trips_item_guest_experience_hotel_info_links_item_10
    override fun getItemActionCallback() = action
    override fun sectionMatcher(): Int = GuestExperienceCategory.DINING_AND_ACTIVITIES.ordinal
    fun isPlanYourStayVisible(): Int = if (!planYourStayVisibility) View.GONE else View.VISIBLE
}

interface GuestExperienceHotelInfoLinksAction : GenericItemActionCallback {
    fun onHotelInfoListLinkClicked(itemType: GuestExperienceHotelInfoLinksItemTypes)
}

enum class GuestExperienceHotelInfoLinksItemTypes {
    HOTEL_DETAILS,
    PARKING_AND_TRANSIT,
    PLAN_YOUR_STAY
}
