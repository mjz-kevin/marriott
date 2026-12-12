package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view

import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.HotelAmenitiesCardHeaderView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.HotelAmenitiesCardTileItemView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesCardTileItem
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view_model.HotelSpaState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view_model.HotelSpaViewModel

@Composable
fun HotelSpaView(viewModel: HotelSpaViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    HotelSpaViewContent(state, viewModel::onAmenityActionClicked, viewModel::onBackClicked)
}

@Composable
private fun HotelSpaViewContent(
        state: HotelSpaState, onItemClicked: (title: Int, name: String) -> Unit, onUp: () -> Unit
) {
    AmenitiesView(
            R.string.STAY_SPA_HOTEL, isLoading = state.headerToTileItemMap == null,
            useCardSkeletonLoader = true, onUp = onUp
    ) {
        LazyColumn {
            state.headerToTileItemMap?.forEach { (header, spaItems) ->
                item {
                    HotelAmenitiesCardHeaderView(header)
                }
                items(spaItems) {
                    HotelAmenitiesCardTileItemView(it, onItemClicked)
                }
            }
        }
    }
}

@Preview
@Composable
private fun HotelSpaViewContentPreview() {
    BonvoyTheme {
        HotelSpaViewContent(
                HotelSpaState(
                mapOf(R.string.HOTEL_INFO_DINING_AT_THIS_HOTEL to listOf(
                        HotelAmenitiesCardTileItem(
                                        "Bar Moxy",
                                        "International • Casual • On Property",
                                        "OX",
                                        "Plug in and get to work or unplug and start socializing at Bar Moxy, a meeting place for all in NYC—am to pm. Part bar, part lounge, and part office space, this bar sits at the center of our modern Times Square hotel.",
                                        R.string.DRESS_CODE,
                                        "Casual",
                                        R.string.HOTEL_INFO_SPA_TREATMENT_AND_AMENITIES,
                                        "State-of-the-art equipment by Technogym",
                                        "Open for breakfast, lunch and dinner",
                                        R.string.CALL_RESTAURANT_LABEL,
                                        R.string.RESTAURANT_VISIT_WEBSITE,
                                        R.string.STAY_MOBILE_DINING_MAKE_RESERVATION
                                ),
                        HotelAmenitiesCardTileItem(
                                        "Bar Moxy",
                                        "International • Casual • On Property",
                                        "OX",
                                        "Plug in and get to work or unplug and start socializing at Bar Moxy, a meeting place for all in NYC—am to pm. Part bar, part lounge, and part office space, this bar sits at the center of our modern Times Square hotel.",
                                        R.string.DRESS_CODE,
                                        "Casual",
                                        R.string.HOTEL_INFO_SPA_TREATMENT_AND_AMENITIES,
                                        "State-of-the-art equipment by Technogym",
                                        "Open for breakfast, lunch and dinner",
                                        R.string.CALL_RESTAURANT_LABEL,
                                        R.string.RESTAURANT_VISIT_WEBSITE,
                                        R.string.STAY_MOBILE_DINING_MAKE_RESERVATION
                                )
                )
        )
        ), {_, _ ->}, {})
    }
}