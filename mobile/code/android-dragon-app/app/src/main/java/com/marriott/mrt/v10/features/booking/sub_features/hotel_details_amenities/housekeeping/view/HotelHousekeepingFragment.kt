package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.housekeeping.view

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.housekeeping.view_model.HotelHousekeepingState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.housekeeping.view_model.HotelHousekeepingViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HotelHousekeepingFragment : AmenitiesFragment<HotelHousekeepingState, HotelHousekeepingViewModel>() {
    @Composable
    override fun Content() {
        HotelHousekeepingView(viewModel)
    }

    override val viewModel: HotelHousekeepingViewModel by viewModels()
}
