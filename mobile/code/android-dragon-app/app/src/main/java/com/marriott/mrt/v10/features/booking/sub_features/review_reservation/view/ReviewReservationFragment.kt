package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view

import android.os.Bundle
import android.view.View
import androidx.annotation.IdRes
import androidx.annotation.StringRes
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.v10.core.android_components.view.ComposeSnackbarHostProvider
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.util.ADAUtils
import com.marriott.mrt.v10.features.booking.sub_features.rate_details.view.RateDetailsFragmentArgs
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.REVIEW_RESERVATION_TRACKING_PAGE_NAME
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.DisplayCoBrandCardAddedMessage
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.DisplayErrorMessage
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.DisplayFullScreenProgressLoader
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.DisplayNotificationMessage
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateBack
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToAddPaymentInformation
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToCancelChangesDialog
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToEligibleAwards
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToFreeNightAwardsInfo
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToGuestInfo
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToInstantCreditCardOffer
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToModifyDateRangeConfirmationDialog
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToModifyRoomsAndGuestConfirmationDialog
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToModifyRoomsAndRatesDialog
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToPetPolicyInfo
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToRateDetails
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToReservationConfirmation
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToRoomPreferences
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToSelectPaymentInformation
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToTermsAndConditions
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationEvents.NavigateToWebView
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewModel
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view_model.ReviewReservationViewOrder
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.RoomsAndGuestsDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view.ReservationDetailsFragment
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.features.web.cobrand.view.CoBrandWebFragment
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Fragment which contains the UI for Review Reservation
 *
 * https://confluence.marriott.com/pages/viewpage.action?pageId=184875107
 *
 * https://marriott.invisionapp.com/console/share/WN2W9X2CEX/726414343/inspect
 */
const val REVIEW_RESERVATION_TERMINAL_ERROR = "REVIEW_RESERVATION_TERMINAL_ERROR"
const val REVIEW_RESERVATION_API_ERROR_MESSAGE = "REVIEW_RESERVATION_API_ERROR_MESSAGE"
const val REVIEW_RESERVATION_PURCHASE_POINTS_SELECTED = "REVIEW_RESERVATION_PURCHASE_POINTS_SELECTED"

@AndroidEntryPoint
class ReviewReservationFragment :
    MarriottBaseViewModelComposableFragmentV2<ReviewReservationViewModel>() {

    override val pageName = REVIEW_RESERVATION_TRACKING_PAGE_NAME

    override val viewModel: ReviewReservationViewModel by viewModels()

    @Inject
    lateinit var webController: WebController

    private var isGroupEventSearch: Boolean? = null
    private var measuredBottomBarPadding: Dp = Dp.Unspecified

    override val composeSnackbarBottomPadding: Dp
        get() = measuredBottomBarPadding.takeIf { it != Dp.Unspecified }
            ?: super.composeSnackbarBottomPadding

    @Composable
    override fun Content() {
        ReviewReservationUi(
            onBottomBarHeightChanged = { padding ->
                measuredBottomBarPadding = padding
                if (isResumed) {
                    (activity as? ComposeSnackbarHostProvider)?.setSnackbarBottomPadding(padding)
                }
            },
        ).BuildUI(
            state = viewModel.getCurrentComposeState(),
            processIntent = viewModel::processIntent,
        )
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        if (isGroupEventSearch == null) {
            lifecycleScope.launch {
                isGroupEventSearch = viewModel.bookingRepository.booking().first().search.isGroupEventSearch
            }
        }

        // to track any API errors on sub-screens (ex. payments, guest info)
        findNavController().getNavigationResult<String>(REVIEW_RESERVATION_API_ERROR_MESSAGE)
            ?.observe(viewLifecycleOwner) {
                viewModel.trackApiError(it)
            }

        //For getting notified if any attempt to add CoBrand card detected
        findNavController().getNavigationResult<String>(
            CoBrandWebFragment.CO_BRAND_CARD_ADD_ATTEMPT
        )
            ?.observe(viewLifecycleOwner) {
                viewModel.handleCoBrandCardAddedToProfile()
                findNavController().removeNavigationResult<String>(
                    CoBrandWebFragment.CO_BRAND_CARD_ADD_ATTEMPT
                )
            }

        viewModel.observeEvents(viewLifecycleOwner) {
            when (it) {
                NavigateBack -> navigateBack()
                NavigateToModifyRoomsAndRatesDialog -> showModifyConfirmationDialog(::navigateBack)
                NavigateToRateDetails -> navigateToRateDetails()
                ReviewReservationEvents.NavigateToPreferredCurrencyDialog -> navigateToPreferredCurrencyDialog()
                NavigateToSelectPaymentInformation -> navigateToSelectPaymentInformation()
                NavigateToAddPaymentInformation -> navigateToAddPaymentInformation()
                NavigateToGuestInfo -> navigateToGuestInfo()
                NavigateToRoomPreferences -> navigateToRoomPreferences()
                NavigateToTermsAndConditions -> navigateToTermsAndConditions()
                ReviewReservationEvents.NavigateToCustomizeYourStay -> navigateToCustomizeYourStay()
                DisplayCoBrandCardAddedMessage -> displayCoBrandCardAddedMessage()
                ReviewReservationEvents.NavigateToPurchasePoints -> {
                    findNavController().setNavigationResult(
                        REVIEW_RESERVATION_PURCHASE_POINTS_SELECTED,
                        true
                    )
                    navigateBack()
                }

                is NavigateToModifyDateRangeConfirmationDialog ->
                    showModifyConfirmationDialog(::navigateToSearchCalendar)

                is NavigateToModifyRoomsAndGuestConfirmationDialog ->
                    showModifyConfirmationDialog(::navigateToRoomsAndGuest)

                is ReviewReservationEvents.NavigateToError -> navigateToError(it.index, it.viewId)
                is ReviewReservationEvents.ScrollToViewPosition -> viewModel.scrollToViewPosition(it.index)
                is NavigateToWebView -> startWebView(it.url)
                is DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(it.isVisible)
                is DisplayNotificationMessage -> showMessageSnackbarWithUserDismiss(messageResId = it.message)

                is DisplayErrorMessage -> {
                    toggleFullScreenLoaderVisibility(false)
                    if (it.navigateBack) {
                        findNavController().setNavigationResult(
                            key = REVIEW_RESERVATION_TERMINAL_ERROR,
                            result = true,
                        )
                    }
                    displayErrorMessage(
                        errorMessage = it.errorMsg,
                        navigateBack = it.navigateBack,
                    )
                }

                is ReviewReservationEvents.DisplayQRVErrorMessage -> displayQrvErrorMessage(it)

                is ReviewReservationEvents.DisplayInsufficientPointsMessage -> displayInsufficientPointsMessage(
                    it.bodyMessageResId,
                    it.positiveButtonResId,
                    it.positiveAction
                )

                is NavigateToFreeNightAwardsInfo -> navigateToFreeNightAwardsInfo(it.eligibleFNAs)
                is NavigateToEligibleAwards -> navigateToEligibleAwards(it.eligibleFNAs, it.cartId)
                is NavigateToCancelChangesDialog -> showCancelConfirmationDialog(viewModel::handleCancelConfirmation)

                is ReviewReservationEvents.NavigateToReservationDetails -> {
                    if (it.showNewReservationDetailsUi) {
                        navigateToReservationDetails(it.confirmationNumber)
                    } else {
                        navigateToLegacyReservationDetails(it.confirmationNumber)
                    }
                }

                is NavigateToPetPolicyInfo -> navigateToPetPolicyInfo(it.propertyId)
                is NavigateToInstantCreditCardOffer -> navigateToInstantCreditCardOffer(
                    cartId = it.cartId,
                    url = it.url,
                )

                is NavigateToReservationConfirmation -> navigateToResConfirmation(it)

                is ReviewReservationEvents.ShowErrorEvent -> showErrorMsg(it.errorMessage)
            }
        }
    }

    override fun onResume() {
        super.onResume()
        viewModel.addAnalytics()
    }

    override fun onDestroyView() {
        findNavController().removeNavigationResult<Boolean>(REVIEW_RESERVATION_PURCHASE_POINTS_SELECTED)
        findNavController().removeNavigationResult<Boolean>(REVIEW_RESERVATION_TERMINAL_ERROR)
        super.onDestroyView()
    }

    private fun navigateToFreeNightAwardsInfo(eligibleFNAs: List<FreeNightAwardModel>) {
        findNavController().navigateSafe(
            ReviewReservationFragmentDirections
                .actionReviewReservationFragmentToFreeNightAwardsInfoFragment(eligibleFNAs.toTypedArray())
        )
    }

    private fun navigateToEligibleAwards(eligibleFNAs: List<FreeNightAwardModel>, cartId: String) {
        findNavController().navigateSafe(
            ReviewReservationFragmentDirections
                .actionReviewReservationFragmentToEligibleAwardsFragment(
                    eligibleFNAsList = eligibleFNAs.toTypedArray(),
                    cartId = cartId,
                )
        )
    }

    private fun navigateToRateDetails() {
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.rateDetailsFragment
        )
    }

    private fun navigateToPreferredCurrencyDialog() {
        findNavController().navigateSafe(R.id.action_reviewReservationFragment_to_preferredCurrencyFragment)
    }

    private fun navigateToResConfirmation(event: NavigateToReservationConfirmation) {
        findNavController().navigateSafe(
            ReviewReservationFragmentDirections
                .actionReviewReservationFragmentToReservationConfirmationFragment(
                    usedPoints = event.usedPoints,
                    cardType = event.paymentCard.cardType,
                    cardLabel = event.paymentCard.cardLabel,
                    cardNumber = event.paymentCard.cardNumber,
                    cardImage = event.paymentCard.cardTypeIconResId,
                    isModifyBooking = event.isModifyBooking,
                    summaryTiles = event.summaryTiles.toTypedArray(),
                    preferenceTiles = event.preferenceTiles.toTypedArray(),
                    preferenceHeading = event.preferenceHeading.getOrDefault()
                )
        )
    }

    private fun navigateToRoomPreferences() {
        findNavController().navigateSafe(R.id.action_reviewReservationFragment_to_roomPreferencesFragment)
    }

    private fun navigateToGuestInfo() {
        findNavController().navigateSafe(R.id.action_reviewReservationFragment_to_guestInfoFragment)
    }

    private fun navigateToSelectPaymentInformation() {
        findNavController().navigateSafe(R.id.action_reviewReservationFragment_to_selectPaymentInfoFragment)
    }

    private fun navigateToAddPaymentInformation() {
        findNavController().navigateSafe(R.id.action_reviewReservationFragment_to_bookingAddEditPaymentInfoFragment)
    }

    private fun navigateToSearchCalendar() = lifecycleScope.launch {
        if (isGroupEventSearch == true) {
            findNavController().navigateSafe(
                R.id.action_reviewReservationFragment_to_groupReservationSearchCalendarDialogFragment
            )
        } else {
            findNavController().navigateSafe(R.id.action_reviewReservationFragment_to_searchCalendarDialogFragment)
        }
    }

    private fun navigateToRoomsAndGuest() {
        val bundle = bundleOf(RoomsAndGuestsDialogFragment.ROOMS_AND_GUEST_PRIORITIZED_PROPERTY to true)
        if (isGroupEventSearch == true) {
            findNavController().navigateSafe(
                resId = R.id.action_reviewReservationFragment_to_groupReservationRoomsAndGuestsDialogFragment,
                args = bundle,
            )
        } else {
            findNavController().navigateSafe(
                resId = R.id.action_reviewReservationFragment_to_roomsAndGuestsDialogFragment,
                args = bundle,
            )
        }
    }

    private fun startWebView(url: String) {
        webController.openWeb(urlStr = url, fragment = this) {
            findNavController().navigateSafe(
                ReviewReservationFragmentDirections.actionReviewReservationFragmentToWebFragment(url)
            )
        }
    }

    private fun showModifyConfirmationDialog(action: () -> Unit) {
        context?.simpleDialog(
            title = R.string.MODIFY_RESERVATION_ALERT_TITLE,
            body = R.string.MODIFY_RESERVATION_ALERT_BODY,
            positive = R.string.RESERVATION_REVIEW_ALERT_CHANGE_ROOM_BUTTON_TITLE,
            negative = R.string.GENERAL_DISMISS_BUTTON
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive -> action()
                DialogSelection.Negative -> Unit
                DialogSelection.Cancel -> Unit
            }
        }
    }

    private fun showCancelConfirmationDialog(action: () -> Unit) {
        context?.simpleDialog(
            title = R.string.CANCEL_CHANGES_CONFIRMATION_TITLE,
            body = R.string.CANCEL_CHANGES_CONFIRMATION_BODY,
            positive = R.string.RESERVATION_REVIEW_ALERT_CHANGE_ROOM_BUTTON_TITLE,
            negative = R.string.GENERAL_DISMISS_BUTTON
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive -> action()
                DialogSelection.Negative -> Unit
                DialogSelection.Cancel -> Unit
            }
        }
    }

    private fun displayQrvErrorMessage(event: ReviewReservationEvents.DisplayQRVErrorMessage) {
        context?.let { ctx ->
            applyComposeSnackbarOptions(surviveNavigation = event.navigateBack)
            getActivitySnackbarDelegate()?.showErrorSnackbar(
                message = event.errorMsg,
                context = ctx,
                duration = if (event.showUserDismiss) {
                    SnackbarDuration.Long
                } else {
                    SnackbarDuration.Short
                },
                primaryAction = if (event.showUserDismiss) {
                    SnackbarAction(
                        text = ctx.getString(R.string.QRV_API_ERROR_ACTION_BACK),
                        action = ::navigateBack,
                    )
                } else {
                    null
                },
                dismissAction = if (event.showUserDismiss) {
                    SnackbarAction(
                        text = ctx.getString(R.string.GENERAL_DISMISS_BUTTON),
                        action = {},
                    )
                } else {
                    null
                },
            )
        }
        if (event.navigateBack) navigateBack()
    }

    private fun displayInsufficientPointsMessage(
        @StringRes bodyMessageResId: Int,
        @StringRes positiveButtonResId: Int,
        positiveAction: () -> Unit,
    ) {
        context?.simpleDialog(
            title = R.string.RESERVATION_REVIEW_INSUFFICIENT_POINTS_TITLE,
            body = bodyMessageResId,
            positive = positiveButtonResId,
            negative = R.string.GENERAL_DISMISS_BUTTON
        ) {
            when (it) {
                DialogSelection.Positive -> positiveAction()
                else -> viewModel.scrollToViewPosition(
                    ReviewReservationViewOrder.POSITION_POINTS_REWARDS_INFO
                )
            }
        }
    }

    private fun navigateToReservationDetails(confirmationNumber: String) {
        val bundle = bundleOf(
            ReservationDetailsFragment.RESERVATION_DETAILS_CONFIRMATION_NUMBER to confirmationNumber
        )
        startActivity(
            MRTNavigationBuilder(
                deepLinkGraphId = R.navigation.trips_10,
                deepLinkDestinationId = R.id.reservationDetailsFragment,
            ).skipTabBackStack()
                .addGraphIdsToClear(R.navigation.home_10)
                .addExtras(bundle)
                .buildIntent(context)
        )
    }

    @Deprecated("Cleanup when MRTNewReservationDetailsFeature is removed.")
    private fun navigateToLegacyReservationDetails(confirmationNumber: String) {
        val bundle = bundleOf(
            ReservationDetailsFragment.RESERVATION_DETAILS_CONFIRMATION_NUMBER to confirmationNumber
        )
        startActivity(
            MRTNavigationBuilder(
                R.navigation.trips_10,
                R.id.legacyReservationDetailsFragment
            ).skipTabBackStack()
                .addGraphIdsToClear(R.navigation.home_10)
                .addExtras(bundle)
                .buildIntent(context)
        )
    }

    private fun navigateToPetPolicyInfo(propertyCode: String) =
        findNavController().navigateSafe(
            ReviewReservationFragmentDirections.actionReviewReservationFragmentToPetPolicyInfoFragment(
                propertyCode
            )
        )

    private fun navigateToCustomizeYourStay() =
        findNavController().navigateSafe(R.id.action_reviewReservationFragment_to_customizeYourStayDialogFragment)

    /**
     * Scrolls to the section with the error displayed, if available.
     * Also sets accessibility focus so the consents error is announced.
     */
    private fun navigateToError(index: Int, @IdRes id: Int) {
        viewModel.scrollToViewPosition(index)
        ADAUtils.tryAccessibilityFocusWithDelay(
            view = requireView().findViewById(id),
            delayMillis = 500,
        )
    }

    private fun navigateToTermsAndConditions() {
        val args = RateDetailsFragmentArgs(isTerms = true)
        findNavController().navigateSafeNestedGraph(
            nestedGraphId = R.id.shared_booking_10,
            resId = R.id.rateDetailsFragment,
            args = args.toBundle()
        )
    }

    /**
     * Check if url is a deeplink if not navigate to the CoBrandWebFragment
     */
    private fun navigateToInstantCreditCardOffer(cartId: String, url: String) {
        webController.openWeb(urlStr = url, activity = activity, useChromeTab = false) {
            findNavController().navigateSafe(
                ReviewReservationFragmentDirections.actionReviewReservationFragmentToCoBrandWebFragment(
                    webUrl = url,
                    cartId = cartId,
                )
            )
        }
    }

    private fun displayCoBrandCardAddedMessage() {
        showMessageSnackbarWithUserDismiss(messageResId = R.string.INSTANT_CREDIT_CARD_CREATE_SUCCESSFUL)
    }

    private fun showErrorMsg(errorMessage: String?) {
        dismissKeyboard()
        errorMessage?.let { showAlertSnackbarWithUserDismiss(message = it) }
    }
}
