package com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.view

import android.os.Bundle
import android.view.View
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.TripsFragmentReservationDetailsOld10Binding
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewDataBindingFragment
import com.marriott.mrt.v10.core.persistence.models.join.PrefillJoinUserInfo
import com.marriott.mrt.v10.core.repositories.booking.BookingDeepLinkBuilder.Companion.BOOKING_DEEP_LINK_TRIP_ID
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.booking.sub_features.member_prompt.view.MemberPromptFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view.RateDetailsFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.home.view_model.TripsViewModel.Companion.CANCELED_TAB_POSITION
import com.marriott.mrt.v10.features.trips.sub_features.nua.view.NUARequestFlowFragment
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view_model.RESERVATION_DETAILS_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.view_model.ReservationDetailsEvents
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details_legacy.view_model.ReservationDetailsViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
@Deprecated("Use the ReservationDetailsFragment under the reservation_details package.")
class ReservationDetailsFragment :
    MarriottBaseViewDataBindingFragment<TripsFragmentReservationDetailsOld10Binding, ReservationDetailsViewModel>() {

    @Inject
    lateinit var webController: WebController

    override val pageName = RESERVATION_DETAILS_TRACKING_PAGE_NAME

    override val viewModel: ReservationDetailsViewModel by viewModels()

    private val args: ReservationDetailsFragmentArgs by navArgs()

    companion object {
        const val RESERVATION_DETAILS_CONFIRMATION_NUMBER = "tripId"
    }

    override fun bindingInflater(): Inflater<TripsFragmentReservationDetailsOld10Binding> {
        return TripsFragmentReservationDetailsOld10Binding::inflate
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(
                confirmationNumber = args.tripId,
                orderId = args.orderId,
                startDate = args.startDate,
                endDate = args.endDate,
                itemId = args.itemId,
                propertyCode = args.propertyCode
        )
    }

    @Suppress("LongMethod")
    private fun observeViewModelEvents() {
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                ReservationDetailsEvents.NavigateBackEvent -> navigateBack()
                is ReservationDetailsEvents.NavigateToMemberPrompt -> navigateToMemberPrompt(
                        event.prefillJoinUserInfo
                )
                is ReservationDetailsEvents.NavigateToTrips -> navigateToTripsScreen(event.message)
                is ReservationDetailsEvents.NavigateToModifyBookingDialog ->
                    showModifyOrCancelReservationConfirmationDialog(
                        title = R.string.MODIFY_RESERVATION_ALERT_TITLE,
                        body = R.string.MODIFY_RESERVATION_CONFIRMATION_DIALOG_BODY
                    ) { navigateToModifyBooking(event.confirmationNumber) }

                is ReservationDetailsEvents.NavigateToModifyOrCancelGroupBookingDialog ->
                    showModifyOrCancelReservationConfirmationDialog(
                        title = event.title,
                        body = event.body
                    ) { startPhoneCallIntent(event.propertyPhoneNumber) }
                is ReservationDetailsEvents.NavigateToModifyPayment ->
                    navigateToModifyPayment(event.confirmationNumber)
                is ReservationDetailsEvents.NavigateToRateDetailsDialog ->
                    navigateToRateDetailsDialogFragment(event.confirmationNumber)
                is ReservationDetailsEvents.NavigateToNUARequest ->
                    navigateToNUARequest(event.tripId)
                ReservationDetailsEvents.NavigateToRoomList -> navigateToRoomList()
                is ReservationDetailsEvents.NavigateToCancellationConfirmationDialog ->
                    // Initial cancellation confirmation
                    showCancelReservationConfirmationDialog(event.message, event.title) {
                        viewModel.onCancelReservationConfirmed()
                    }

                is ReservationDetailsEvents.NavigateToCancellationFeeDialog ->
                    // Confirm the fee before finalizing the cancellation
                    showCancellationFeeDialog(event.fee, event.currency) {
                        viewModel.onCancellationFeeConfirmed()
                    }

                is ReservationDetailsEvents.NavigateToCancelSomeRoomsConfirmationDialog ->
                    // Confirm cancelling some rooms
                    showCancelSomeRoomsConfirmationDialog {
                        navigateToWeb(event.url)
                    }
                is ReservationDetailsEvents.NavigateToCancelledTripsTab -> navigateToCancelledTab()
                is ReservationDetailsEvents.DisplayErrorMessage -> displayErrorMessage(
                        isCancellationMessage = event.isCancellationMessage,
                        phoneNumber = event.phoneNumber
                )
                is ReservationDetailsEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        event.isVisible
                )
                is ReservationDetailsEvents.DisplayToast -> displayToast(event.message)
                is ReservationDetailsEvents.DisplayError -> displayErrorMessage(event.message)
                is ReservationDetailsEvents.NavigateToWeb -> navigateToWeb(event.url)
                is ReservationDetailsEvents.NavigateToPhoneCall -> startPhoneCallIntent(
                        event.phoneNumber
                )
                is ReservationDetailsEvents.NavigateToCoBrandWebView -> startCoBrandWebView(
                        event.url
                )
                is ReservationDetailsEvents.NavigateToPetPolicyInfo -> navigateToPetPolicyInfo(
                        event.propertyId
                )
            }
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeViewModelEvents()
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    private fun showModifyOrCancelReservationConfirmationDialog(title: Int, body: Int, action: () -> Unit) {
        context?.simpleDialog(
            title = title,
            body = body,
            positive = R.string.RESERVATION_REVIEW_ALERT_CHANGE_ROOM_BUTTON_TITLE,
            negative = R.string.GENERAL_DISMISS_BUTTON
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive ->
                    action()

                DialogSelection.Negative -> {
                }

                DialogSelection.Cancel -> {
                }
            }
        }
    }

    private fun navigateToModifyBooking(tripId: String) {
        val bundle = bundleOf(BOOKING_DEEP_LINK_TRIP_ID to tripId)
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.roomListFragment
                ).addExtras(bundle).buildIntent(context)
        )
    }

    private fun navigateToModifyPayment(tripId: String) {
        val bundle = bundleOf(BOOKING_DEEP_LINK_TRIP_ID to tripId)
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.selectPaymentInfoFragment
                ).addExtras(bundle).buildIntent(context)
        )
    }

    private fun navigateToRateDetailsDialogFragment(confirmationNumber: String) {
        val args = RateDetailsFragmentArgs(tripId = confirmationNumber)
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.rateDetailsFragment,
                args = args.toBundle()
        )
    }

    private fun navigateToNUARequest(tripId: String) {
        val bundle = bundleOf(
                NUARequestFlowFragment.NUA_REQUEST_TRIP_ID to tripId,
                NUARequestFlowFragment.NUA_REQUEST_IS_EDIT to false,
                NUARequestFlowFragment.NUA_REQUEST_TO_TRIP_UPDATE_ON_SUCCESS to true
        )
        findNavController().navigateSafeNestedGraph(
                args = bundle,
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.nuaRequestFlowFragment
        )
    }

    private fun navigateToRoomList() {
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.roomListFragment
                ).buildIntent(context)
        )
    }

    private fun navigateToWeb(url: String) {
        webController.openWeb(urlStr = url, fragment = this)
    }

    private fun navigateToCancelledTab() {
        val action =
                ReservationDetailsFragmentDirections.actionReservationDetailsFragmentToTripsFragment(
                        tripsPage = CANCELED_TAB_POSITION
                )
        findNavController().navigateSafe(action)
    }

    private fun navigateToTripsScreen(showSuccessMessage: String?) {
        findNavController().navigateSafe(R.id.action_reservationDetailsFragment_to_tripsFragment)
        showSuccessMessage?.let {
            MRTSnackbar.makeMessageWithUserDismiss(binding.root, it, respectAnchor = false).show()
        }
    }

    private fun startPhoneCallIntent(phoneNumber: String) {
        safeNavigateToDialer(phoneNumber)
    }

    /**
     * Shows cancel reservation confirmation dialog message.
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
     * Shows cancellation fee dialog message.
     */
    private fun showCancellationFeeDialog(
            fee: Double,
        currency: String,
        cancellationFeeConfirmedAction: () -> Unit
    ) {
        context?.simpleDialog(
                title = getString(R.string.CANCEL_TRIP_WITH_FEE_TITLE),
                body = getString(R.string.CANCEL_TRIP_WITH_FEE, fee.toString(), currency),
                positive = getString(R.string.ACCEPT_BUTTON_TITLE),
                negative = getString(R.string.GENERAL_DISMISS_BUTTON)
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive ->
                    cancellationFeeConfirmedAction()

                DialogSelection.Negative -> {
                }

                DialogSelection.Cancel -> {
                }
            }
        }
    }

    /**
     * Shows cancel some rooms confirmation dialog message.
     */
    private fun showCancelSomeRoomsConfirmationDialog(cancelSomeRoomsAction: () -> Unit) {
        context?.simpleDialog(
                title = R.string.RESERVATION_CANCELLATION_PARTIAL_ROOMS_DIALOG_TITLE,
                body = R.string.CANCEL_SOME_ROOMS_ON_MCOM_BODY,
                positive = R.string.RESERVATION_REVIEW_ALERT_CHANGE_ROOM_BUTTON_TITLE,
                negative = R.string.GENERAL_DISMISS_BUTTON
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive ->
                    cancelSomeRoomsAction()

                DialogSelection.Negative -> {
                }

                DialogSelection.Cancel -> {
                }
            }
        }
    }

    /**
     * Displays a toast message with an action button to dismiss.
     *
     * @param message the message.
     */
    private fun displayToast(message: String) {
        MRTSnackbar.makeMessageWithUserDismiss(requireView(), message).show()
    }

    private fun navigateToMemberPrompt(prefillJoinUserInfo: PrefillJoinUserInfo?) {
        val args = MemberPromptFragmentArgs(
                title = getString(R.string.RESERVATION_DETAILS_MEMBER_PROMPT_TITLE),
                body = getString(R.string.RESERVATION_CONFIRMATION_MEMBER_PROMPT_BODY),
                prefillJoinUserInfo = prefillJoinUserInfo
        )
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.sign_in,
                resId = R.id.memberPromptFragment,
                args = args.toBundle()
        )
    }

    /**
     * Check if url is a deeplink if not navigate to the CoBrandWebFragment
     */
    private fun startCoBrandWebView(url: String) {
        webController.openWeb(urlStr = url, activity = activity, useChromeTab = false) {
            findNavController().navigateSafe(
                    ReservationDetailsFragmentDirections.actionReservationDetailsFragmentToCoBrandWebFragment(
                            webUrl = url
                    )
            )
        }
    }

    private fun navigateToPetPolicyInfo(propertyCode: String) {
        findNavController().navigateSafe(
                ReservationDetailsFragmentDirections.actionReservationDetailsFragmentToPetPolicyInfoFragment(
                        propertyCode
                )
        )
    }

    /**
     * For showing the toast error message
     *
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

        MRTSnackbar.makeAlertWithUserDismiss(requireView(), errorMessage)
                .addAction(callActionButtonText) {
                    safeNavigateToDialer(phoneNumber)
                }.show()
    }
}
