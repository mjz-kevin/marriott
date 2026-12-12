package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.housekeeping.view

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.housekeeping.view_model.HotelHousekeepingState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.housekeeping.view_model.HotelHousekeepingViewModel

@Composable
fun HotelHousekeepingView(viewModel: HotelHousekeepingViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    HotelHousekeepingViewContent(state, viewModel::onBackClicked)
}

@Composable
fun HotelHousekeepingViewContent(state: HotelHousekeepingState, onUp: () -> Unit) {
    AmenitiesView(R.string.HOUSEKEEPING_TITLE, state.serviceDescription == null, onUp) {
        state.serviceDescription?.let {
            Text(stringResource(it), Text.Type.BODY, Text.Size.MEDIUM, modifier = Modifier.testTag("pageDescription"))
        }
    }
}

@Preview
@Composable
private fun HotelHousekeepingViewContentPreview() {
    BonvoyTheme {
        HotelHousekeepingViewContent(
                HotelHousekeepingState(
                        R.string.PROPERTY_DETAILS_HOUSEKEEPING_DESCRIPTION_EVERY_OTHER_DAY
                )
        ) {}
    }
}