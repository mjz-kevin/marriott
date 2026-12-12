package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import android.os.Bundle
import android.view.View
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelRoomRateRestrictedType
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomAttribute
import com.marriott.mrt.v10.features.booking.sub_features.fee_details.view.FeeDetailsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.PhotoFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view.MemberPromptFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view.RateDetailsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view.RateVerificationFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.REVIEW_RESERVATION_PURCHASE_POINTS_SELECTED
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.REVIEW_RESERVATION_TERMINAL_ERROR
import com.marriott.mrt.v10.features.booking.sub_features.room_filter.view.RoomFilterFragment
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.ROOM_LIST_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListEvents
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListOnePageViewModel
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListOnePageViewModel.Companion.REFRESH_ROOM_RATES
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.ROOM_LIST_FRAGMENT_TAG
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.RoomListFragmentDirections
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.RoomsAndGuestsDialogFragment.Companion.ROOMS_AND_GUEST_PRIORITIZED_PROPERTY
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.qrv_corporate.view.RESULT_KEY_QRV_CORPORATE
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResultForEntry
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

private const val PAGE_SOURCE = "Room List"

/**
 * Fragment which contains the UI for Room List screen for RLM redesign
 *
 * https://confluence.marriott.com/pages/viewpage.action?pageId=356567061
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/clbba0v54025v012u6ala9o59/play
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/clalt5xh9013z0128g4rt93w7/play
 */
@AndroidEntryPoint
class RoomListOnePageFragment :
    MarriottBaseViewModelComposableFragmentV2<RoomListOnePageViewModel>() {

    override val viewModel: RoomListOnePageViewModel by viewModels()
    override val pageName = ROOM_LIST_TRACKING_PAGE_NAME

    override fun extendsIntoNavigationBarArea() = true

    @Inject
    lateinit var webController: WebController

    companion object {
        const val STANDARD_CALENDAR_IS_EDIT_MODE = "standardCalendarIsEditMode"
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        RoomListUi().BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    @SuppressWarnings("LongMethod")
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        findNavController().getNavigationResult<List<String>>(
            RoomFilterFragment.ROOM_FILTERS_SELECTED
        )?.observe(viewLifecycleOwner, viewModel::updateFilters)

        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                RoomListEvents.NavigateBack -> navigateBack()
                RoomListEvents.NavigateToStudioRes -> navigateToStudioRes()
                RoomListEvents.NavigateToHotelDetails -> navigateToHotelDetails()
                RoomListEvents.NavigateToRoomDetails -> navigateToRoomDetails()
                RoomListEvents.NavigateToReviewReservation -> navigateToReviewReservation()
                RoomListEvents.NavigateToRateDetails -> navigateToRateDetails()
                RoomListEvents.NavigateToFreeNightAwardsInfo -> navigateToFreeNightAwardsInfo()
                RoomListEvents.NavigateToCustomizeYourStay -> navigateToCustomizeYourStay()
                is RoomListEvents.NavigateToMemberRate -> navigateToMemberRate(
                    isQrvMemberRate = it.isQrvMemberRate,
                    qrvRateType = it.qrvRateType,
                )
                is RoomListEvents.NavigateToQrvRateVerification -> navigateToQrvRateVerification(it.rateType)
                is RoomListEvents.CompleteBookingInBrowser -> navigateToWebView(it.url)
                is RoomListEvents.ShowSnackBarToWebView -> displayCompleteBookingInBrowserSnackBar(
                    url = it.url,
                    message = it.message,
                )
                is RoomListEvents.NavigateToPhotoFragment -> navigateToPhotoFragment(
                    category = it.category,
                    imageUrl = it.imageUrl,
                )
                RoomListEvents.DisplayContinueWithoutPetsDialog -> displayContinueWithoutPetsDialog()
                is RoomListEvents.NavigateToCustomBrandInfo -> navigateToCustomBrandInfo(
                    brandCode = it.brandCode,
                    pageName = it.pageName,
                )

                is RoomListEvents.NavigateToCalendar -> navigateToCalendar()

                is RoomListEvents.NavigateToFlexCalendar -> navigateToFlexCalendar()

                is RoomListEvents.NavigateToRoomsAndGuests -> navigateToRoomsAndGuests()

                is RoomListEvents.NavigateToSpecialRates -> navigateToSpecialRates()

                is RoomListEvents.DisplayError -> displayError(
                    message = it.message,
                    navigateBack = it.navigateBack,
                )

                is RoomListEvents.DisplayMessage -> MRTSnackbar.makeMessageWithUserDismiss(
                    view = requireView(),
                    message = it.message,
                ).show()

                is RoomListEvents.NavigateToFilters -> navigateToFilters(
                    attributes = it.attributes,
                    selectedFilters = it.selectedFilters,
                )

                is RoomListEvents.NavigateToFeeDetails -> navigateToFeeDetails(it.propertyCode)
                is RoomListEvents.DisplayErrorMessage -> displayErrorMessage(
                    errorMessageResId = it.stringResId,
                    navigateBack = it.navigateBack,
                )

                is RoomListEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                    it.isVisible
                )
            }
        }

        refreshRoomsOnReservationError()
        navigationResultListener()
        initFragmentResultListener()
    }

    private fun initFragmentResultListener() {
        findNavController().run {
            getNavigationResultForEntry<Boolean>(R.id.roomListFragment, RESULT_KEY_QRV_CORPORATE)
                ?.observe(viewLifecycleOwner) { success ->
                    getBackStackEntry(R.id.roomListFragment)
                        .savedStateHandle.remove<Boolean>(RESULT_KEY_QRV_CORPORATE)
                    if (success) {
                        MRTSnackbar.makeMessageAutoDismiss(
                            messageResId = R.string.CORPORATE_VERIFIED_SUCCESSFUL_MESSAGE,
                            view = requireActivity().window.decorView,
                        ).addAction(R.string.GENERAL_DISMISS_BUTTON).show()

                        viewModel.forceRefreshRoomsOnError()
                    } else {
                        MRTSnackbar.makeAlertWithUserDismiss(
                            messageResId = R.string.CORPORATE_VERIFIED_FAILED_MESSAGE,
                            view = requireActivity().window.decorView,
                        ).show()
                    }
                }
        }
    }

    /**
     * When a user has an issue with their booking and they agree to fix it,
     * this function takes them to the webview to continue their booking
     * In this instance, they will be navigating back from reservationFragment
     */
    private fun navigationResultListener() {
        if (findNavController().getNavigationResult<Boolean>(
                REVIEW_RESERVATION_PURCHASE_POINTS_SELECTED
            )?.value.getOrFalse()
        ) {
            findNavController().removeNavigationResult<Boolean>(REVIEW_RESERVATION_PURCHASE_POINTS_SELECTED)
            viewModel.openBrowserAndContinueBookingInBrowser()
        }

        if (findNavController().getNavigationResult<Boolean>(
                REVIEW_RESERVATION_TERMINAL_ERROR
            )?.value.getOrFalse()
        ) {
            findNavController().removeNavigationResult<Boolean>(REVIEW_RESERVATION_TERMINAL_ERROR)
            viewModel.forceRefreshRoomsOnError()
        }
    }

    override fun onDestroyView() {
        viewModel.trackAllRoomExposureEnd()
        viewModel.trackIncludeTaxesAndFeesOnLeave()
        super.onDestroyView()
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
            cancelable = false,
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
            R.id.action_roomListFragment_to_hotelDetailsFragment,
            args = bundle,
        )
    }

    private fun navigateToCalendar() {
        val bundle = bundleOf(STANDARD_CALENDAR_IS_EDIT_MODE to true)
        findNavController().navigateSafe(
            resId = R.id.action_roomListFragment_to_searchCalendarDialogFragment,
            args = bundle,
        )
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

    private fun navigateToReviewReservation() {
        findNavController().navigateSafe(R.id.action_roomListFragment_to_reviewReservationFragment)
    }

    private fun navigateToRateDetails() {
        val args = RateDetailsFragmentArgs(isRateListScreen = true)
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.rateDetailsFragment,
            args = args.toBundle(),
        )
    }

    private fun navigateToFreeNightAwardsInfo() {
        findNavController().navigateSafe(R.id.action_roomListFragment_to_freeNightAwardsInfoFragment)
    }

    private fun navigateToCustomizeYourStay() {
        findNavController().navigateSafe(R.id.action_roomListFragment_to_customizeYourStayDialogFragment)
    }

    private fun navigateToMemberRate(
        isQrvMemberRate: Boolean = false,
        qrvRateType: HotelRoomRateRestrictedType? = null,
    ) {
        findNavController().navigateSafeNestedGraph(
            R.id.sign_in,
            R.id.memberPromptFragment,
            MemberPromptFragmentArgs(
                isQrvMemberRate = isQrvMemberRate,
                qrvRateType = qrvRateType ?: HotelRoomRateRestrictedType.NONE,
                pageSource = if (isQrvMemberRate) {
                    "${PAGE_SOURCE}|QRV Login and Join"
                } else {
                    PAGE_SOURCE
                },
            ).toBundle(),
        )
    }

    private fun navigateToQrvRateVerification(rateType: HotelRoomRateRestrictedType) {
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.rateVerificationFragment,
            args = RateVerificationFragmentArgs(
                rateType = rateType,
                pageSource = PAGE_SOURCE,
            ).toBundle(),
        )
    }

    private fun displayCompleteBookingInBrowserSnackBar(url: String, @StringRes message: Int) {
        MRTSnackbar.makeMessageWithUserDismiss(
            requireView(),
            message,
            Snackbar.LENGTH_INDEFINITE,
            dismissOnDetach = true,
        ).apply {
            addAction(R.string.CONTINUE_BUTTON_TITLE) {
                navigateToWebView(url)
                dismiss()
            }
        }.show()
    }

    private fun navigateToWebView(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                RoomListFragmentDirections.actionRoomListFragmentToWebFragment(url),
            )
        }
    }

    private fun navigateToRoomDetails() {
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.roomDetailsFragment,
        )
    }

    private fun navigateToPhotoFragment(category: String?, imageUrl: String) {
        val args = PhotoFragmentArgs(roomType = category, image = imageUrl)
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.photoFragment,
            args = args.toBundle(),
        )
    }

    private fun navigateToFilters(attributes: List<RoomAttribute>, selectedFilters: List<String>) {
        findNavController().navigateSafe(
            RoomListFragmentDirections.actionRoomListFragmentToRoomRatesFilterFragment(
                filterOptions = attributes.toTypedArray(),
                selectedFilters = selectedFilters.toTypedArray(),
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
