package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view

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
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view_model.HotelAttractionsState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view_model.HotelAttractionsViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesExpandableItemView
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesView

@Composable
fun HotelAttractionsView(viewModel: HotelAttractionsViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    HotelAttractionsViewContent(state, viewModel::onVisitWebsiteClicked, viewModel::onPhoneNumberClicked, viewModel::onBackClicked)
}

@Composable
fun HotelAttractionsViewContent(
        state: HotelAttractionsState,
        onUrlClicked: (url: String) -> Unit,
        onPhoneClicked: (url: String) -> Unit,
        onUp: () -> Unit
) {
    AmenitiesView(
            R.string.NEARBY_SEGMENT_TITLE_ATTRACTIONS, isLoading = state.expandableItems == null,
            onUp = onUp
    ) {
        LazyColumn(contentPadding = PaddingValues(
                bottom = BonvoyTheme.generalDimens.space_demi_xlarge
        )) {
            state.expandableItems?.let { items ->
                itemsIndexed(items) { index, item ->
                    AmenitiesExpandableItemView(item, onUrlClicked, onPhoneClicked)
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
