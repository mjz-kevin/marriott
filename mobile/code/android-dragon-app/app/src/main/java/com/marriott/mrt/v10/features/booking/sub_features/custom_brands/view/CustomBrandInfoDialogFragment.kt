package com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view

import android.os.Bundle
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model.CustomBrandInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.view_model.CustomBrandInfoViewModel
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.ROOM_LIST_FRAGMENT_TAG
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

/**
 * A bottom sheet fragment used to display information about a custom brand.
 * Standardized to support multiple custom brands.
 */
@AndroidEntryPoint
class CustomBrandInfoDialogFragment :
        MarriottBaseComposeBottomSheetDialogFragment<CustomBrandInfoViewModel>() {

    override val viewModel: CustomBrandInfoViewModel by viewModels()

    private val args: CustomBrandInfoDialogFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        CustomBrandInfoDialogView(viewModel = viewModel)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        viewModel.initializeCustomBrandInfo(args.brandCode, args.pageName, args.showButton)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                CustomBrandInfoEvents.Dismiss -> navigateUp()
                CustomBrandInfoEvents.NavigateToHotelDetails -> navigateToHotelDetails()
            }
        }
    }

    /**
     * Navigate to hotel details and communicate that RoomList was the origin.
     */
    private fun navigateToHotelDetails() {
        findNavController().navigateSafe(
                resId = R.id.action_customBrandInfoDialogFragment_to_hotelDetailsFragment,
                args = bundleOf(HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to ROOM_LIST_FRAGMENT_TAG)
        )
    }
}
