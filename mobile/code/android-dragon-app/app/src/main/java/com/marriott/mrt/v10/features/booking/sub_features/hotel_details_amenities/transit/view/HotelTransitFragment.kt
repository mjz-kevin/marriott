package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view_model.HotelTransitState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.transit.view_model.HotelTransitViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HotelTransitFragment : AmenitiesFragment<HotelTransitState, HotelTransitViewModel>() {
    @Composable
    override fun Content() {
        HotelTransitView(viewModel)
    }

    override val viewModel: HotelTransitViewModel by viewModels()
    private val args: HotelTransitFragmentArgs by navArgs()

    companion object {
        const val HOTEL_TRANSIT_TRIP_ID = "tripId"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.getSelectedProperty(confirmationNumber = args.tripId)
    }
}
