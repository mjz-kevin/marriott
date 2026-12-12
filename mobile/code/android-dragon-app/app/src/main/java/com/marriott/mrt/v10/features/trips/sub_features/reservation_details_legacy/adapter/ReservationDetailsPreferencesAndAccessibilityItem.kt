package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import androidx.databinding.ViewDataBinding
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericSectionDecorator
import com.marriott.mrt.R
import com.marriott.mrt.databinding.TripsItemReservationDetailsPreferencesAndAccessibilityItemView10Binding

/**
 * This class consist in displaying the preferences that a user select for the room(s) booked
 * The preferences will be displayed into 2 categories: Guaranted and Not Guaranteed
 *
 * @param headerText title of of the section
 * @param subHeaderText subtitle or information for this section
 * @param bodyContents list of all items to display
 * @param actionCallback in case a callback action is necessary
 *
 */
data class ReservationDetailsPreferencesAndAccessibilityItem(
        val headerText: String,
        val subHeaderText: String = "",
        val bodyContents: List<GenericItem>? = null,
        val actionCallback: ReservationDetailsActionCallback,
) : GenericItem() {

    override fun getLayoutId(): Int =
            R.layout.trips_item_reservation_details_preferences_and_accessibility_item_view_10

    override fun getItemActionCallback() = actionCallback

    override fun bindVariables(binding: ViewDataBinding) {
        super.bindVariables(binding)
        (binding as? TripsItemReservationDetailsPreferencesAndAccessibilityItemView10Binding)?.run {
            if (resDetailsRoomPrefRecyclerview.itemDecorationCount == 0) {
                resDetailsRoomPrefRecyclerview.addItemDecoration(GenericSectionDecorator(false))
            }
        }
    }
}
