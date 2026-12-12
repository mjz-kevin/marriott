package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view_model.HotelSpaState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.spa.view_model.HotelSpaViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view.HotelTransitFragmentArgs
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HotelSpaFragment : AmenitiesFragment<HotelSpaState, HotelSpaViewModel>() {
    @Composable
    override fun Content() {
        HotelSpaView(viewModel)
    }

    override val viewModel: HotelSpaViewModel by viewModels()
    private val args: HotelTransitFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.getSelectedProperty(confirmationNumber = args.tripId)
    }
}
