package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.adapter

import android.view.View
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

data class ReservationDetailsAdapterItem(
        val tileItemType: TileItemType,
        val overlineHeaderText: String = "",
        val headerText: String,
        val subHeaderText: String? = null,
        val bodyText: String,
        val showEndIcon: Boolean,
        val actionCallback: ReservationDetailsActionCallback,
        val accessibilityRoleAda: String = "",
        val showPetPolicy: Boolean = false,
        val isClickable: Boolean = true
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.trips_item_reservation_details_view_10
    override fun getItemActionCallback() = actionCallback

    fun endIconVisibility(): Int = if (showEndIcon) View.VISIBLE else View.GONE

    enum class TileItemType {
        ITEM_TYPE_HOTEL_MESSAGES,
        ITEM_TYPE_RATE_DETAILS,
        ITEM_TYPE_ADDITIONAL_CHARGES,
        ITEM_TYPE_GUEST_INFORMATION,
        ITEM_TYPE_PREFERENCES_AND_ACCESSIBILITY,
        ITEM_TYPE_MODIFYING_YOUR_RESERVATION,
        ITEM_TYPE_CANCELLATION_POLICY,
        ITEM_TYPE_SUMMARY_OF_CHARGES
    }
}

interface ReservationDetailsActionCallback : GenericItemActionCallback {
    fun onReservationDetailsItemClicked(item: ReservationDetailsAdapterItem)
    fun onPetPolicyClicked()
}
