package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.travel_info.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.GuestExperienceCategory

/**
 * Traveler Content Card Item
 *
 * @param locationText - location text for button
 * @param webUrl - weburl for webview
 * @param imageUrl - imageUrl for background of card
 * @param action - GuestExperienceTravelerActions for button actions
 */
data class GuestExperienceTravelerCardItem(
        val locationText: String,
        val webUrl: String,
        val imageUrl: String,
        val action: GuestExperienceTravelerActions
) : GenericItem() {

    override fun getLayoutId() = R.layout.trips_layout_traveler_content_card_item_10
    override fun getItemActionCallback(): GenericItemActionCallback = action
    override fun sectionMatcher() = GuestExperienceCategory.TRAVEL_INFO.ordinal
}

interface GuestExperienceTravelerActions : GenericItemActionCallback {
    fun onTravelerCardClicked(webUrl: String)
}
