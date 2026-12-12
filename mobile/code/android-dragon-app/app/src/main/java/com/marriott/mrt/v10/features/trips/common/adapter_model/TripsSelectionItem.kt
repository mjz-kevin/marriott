package com.marriott.mrt.v10.features.trips.common.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * A clickable adapter item that displays a title and chevron. Callers should implement
 * [TripsSelectionItemActionCallback] to be notified when this item is clicked. This item can
 * optionally display a subtitle, guide text, and an error message.
 *
 * @property id an optional identifier for this item.
 * @property title the label displayed by this item.
 * @property overlineText an optional overline text displayed above the radio button.
 * @property selection an optional subtitle to denote a default/previous selection.
 * @property guideText an optional guide text.
 * @property errorMessage an optional error message.
 * @property bottomDivider indicates whether a bottom divider should be displayed.
 * @property actionCallback the action callback used by this item.
 */
data class TripsSelectionItem(
        val id: String? = null,
        val title: String,
        val overlineText: String? = null,
        val selection: String? = null,
        val guideText: String? = null,
        val errorMessage: String? = null,
        val bottomDivider: Boolean = false,
        val actionCallback: TripsSelectionItemActionCallback,
        val showArrow: Boolean = true,
        val isClickable: Boolean = true
) : GenericItem() {
    val hideGuideText = guideText.isNullOrEmpty() || !selection.isNullOrEmpty()
    val hideErrorMessage = errorMessage.isNullOrEmpty()

    override fun getLayoutId() = R.layout.trips_item_trips_selection_10
    override fun getItemActionCallback() = actionCallback
}

interface TripsSelectionItemActionCallback : GenericItemActionCallback {
    fun onTripsSelectionItemClicked(item: TripsSelectionItem)
}
