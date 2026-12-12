package com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.view

import android.os.Bundle
import android.view.View
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.components.generic_adapter.GenericSectionDecorator
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentRoomUpgrade10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.PhotoFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view.RoomDetailsFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.view_model.RoomUpgradeEvents
import com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.view_model.RoomUpgradeViewModel
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class RoomUpgradeFragment :
    MarriottBaseViewDataBindingFragment<TripsFragmentRoomUpgrade10Binding, RoomUpgradeViewModel>() {
    private val args: RoomUpgradeFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.setTripInfo(
                tripId = args.tripId,
                propertyCode = args.propertyCode
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.roomUpgradeRecyclerView.addItemDecoration(GenericSectionDecorator(false))
        observeViewModelEvents()
    }

    override fun bindingInflater(): Inflater<TripsFragmentRoomUpgrade10Binding> =
            TripsFragmentRoomUpgrade10Binding::inflate

    override val viewModel: RoomUpgradeViewModel by viewModels()

    override fun getSignInDestinationId() = R.id.tripsSignedOutFragment

    private fun observeViewModelEvents() = viewModel.observeEvents(
            viewLifecycleOwner.lifecycle
    ) { event ->
        when (event) {
            is RoomUpgradeEvents.BackPressed -> navigateBack()

            is RoomUpgradeEvents.LoadRoomUpgradeOptions -> loadRoomUpgradeWithViewScope()

            is RoomUpgradeEvents.NavigateToReviewReservation -> navigateToReviewReservation()

            is RoomUpgradeEvents.DisplayError -> displayErrorMessage(errorMessage = event.message)

            is RoomUpgradeEvents.NavigateToRoomDetails -> navigateToRoomDetails(
                    tripId = event.tripId,
                    propertyCode = event.propertyCode,
                    roomTypeId = event.roomType
            )

            is RoomUpgradeEvents.NavigateToPhotoFragment -> navigateToPhotoFragment(
                    roomType = event.roomType,
                    imageUrl = event.imageUrl,
                    propertyCode = event.propertyCode,
                    propertyName = event.propertyName
            )
        }
    }

    private fun loadRoomUpgradeWithViewScope() = viewLifecycleOwner.lifecycleScope.launch {
        viewModel.loadRoomUpgradeOptions()
    }

    private fun navigateToRoomDetails(
            tripId: String? = null,
            propertyCode: String? = null,
            roomTypeId: String? = null
    ) {
        val args = RoomDetailsFragmentArgs(
                tripId = tripId,
                propertyCode = propertyCode,
                roomTypeId = roomTypeId
        )
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.roomDetailsFragment,
                args = args.toBundle()
        )
    }

    private fun navigateToPhotoFragment(
            roomType: String,
            imageUrl: String,
            propertyCode: String,
            propertyName: String?
    ) {
        val args = PhotoFragmentArgs(
                roomType = roomType,
                image = imageUrl,
                propertyCode = propertyCode,
                propertyName = propertyName
        )
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.photoFragment,
                args = args.toBundle()
        )
    }

    /**
     * Navigates to Review Reservation screen in booking flow.
     */
    private fun navigateToReviewReservation() {
        //Required params are added to booking object before calling this function
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.reviewReservationFragment
                ).buildIntent(context)
        )
    }
}
