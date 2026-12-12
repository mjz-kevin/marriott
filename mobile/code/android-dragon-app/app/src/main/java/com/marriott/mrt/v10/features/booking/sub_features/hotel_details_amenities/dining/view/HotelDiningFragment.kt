package com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view.AmenitiesFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.common.view_model.HotelAmenitiesEvents
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.HotelDiningState
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_amenities.dining.view_model.HotelDiningViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HotelDiningFragment : AmenitiesFragment<HotelDiningState, HotelDiningViewModel>() {

    private val args: HotelDiningFragmentArgs by navArgs()

    override val viewModel: HotelDiningViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.initializeHotelDining(
                confirmationNumber = args.tripId,
                propertyCode = args.propertyCode,
                originPageName = args.originPageName
        )
    }

    @Composable
    override fun Content() {
        HotelDiningView(viewModel)
    }

    override fun observeEvents() = viewModel.observeEvents(lifecycleScope) { event ->
        when (event) {
            is HotelAmenitiesEvents.NavigateBack -> navigateBack()
            is HotelAmenitiesEvents.NavigateToDialer -> safeNavigateToDialer(event.phoneNumber)
            is HotelAmenitiesEvents.NavigateToWebView -> startWebView(event.url)
            is HotelAmenitiesEvents.DisplayErrorMessage -> displayErrorMessage {
                viewModel.getSelectedProperty(
                        args.propertyCode
                )
            }

            is HotelAmenitiesEvents.NavigateToAmenityDetails -> navigateToDiningDetails(
                    propertyId = event.propertyCode,
                    diningId = event.id,
                    originPageName = event.originPageName
            )
        }
    }

    private fun navigateToDiningDetails(
            propertyId: String,
            diningId: String,
            originPageName: String?
    ) {
        findNavController().navigateSafe(
                HotelDiningFragmentDirections.actionHotelDiningToHotelDiningDetailsFragment(
                        propertyCode = propertyId,
                        diningId = diningId,
                        originPageName = originPageName
                )
        )
    }
}
