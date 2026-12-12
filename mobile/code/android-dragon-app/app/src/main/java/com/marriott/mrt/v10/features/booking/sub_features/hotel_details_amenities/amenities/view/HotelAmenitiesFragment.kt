package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model.HotelAmenitiesState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.amenities.view_model.HotelAmenitiesViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HotelAmenitiesFragment : AmenitiesFragment<HotelAmenitiesState, HotelAmenitiesViewModel>() {

    private val args: HotelAmenitiesFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        HotelAmenitiesView(viewModel)
    }

    override val viewModel: HotelAmenitiesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initializeHotelAmenities(
                confirmationNumber = args.tripId,
                propertyCode = args.propertyCode,
        )
    }
}
