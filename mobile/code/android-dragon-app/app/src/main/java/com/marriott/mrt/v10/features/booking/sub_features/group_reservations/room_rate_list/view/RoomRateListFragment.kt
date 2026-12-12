package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view.FeeDetailsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model.ROOM_LIST_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model.RoomRateListEvents
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model.RoomRateListViewModel
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model.RoomRateListViewModel.Companion.REFRESH_ROOM_RATES
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.PhotoFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view.RateDetailsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.RoomsAndGuestsDialogFragment.Companion.ROOMS_AND_GUEST_PRIORITIZED_PROPERTY
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Fragment which contains the UI for Room List screen for RLM redesign
 *
 * https://confluence.marriott.com/pages/viewpage.action?pageId=356567061
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/clbba0v54025v012u6ala9o59/play
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/clalt5xh9013z0128g4rt93w7/play
 */
@SuppressWarnings("UnusedPrivateProperty")
@AndroidEntryPoint
class RoomRateListFragment : MarriottBaseComposeFragment<RoomRateListViewModel>() {

    override val viewModel: RoomRateListViewModel by viewModels()

    override val pageName = ROOM_LIST_TRACKING_PAGE_NAME

    companion object {
        val TAG: String by lazy { RoomRateListFragment::class.java.simpleName ?: "RoomRateListFragment" }
        const val STANDARD_CALENDAR_IS_EDIT_MODE = "standardCalendarIsEditMode"
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                RoomRateListEvents.NavigateBack -> navigateBack()
                RoomRateListEvents.NavigateToStudioRes -> navigateToStudioRes()
                RoomRateListEvents.NavigateToHotelDetails -> navigateToHotelDetails()
                RoomRateListEvents.NavigateToRoomDetails -> navigateToRoomDetails()
                RoomRateListEvents.NavigateToReviewReservationPage -> navigateToReviewReservationPage()
                RoomRateListEvents.NavigateToRateDetails -> navigateToRateDetails()
                RoomRateListEvents.DisplayContinueWithoutPetsDialog -> displayContinueWithoutPetsDialog()
                is RoomRateListEvents.NavigateToCustomBrandInfo -> navigateToCustomBrandInfo(
                    it.brandCode,
                    it.pageName
                )

                is RoomRateListEvents.NavigateToCalendar -> navigateToCalendar()

                is RoomRateListEvents.NavigateToRoomsAndGuests -> navigateToRoomsAndGuests()

                is RoomRateListEvents.DisplayError -> displayError(it.message, it.navigateBack)
                is RoomRateListEvents.DisplayMessage -> MRTSnackbar.makeMessageWithUserDismiss(
                    requireView(),
                    it.message
                ).show()

                is RoomRateListEvents.NavigateToFeeDetails -> navigateToFeeDetails(it.propertyCode)
                is RoomRateListEvents.DisplayErrorMessage -> displayErrorMessage(
                    errorMessageResId = it.stringResId,
                    navigateBack = it.navigateBack
                )

                is RoomRateListEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                    it.isVisible
                )

                is RoomRateListEvents.NavigateToPhotoFragment -> navigateToPhotoFragment(
                    it.category,
                    it.imageUrl
                )

            }
        }

        refreshRoomsOnReservationError()
    }

    @Composable
    override fun Content() {
        RoomRateListView(
            viewModel = viewModel
        )
    }

    private fun refreshRoomsOnReservationError() {
        if (findNavController().getNavigationResult<Boolean>(
                REFRESH_ROOM_RATES
            )?.value.getOrFalse()
        ) {
            findNavController().removeNavigationResult<Boolean>(REFRESH_ROOM_RATES)
            viewModel.forceRefreshRoomsOnError()
        }
    }

    @SuppressWarnings("MagicNumber", "UnusedParameter")
    private fun displayError(message: String, navigateBack: Boolean) = lifecycleScope.launch {
        MRTSnackbar.makeAlertWithUserDismiss(requireView(), message).show()
        delay(1000) // Wait a second for the user to read & smooth navigate.
        if (navigateBack) {
            navigateBack()
        }
    }

    private fun displayContinueWithoutPetsDialog() {
        context?.simpleDialog(
            title = R.string.ROOM_LIST_CONTINUE_WITHOUT_PETS_TITLE,
            body = R.string.ROOM_LIST_CONTINUE_WITHOUT_PETS_BODY,
            positive = R.string.CONTINUE_BUTTON_TITLE,
            negative = R.string.GENERAL_GO_BACK_TITLE,
            cancelable = false
        ) {
            when (it) {
                DialogSelection.Positive -> {
                    viewModel.removePetsFromBooking()
                }

                DialogSelection.Negative -> {
                    navigateBack()
                }

                else -> Unit
            }
        }
    }

    private fun navigateToPhotoFragment(category: String?, imageUrl: String) {
        val args = PhotoFragmentArgs(roomType = category, image = imageUrl)
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.photoFragment,
            args = args.toBundle()
        )
    }

    private fun navigateToHotelDetails() {
        val bundle = bundleOf(HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to TAG)
        findNavController().navigateSafe(
            R.id.action_roomRateListFragment_to_hotelDetailsFragment,
            args = bundle
        )
    }

    private fun navigateToCalendar() {
        val bundle = bundleOf(STANDARD_CALENDAR_IS_EDIT_MODE to true)
        findNavController().navigateSafe(R.id.action_roomRateListFragment_to_searchCalendarDialogFragment, bundle)
    }

    private fun navigateToRoomsAndGuests() {
        val bundle = bundleOf(ROOMS_AND_GUEST_PRIORITIZED_PROPERTY to true)
        findNavController().navigateSafe(
            R.id.action_roomRateListFragment_to_roomsAndGuestsDialogFragment,
            bundle
        )
    }

    private fun navigateToRoomDetails() {
        findNavController().navigateSafeNestedGraph(
            R.id.shared_booking_10,
            R.id.roomDetailsFragment
        )
    }

    private fun navigateToReviewReservationPage() {
        findNavController().navigateSafe(R.id.action_roomRateListFragment_to_reviewReservationFragment)
    }

    private fun navigateToRateDetails() {
        val args = RateDetailsFragmentArgs(isRateListScreen = true)
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.rateDetailsFragment,
            args = args.toBundle()
        )
    }

    private fun navigateToFeeDetails(propertyId: String) {
        findNavController().navigateSafe(
            resId = R.id.action_roomRateListFragment_to_feeDetailsDialogFragment,
            args = FeeDetailsFragmentArgs(
                propertyId = propertyId
            ).toBundle()
        )
    }

    /**
     * This function navigates to Studio Res BottomSheet
     */
    private fun navigateToStudioRes() {
        findNavController().navigateSafe(R.id.studioResDialogFragment)
    }

    /**
     * Navigates to the custom brand info bottom sheet
     */
    private fun navigateToCustomBrandInfo(brandCode: String, pageName: String) {
        findNavController().navigateSafe(
            RoomRateListFragmentDirections.actionRoomRateListFragmentToCustomBrandInfoDialogFragment(
                brandCode,
                pageName,
                true
            )
        )
    }
}
