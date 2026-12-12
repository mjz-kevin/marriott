package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.HotelAmenitiesCardHeaderView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.HotelAmenitiesCardTileItemView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view_model.HotelFitnessState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view_model.HotelFitnessViewModel

@Composable
fun HotelFitnessView(viewModel: HotelFitnessViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    HotelFitnessViewContent(state, viewModel::onAmenityActionClicked, viewModel::onBackClicked)
}

@Composable
fun HotelFitnessViewContent(
        state: HotelFitnessState, onItemClicked: (title: Int, name: String) -> Unit,
        onUp: () -> Unit
) {
    AmenitiesView(
            R.string.STAY_FITNESS_RECREATION, state.headerToTileItemMap == null, useCardSkeletonLoader = true, onUp = onUp
    ) {
        LazyColumn {
            state.headerToTileItemMap?.forEach { (header, spaItems) ->
                item {
                    HotelAmenitiesCardHeaderView(header)
                }
                items(spaItems) {
                    HotelAmenitiesCardTileItemView(it, onItemClicked)
                    Spacer(Modifier.height(generalDimens.space_xlarge))
                }
            }
        }
    }
}
