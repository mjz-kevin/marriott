package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view

import android.os.Bundle
import android.view.View
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.repositories.booking.BookingDeepLinkBuilder
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view.HotelDetailsFragment
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details_photos.photo.view.PhotoFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view.MemberPromptFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.room_details.view.RoomDetailsFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel.Companion.CANCELED_TAB_POSITION
import com.marriott.mrt.v10.features.trips.sub_features.nua.view.NUARequestFlowFragment
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.RESERVATION_DETAILS_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ResDetailsEvents
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ResDetailsEvents.ResDetailsNavEvents
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.ReservationDetailsViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class ReservationDetailsFragment :
    MarriottBaseComposeFragment<ReservationDetailsViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val pageName = RESERVATION_DETAILS_TRACKING_PAGE_NAME

    override val viewModel: ReservationDetailsViewModel by viewModels()

    private val args: ReservationDetailsFragmentArgs by navArgs()

    companion object {
        const val RESERVATION_DETAILS_CONFIRMATION_NUMBER = "tripId"
    }

    @Composable
    override fun Content() {
        ReservationDetailsView(viewModel)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(
                orderId = args.orderId,
                confirmationNumber = args.tripId,
                startDate = args.startDate,
                endDate = args.endDate,
                itemId = args.itemId,
                propertyCode = args.propertyCode
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModelEvents()
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    private fun observeViewModelEvents() = viewModel.observeEvents(lifecycleScope) { event ->
        when (event) {
            is ResDetailsNavEvents -> handleNavEvents(event)
            ResDetailsEvents.NavigateBackEvent -> navigateBack()
            ResDetailsEvents.LoadUpgradeOptionsWithViewScope -> loadUpgradeOptionsWithViewScope()
            is ResDetailsEvents.DisplayToast -> displayToast(event.message, event.isError)
            is ResDetailsEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                    event.isVisible
            )
            is ResDetailsEvents.DisplaySummaryOfChargesMessageDialog -> navigateToSummaryOfChargesDialog(
                    event.tripId
            )
            is ResDetailsEvents.DisplayErrorMessage -> displayErrorMessage(
                    isCancellationMessage = event.isCancellationMessage,
                    phoneNumber = event.phoneNumber
            )
            is ResDetailsEvents.DisplayModifyBookingConfirmationDialog -> showModifyBookingConfirmationDialog(
                    event.message
            )
        }
    }

    private fun handleNavEvents(event: ResDetailsNavEvents) {
        when (event) {
            ResDetailsNavEvents.NavigateToCancelledTripsTab -> navigateToCancelledTab()
            is ResDetailsNavEvents.NavigateToWeb -> navigateToWeb(event.url)
            is ResDetailsNavEvents.NavigateToCoBrandWebView -> startCoBrandWebView(event.url)
            is ResDetailsNavEvents.NavigateToRoomDetails -> navigateToRoomDetails(event.tripId)
            is ResDetailsNavEvents.NavigateToNUARequest -> navigateToNUARequest(event.tripId)
            is ResDetailsNavEvents.NavigateToDialer -> safeNavigateToDialer(event.phoneNumber)
            is ResDetailsNavEvents.NavigateToHotelDetail -> navigateToHotelDetail(
                    event.propertyCode
            )
            is ResDetailsNavEvents.NavigateToModifyBooking -> navigateToModifyBooking(event.tripId)
            is ResDetailsNavEvents.NavigateToModifyPayment -> navigateToModifyPayment(event.tripId)
            is ResDetailsNavEvents.NavigateToCurrentTripsTab -> navigateToCurrentTripsScreen(
                    event.message
            )

            is ResDetailsNavEvents.NavigateToMemberPrompt -> navigateToMemberPrompt(
                    event.prefillJoinUserInfo
            )

            is ResDetailsNavEvents.NavigateToRoomUpgrade -> navigateToRoomUpgrade(
                    event.tripId,
                    event.propertyCode
            )

            is ResDetailsNavEvents.NavigateToCustomizeYourStay -> navigateToCustomizeYourStay(
                    event.tripId,
                    event.brandCode,
                    event.propertyCode
            )
            is ResDetailsNavEvents.NavigateToCancellationConfirmationDialog -> {
                showCancelReservationConfirmationDialog(event.message, event.title) {
                    viewModel.onCancelReservationConfirmed()
                }
            }

            is ResDetailsNavEvents.NavigateToCancellationFeeDialog -> {
                showCancellationFeeDialog(event.fee, event.currency) {
                    viewModel.onCancellationFeeConfirmed()
                }
            }

            is ResDetailsNavEvents.NavigateToPhotoFragment -> navigateToPhotoFragment(
                    roomType = event.roomType,
                    imageUrl = event.imageUrl,
                    propertyCode = event.propertyCode,
                    propertyName = event.propertyName
            )
        }
    }

    /**
     * Displays a toast message with an action button to dismiss.
     *
     * @param message the message.
     * @param isError if the message should be shown in the style of an error
     */
    private fun displayToast(message: String, isError: Boolean) {
        if (isError) {
            showAlertSnackbarWithUserDismiss(message)
        } else {
            showMessageSnackbarWithUserDismiss(message)
        }
    }

    private fun navigateToRoomDetails(tripId: String) = findNavController()
            .navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_booking_10,
                    resId = R.id.roomDetailsFragment,
                    args = RoomDetailsFragmentArgs(tripId = tripId).toBundle()
            )

    private fun navigateToMemberPrompt(prefillInfo: PrefillJoinUserInfo?) = findNavController()
            .navigateSafeNestedGraph(
                    nestedGraphId = R.id.sign_in,
                    resId = R.id.memberPromptFragment,
                    args = MemberPromptFragmentArgs(
                            title = getString(R.string.RESERVATION_DETAILS_MEMBER_PROMPT_TITLE),
                            body = getString(R.string.RESERVATION_CONFIRMATION_MEMBER_PROMPT_BODY),
                            prefillJoinUserInfo = prefillInfo
                    ).toBundle()
            )

    private fun navigateToModifyPayment(tripId: String) = startActivity(
            MRTNavigationBuilder(
                    R.navigation.home_10,
                    R.id.selectPaymentInfoFragment
            ).addExtras(
                    bundleOf(BookingDeepLinkBuilder.BOOKING_DEEP_LINK_TRIP_ID to tripId)
            ).buildIntent(context)
    )

    private fun navigateToNUARequest(confirmationNumber: String) {
        val bundle = bundleOf(
                NUARequestFlowFragment.NUA_REQUEST_TRIP_ID to confirmationNumber,
                NUARequestFlowFragment.NUA_REQUEST_IS_EDIT to false,
                NUARequestFlowFragment.NUA_REQUEST_TO_TRIP_UPDATE_ON_SUCCESS to true
        )
        findNavController().navigateSafeNestedGraph(
                args = bundle,
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.nuaRequestFlowFragment
        )
    }

    private fun navigateToRoomUpgrade(tripId: String, propertyCode: String) {
        val action =
                ReservationDetailsFragmentDirections.actionReservationDetailsFragmentToRoomUpgradeFragment(
                        tripId = tripId,
                        propertyCode = propertyCode
                )
        findNavController().navigateSafe(action)
    }

    private fun loadUpgradeOptionsWithViewScope() = viewLifecycleOwner.lifecycleScope.launch {
        viewModel.loadUpgradeOptions()
    }

    private fun navigateToPhotoFragment(
            roomType: String,
            imageUrl: String,
            propertyCode: String,
            propertyName: String?
    ) = findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.photoFragment,
            args = PhotoFragmentArgs(
                    roomType = roomType,
                    image = imageUrl,
                    propertyCode = propertyCode,
                    propertyName = propertyName
            ).toBundle()
    )

    private fun navigateToSummaryOfChargesDialog(tripId: String) = findNavController()
            .navigateSafe(
                    ReservationDetailsFragmentDirections
                            .actionReservationDetailsFragmentToChargeSummaryFragment(
                                    tripId = tripId
                            )
            )

    /**
     * For showing the toast error message
     * @param isCancellationMessage to determine if this error message is for Cancellation or Trip Attaching
     */
    private fun displayErrorMessage(
            isCancellationMessage: Boolean,
            phoneNumber: String,
    ) {
        val errorMessage = if (isCancellationMessage) {
            getString(R.string.CANCEL_TRIP_ERROR_MESSAGE)
        } else {
            String.format(getString(R.string.RESERVATION_ATTACH_FAILED_ERROR_MESSAGE), phoneNumber)
        }

        val callActionButtonText = if (isCancellationMessage) {
            R.string.PAST_TRIPS_CALL_HOTEL
        } else {
            R.string.CALL_CUSTOMER_CARE_TEXT
        }

        showAlertSnackbarWithUserDismiss(errorMessage, duration = SnackbarDuration.Indefinite, additionalAction = SnackbarAction(getString(callActionButtonText), action = {
                    safeNavigateToDialer(phoneNumber)
                }))
    }

    private fun showModifyBookingConfirmationDialog(message: String) = context?.simpleDialog(
            title = getString(R.string.MODIFY_RESERVATION_ALERT_TITLE),
            body = message,
            positive = getString(R.string.RESERVATION_REVIEW_ALERT_CHANGE_ROOM_BUTTON_TITLE),
            negative = getString(R.string.GENERAL_DISMISS_BUTTON)
    ) { dialogSelection ->
        if (DialogSelection.Positive == dialogSelection) {
            viewModel.onConfirmModifyTrip()
        }
    }

    private fun navigateToModifyBooking(tripId: String) = startActivity(
            MRTNavigationBuilder(
                    R.navigation.home_10,
                    R.id.roomListFragment
            ).addExtras(
                    bundleOf(BookingDeepLinkBuilder.BOOKING_DEEP_LINK_TRIP_ID to tripId)
            ).buildIntent(context)
    )

    private fun navigateToHotelDetail(propertyCode: String) = startActivity(
            MRTNavigationBuilder(
                    R.navigation.home_10,
                    R.id.hotelDetailsFragment
            ).addExtras(
                    bundleOf(HotelDetailsFragment.HOTEL_DETAILS_PROPERTY_CODE to propertyCode)
            ).buildIntent(context)
    )

    private fun navigateToWeb(url: String) = webController.openWeb(urlStr = url, fragment = this)

    private fun navigateToCurrentTripsScreen(showSuccessMessage: String?) {
        findNavController().navigateSafe(R.id.action_reservationDetailsFragment_to_tripsFragment)
        showSuccessMessage?.let {
            showMessageSnackbarWithUserDismiss(it)
        }
    }

    private fun navigateToCancelledTab() = findNavController().navigateSafe(
            ReservationDetailsFragmentDirections.actionReservationDetailsFragmentToTripsFragment(
                    tripsPage = CANCELED_TAB_POSITION
            )
    )

    /**
     * Check if url is a deeplink if not navigate to the CoBrandWebFragment
     */
    private fun startCoBrandWebView(url: String) = webController.openWeb(
            urlStr = url,
            activity = activity,
            useChromeTab = false
    ) {
        findNavController().navigateSafe(
                ReservationDetailsFragmentDirections.actionReservationDetailsFragmentToCoBrandWebFragment(
                        webUrl = url
                )
        )
    }

    /**
     * Shows the initial cancel reservation confirmation dialog message.
     */
    private fun showCancelReservationConfirmationDialog(
            body: String,
            title: String,
            cancelConfirmedAction: () -> Unit
    ) {
        context?.simpleDialog(
                title = title,
                body = body,
                positive = getString(R.string.RESERVATION_REVIEW_ALERT_CHANGE_ROOM_BUTTON_TITLE),
                negative = getString(R.string.GENERAL_DISMISS_BUTTON)
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive ->
                    cancelConfirmedAction()

                DialogSelection.Negative -> {
                }

                DialogSelection.Cancel -> {
                }
            }
        }
    }

    /**
     * Shows cancellation fee dialog message to confirm the fee prior to
     * finalizing the cancellation
     */
    private fun showCancellationFeeDialog(
            fee: Double,
            currency: String,
            cancellationFeeConfirmedAction: () -> Unit
    ) = context?.simpleDialog(
            title = getString(R.string.CANCEL_TRIP_WITH_FEE_TITLE),
            body = getString(R.string.CANCEL_TRIP_WITH_FEE, fee.toString(), currency),
            positive = getString(R.string.ACCEPT_BUTTON_TITLE),
            negative = getString(R.string.GENERAL_DISMISS_BUTTON)
    ) { dialogSelection ->
        when (dialogSelection) {
            DialogSelection.Positive ->
                cancellationFeeConfirmedAction()

            DialogSelection.Negative,
            DialogSelection.Cancel -> {
            }
        }
    }

    private fun navigateToCustomizeYourStay(
            tripId: String,
            brandCode: String,
            propertyCode: String
    ) = findNavController().navigateSafe(
            ReservationDetailsFragmentDirections
                    .actionReservationDetailsFragmentToCustomizeYourStayFragment(
                            tripId = tripId,
                            brandCode = brandCode,
                            propertyCode = propertyCode
                    )
    )

}
