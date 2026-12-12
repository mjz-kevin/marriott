package com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.dining_and_activities.adapter_model

import androidx.annotation.DrawableRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Dining card item in Guest Experience
 */
data class GuestExperienceDiningCardItem(
        val title: String,
        private val actions: DiningCardTileActions,
        val imageUrl: String? = null,
        @DrawableRes val defaultImageRes: Int? = null
) : GenericItem() {
    override fun getItemActionCallback(): GenericItemActionCallback = actions
    override fun getLayoutId(): Int = R.layout.trips_item_guest_experience_dining_card_10
}

interface DiningCardTileActions : GenericItemActionCallback {
    fun onDiningCardClicked()
}
