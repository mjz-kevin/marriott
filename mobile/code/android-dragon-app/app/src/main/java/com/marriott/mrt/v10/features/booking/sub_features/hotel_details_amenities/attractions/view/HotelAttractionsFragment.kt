package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view_model.HotelAttractionsState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.attractions.view_model.HotelAttractionsViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HotelAttractionsFragment : AmenitiesFragment<HotelAttractionsState, HotelAttractionsViewModel>() {
    @Composable
    override fun Content() {
        HotelAttractionsView(viewModel)
    }

    override val viewModel: HotelAttractionsViewModel by viewModels()
    private val args: HotelAttractionsFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.getSelectedProperty(confirmationNumber = args.tripId)
    }
}
