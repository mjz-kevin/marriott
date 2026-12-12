package com.marriott.mrt.v10.features.trips.sub_features.home.view_model

import androidx.annotation.StringRes
import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R

/**
 * @property tripsTabPosition is used to determine whether it current, past or Canceled Tab
 * @property titleResId is the title which gives information of Missing a stay or missing past trips from List
 * @property buttonTitleResId is used for title of the button
 * @property actions
 */
data class TripsLookUpReservationItem(
        val tripsTabPosition: Int,
        @StringRes val titleResId: Int,
        @StringRes val buttonTitleResId: Int,
        private val actions: TripLookUpActions
) : GenericItem() {
    override fun getLayoutId(): Int = R.layout.trips_item_trips_look_up_reservation_10
    override fun getItemActionCallback(): TripLookUpActions = actions
}

interface TripLookUpActions : GenericItemActionCallback {
    fun onMissingTripLinkClicked(tripsTabPosition: Int)
}
