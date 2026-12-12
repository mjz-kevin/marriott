package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view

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
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model.HotelAmenitiesState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model.HotelAmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesExpandableItemView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.RetryView


@Composable
fun HotelAmenitiesView(viewModel: HotelAmenitiesViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    HotelAmenitiesViewContent(state, viewModel::onRetryClicked, viewModel::onBackClicked)
}

@Composable
private fun HotelAmenitiesViewContent(
        state: HotelAmenitiesState, onRetryClicked: () -> Unit,
        onUp: () -> Unit
) {
    AmenitiesView(
            R.string.PROPERTY_DETAILS_AMENITIES_TITLE, isLoading = state.isLoading, onUp = onUp
    ) {
        if (state.showRetryErrorMessage) {
            RetryView(onRetryClicked)
        } else {
            LazyColumn(
                    contentPadding = PaddingValues(
                            bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                    )
            ) {
                state.expandableItems?.let { items ->
                    itemsIndexed(items) { index, item ->
                        AmenitiesExpandableItemView(item)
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
}