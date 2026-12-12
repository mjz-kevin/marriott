package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility.view

import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility.view_model.HotelAccessibilityState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.accessibility.view_model.HotelAccessibilityViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesFragment
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HotelAccessibilityFragment : AmenitiesFragment<HotelAccessibilityState, HotelAccessibilityViewModel>() {

    override val viewModel: HotelAccessibilityViewModel by viewModels()

    @Composable
    override fun Content() {
        HotelAccessibilityView(viewModel)
    }
}
