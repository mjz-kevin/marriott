package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesExpandableItemView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view_model.HotelTransitState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view_model.HotelTransitViewModel

@Composable
fun HotelTransitView(viewModel: HotelTransitViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    HotelTransitViewContent(state, viewModel::onTransitTextItemClicked, viewModel::onBackClicked)
}

@Composable
fun HotelTransitViewContent(
        state: HotelTransitState, onUrlClicked: (urL: String) -> Unit, onUp: () -> Unit
) {
    AmenitiesView(
            R.string.PROPERTY_DETAILS_PARKING_AND_TRANSIT_TITLE,
            isLoading = state.expandableItems == null, onUp = onUp
    ) {
        LazyColumn(contentPadding = PaddingValues(bottom = BonvoyTheme.generalDimens.space_demi_xlarge)) {
            state.expandableItems?.let { items ->
                itemsIndexed(items) { index, item ->
                    AmenitiesExpandableItemView(item, onUrlClicked)
                    if (index != items.lastIndex) {
                        Divider(
                                Modifier.padding(
                                        vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                                )
                        )
                    }
                }
            }
        }
    }
}
