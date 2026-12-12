package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * Search results filter carousel tile item uses the MChipFilter custom view
 * under hood.
 *
 * @property filterLabel - default text of item
 * @property filterCount - add a circle count (optional)
 * @property filterActivatedText - add selected text that is different from default text (optional)
 * ex. -> "price" if user elects to sort items by price
 * @property action - click event
 *
 */
data class SearchResultsFilterCarouselTileItem(
        val filterLabel: String,
        val filterCount: Int? = null,
        val filterActivatedText: String? = null,
        private val action: SearchResultsFilterActions
) : GenericItem() {

    override fun getLayoutId() = R.layout.list_item_booking_search_results_filter_carousel_tile_10
    override fun getItemActionCallback(): GenericItemActionCallback = action
}

interface SearchResultsFilterActions : GenericItemActionCallback {
    fun onFilterButtonClicked(filterLabel: String)
}
