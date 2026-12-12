package com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class SearchResultsErrorEmptyItem(val isError: Boolean = false, val actions: SearchResultsErrorEmptyActions) : GenericItem() {
    val title: Int? = if (isError) {
        null
    } else {
        R.string.ROOM_SELECTION_NO_ROOMS_HEADING
    }

    val message: Int = if (isError) {
        R.string.REVIEW_RESERVATION_MODIFY_BOOKING_ERROR_TEXT
    } else {
        R.string.ROOM_SELECTION_NO_ROOMS
    }

    val buttonText: Int = if (isError) {
        R.string.REVIEW_RESERVATION_MODIFY_BOOKING_ERROR_BUTTON
    } else {
        R.string.ROOM_SELECTION_NO_ROOMS_BUTTON
    }

    override fun getLayoutId() = R.layout.list_item_search_results_error_empty_10
    override fun getItemActionCallback() = actions
    override fun sectionMatcher() = this.hashCode()
}

interface SearchResultsErrorEmptyActions : GenericItemActionCallback {
    fun onActionSelect(isError: Boolean)
}
