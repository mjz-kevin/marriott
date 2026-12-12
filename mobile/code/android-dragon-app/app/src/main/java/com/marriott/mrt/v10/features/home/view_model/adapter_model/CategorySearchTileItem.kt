package com.marriott.mrt.v10.features.home.view_model.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Tile item for the Category Search content lane.
 */
data class CategorySearchTileItem(
        val callToActionText: String,
        val destinationUrl: String,
        val imageUrl: String,
        private val action: CategorySearchTileActions
) : GenericItem() {
    private val analyticsLocation = "contentLane"
    override fun getLayoutId() = R.layout.list_item_category_search_tile_10
    override fun getItemActionCallback() = action
    fun onClicked() = action.onCategorySearchItemClicked(
            callToActionText = callToActionText,
            destinationUrl = destinationUrl,
            analyticsLocation = analyticsLocation
    )
}

interface CategorySearchTileActions : GenericItemActionCallback {
    fun onCategorySearchItemClicked(callToActionText: String, destinationUrl: String, analyticsLocation: String)
}
