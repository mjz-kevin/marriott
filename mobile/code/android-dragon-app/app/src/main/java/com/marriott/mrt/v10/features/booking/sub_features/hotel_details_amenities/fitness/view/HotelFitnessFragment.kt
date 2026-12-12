package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view_model.HotelFitnessState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.fitness.view_model.HotelFitnessViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HotelFitnessFragment : AmenitiesFragment<HotelFitnessState, HotelFitnessViewModel>() {
    @Composable
    override fun Content() {
        HotelFitnessView(viewModel)
    }

    override val viewModel: HotelFitnessViewModel by viewModels()
    private val args: HotelFitnessFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.getSelectedProperty(confirmationNumber = args.tripId)
    }
}
