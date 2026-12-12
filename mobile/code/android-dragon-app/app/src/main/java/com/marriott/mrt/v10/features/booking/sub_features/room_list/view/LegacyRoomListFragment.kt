package com.marriott.mrt.v10.features.booking.sub_features.room_list.view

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
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view.FeeDetailsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view.RoomFilterFragment
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.LegacyRoomListViewModel
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.LegacyRoomListViewModel.Companion.REFRESH_ROOM_RATES
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.ROOM_LIST_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListEvents
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.RoomsAndGuestsDialogFragment.Companion.ROOMS_AND_GUEST_PRIORITIZED_PROPERTY
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Fragment which contains the UI for Room List screen for RLM redesign
 *
 * https://confluence.marriott.com/pages/viewpage.action?pageId=356567061
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/clbba0v54025v012u6ala9o59/play
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/clalt5xh9013z0128g4rt93w7/play
 */
@AndroidEntryPoint
class LegacyRoomListFragment :
    MarriottBaseViewModelComposableFragmentV2<LegacyRoomListViewModel>() {

    override val viewModel: LegacyRoomListViewModel by viewModels()
    override val pageName = ROOM_LIST_TRACKING_PAGE_NAME

    companion object {
        const val STANDARD_CALENDAR_IS_EDIT_MODE = "standardCalendarIsEditMode"
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        RoomListUi.BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        findNavController().getNavigationResult<List<String>>(
            RoomFilterFragment.ROOM_FILTERS_SELECTED
        )?.observe(viewLifecycleOwner) { viewModel.updateFilters(it) }

        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                RoomListEvents.NavigateBack -> navigateBack()
                RoomListEvents.NavigateToStudioRes -> navigateToStudioRes()
                RoomListEvents.NavigateToHotelDetails -> navigateToHotelDetails()
                RoomListEvents.NavigateToRoomDetails -> navigateToRoomDetails()
                RoomListEvents.NavigateToRateListPage -> navigateToRateListPage()
                RoomListEvents.DisplayContinueWithoutPetsDialog -> displayContinueWithoutPetsDialog()
                is RoomListEvents.NavigateToCustomBrandInfo -> navigateToCustomBrandInfo(
                    brandCode = it.brandCode,
                    pageName = it.pageName,
                )

                is RoomListEvents.NavigateToCalendar -> navigateToCalendar()

                is RoomListEvents.NavigateToFlexCalendar -> navigateToFlexCalendar()

                is RoomListEvents.NavigateToRoomsAndGuests -> navigateToRoomsAndGuests()

                is RoomListEvents.NavigateToSpecialRates -> navigateToSpecialRates()

                is RoomListEvents.DisplayError -> displayError(it.message, it.navigateBack)
                is RoomListEvents.DisplayMessage -> MRTSnackbar.makeMessageWithUserDismiss(
                    requireView(),
                    it.message
                ).show()

                is RoomListEvents.NavigateToFilters -> navigateToFilters(
                    attributes = it.attributes,
                    selectedFilters = it.selectedFilters,
                )

                is RoomListEvents.NavigateToFeeDetails -> navigateToFeeDetails(it.propertyCode)
                is RoomListEvents.DisplayErrorMessage -> displayErrorMessage(
                    errorMessageResId = it.stringResId,
                    navigateBack = it.navigateBack
                )

                is RoomListEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                    it.isVisible
                )
            }
        }

        refreshRoomsOnReservationError()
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

    private fun displayError(message: String, navigateBack: Boolean) = lifecycleScope.launch {
        MRTSnackbar.makeAlertWithUserDismiss(view ?: return@launch, message).show()
        delay(TimeUnit.SECONDS.toMillis(1L)) // Wait a second for the user to read & smooth navigate.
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

    private fun navigateToHotelDetails() {
        val bundle = bundleOf(HotelDetailsFragment.HOTEL_DETAILS_ORIGIN_NAME to ROOM_LIST_FRAGMENT_TAG)
        findNavController().navigateSafe(
            resId = R.id.action_roomListFragment_to_hotelDetailsFragment,
            args = bundle,
        )
    }

    private fun navigateToCalendar() {
        val bundle = bundleOf(STANDARD_CALENDAR_IS_EDIT_MODE to true)
        findNavController().navigateSafe(R.id.action_roomListFragment_to_searchCalendarDialogFragment, bundle)
    }

    private fun navigateToFlexCalendar() {
        findNavController().navigateSafe(R.id.action_roomListFragment_to_flexBookingCalendarDialogFragment)
    }

    private fun navigateToRoomsAndGuests() {
        val bundle = bundleOf(ROOMS_AND_GUEST_PRIORITIZED_PROPERTY to true)
        findNavController().navigateSafe(
            resId = R.id.action_roomListFragment_to_roomsAndGuestsDialogFragment,
            args = bundle,
        )
    }

    private fun navigateToSpecialRates() {
        findNavController().navigateSafe(R.id.action_roomListFragment_to_specialRatesDialogFragment)
    }

    private fun navigateToRoomDetails() {
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.roomDetailsFragment,
        )
    }

    private fun navigateToRateListPage() {
        findNavController().navigateSafe(
            RoomListFragmentDirections.actionRoomListFragmentToRateListFragment()
        )
    }

    private fun navigateToFilters(attributes: List<RoomAttribute>, selectedFilters: List<String>) {
        findNavController().navigateSafe(
            RoomListFragmentDirections.actionRoomListFragmentToRoomRatesFilterFragment(
                attributes.toTypedArray(),
                selectedFilters.toTypedArray()
            )
        )
    }

    private fun navigateToFeeDetails(propertyId: String) {
        findNavController().navigateSafe(
            resId = R.id.action_roomListFragment_to_feeDetailsDialogFragment,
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
            RoomListFragmentDirections.actionRoomListFragmentToCustomBrandInfoDialogFragment(
                brandCode = brandCode,
                pageName = pageName,
                showButton = true,
            )
        )
    }
}
