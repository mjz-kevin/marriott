package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ExperimentalGetImage
import androidx.compose.runtime.Composable
import androidx.core.content.ContextCompat
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseViewModelComposableFragmentV2
import com.marriott.mrt.v10.core.util.payments.CreditCard
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoEvents
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoViewModel
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.scan.view.SCAN_CAMERA_KEY
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.REVIEW_RESERVATION_API_ERROR_MESSAGE
import com.marriott.mrt.v10.features.trips.common.actiondialog.ActionDialogResult
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragment
import com.marriott.mrt.v10.features.trips.common.actiondialog.view.ActionDialogFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.reservation_details.view.ReservationDetailsFragment
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.setNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
@ExperimentalGetImage
class BookingAddEditPaymentInfoFragment :
        MarriottBaseViewModelComposableFragmentV2<BookingAddEditPaymentInfoViewModel>() {

    companion object {
        private val TAG = BookingAddEditPaymentInfoFragment::class.java.simpleName
        private const val SCAN_CAMERA_PERMISSION: String = Manifest.permission.CAMERA
    }

    override val viewModel: BookingAddEditPaymentInfoViewModel by viewModels()

    private val args: BookingAddEditPaymentInfoFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        BookingAddEditPaymentInfoUi.BuildUI(
                state = viewModel.getCurrentComposeState(),
                processIntent = viewModel::processIntent,
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        observeRationaleDialogResult()

        viewModel.updateScanCardVisibility()

        findNavController().getNavigationResult<CreditCard>(SCAN_CAMERA_KEY)?.observe(viewLifecycleOwner) { card ->
            viewModel.populateScanResults(card = card)
        }

        viewModel.observeEvents(viewLifecycleOwner) { event ->
            when (event) {
                BookingAddEditPaymentInfoEvents.NavigateBack -> navigateBack()
                BookingAddEditPaymentInfoEvents.NavigateToCameraScanCard -> navigateToCameraScanCard()
                BookingAddEditPaymentInfoEvents.UseTemporaryCard -> navigateToReviewReservation()
                BookingAddEditPaymentInfoEvents.HideSoftKeyboard -> dismissKeyboard()
                BookingAddEditPaymentInfoEvents.ShowCameraPermissionReminder -> showCameraPermissionReminder()
                BookingAddEditPaymentInfoEvents.RequestCameraPermission -> requestCameraPermissionLauncher.launch(
                        SCAN_CAMERA_PERMISSION,
                )

                is BookingAddEditPaymentInfoEvents.NavigateToReservationDetails -> navigateToReservationDetails(
                        event.confirmationNumber,
                )

                is BookingAddEditPaymentInfoEvents.NavigateToLegacyReservationDetails -> navigateToLegacyReservationDetails(
                        event.confirmationNumber,
                )

                is BookingAddEditPaymentInfoEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(
                        event.isVisible,
                )

                is BookingAddEditPaymentInfoEvents.DisplayMessage -> MRTSnackbar.makeMessageWithUserDismiss(
                        requireView(),
                        event.message,
                ).show()

                is BookingAddEditPaymentInfoEvents.DisplayErrorMessage -> displayErrorMessage(
                        errorMessage = event.errorMessage,
                        navigateBack = event.navigateBack,
                )

                is BookingAddEditPaymentInfoEvents.TrackApiError -> findNavController().setNavigationResult(
                        REVIEW_RESERVATION_API_ERROR_MESSAGE,
                        event.errorMessage,
                )
            }
        }

        viewModel.initializeAddEditMode(args.paymentMethodId, args.shouldNavigateBackToTrips)
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    private fun navigateToCameraScanCard() {
        if (hasCameraPermissions(requireActivity())) {
            findNavController().navigateSafe(R.id.action_bookingAddEditPaymentInfoFragment_to_scanPaymentCardFragment)
        } else {
            viewModel.handleCameraPermissionReminderCheck()
        }
    }

    private fun showCameraPermissionReminder() {
        ActionDialogFragmentArgs(
                iconRes = R.drawable.ic_camera_10,
                titleRes = R.string.CREDIT_CARD_CAMERA_PERMISSION_TITLE,
                subtitleRes = R.string.CREDIT_CARD_CAMERA_PERMISSION_DESCRIPTION,
                buttonRes = R.string.CREDIT_CARD_CAMERA_PERMISSION_ENABLE_BUTTON_TEXT,
                brandCode = "",
        ).let {
            findNavController().navigateSafeNestedGraph(
                    nestedGraphId = R.id.shared_components_10,
                    resId = R.id.actionDialogFragment,
                    args = it.toBundle(),
            )
        }
    }

    private fun navigateToReviewReservation() {
        findNavController().navigateSafe(R.id.action_bookingAddEditPaymentInfoFragment_to_reviewReservationFragment)
    }

    private fun navigateToReservationDetails(confirmationNumber: String?) {
        val pair = if (!confirmationNumber.isNullOrBlank()) {
            Pair(
                    R.id.reservationDetailsFragment,
                    bundleOf(ReservationDetailsFragment.RESERVATION_DETAILS_CONFIRMATION_NUMBER to confirmationNumber),
            )
        } else {
            Pair(R.id.tripsFragment, Bundle())
        }

        startActivity(
                MRTNavigationBuilder(
                        R.navigation.trips_10,
                        pair.first,
                ).addGraphIdsToClear(R.navigation.home_10)
                        .addExtras(pair.second)
                        .buildIntent(context),
        )
    }

    @Deprecated("Cleanup when MRTNewReservationDetailsFeature is removed.")
    private fun navigateToLegacyReservationDetails(confirmationNumber: String?) {
        val pair = if (!confirmationNumber.isNullOrBlank()) {
            Pair(
                    R.id.legacyReservationDetailsFragment,
                    bundleOf(ReservationDetailsFragment.RESERVATION_DETAILS_CONFIRMATION_NUMBER to confirmationNumber),
            )
        } else {
            Pair(R.id.tripsFragment, Bundle())
        }

        startActivity(
                MRTNavigationBuilder(
                        R.navigation.trips_10,
                        pair.first,
                ).addGraphIdsToClear(R.navigation.home_10)
                        .addExtras(pair.second)
                        .buildIntent(context),
        )
    }

    private fun hasCameraPermissions(context: Context) =
            ContextCompat.checkSelfPermission(
                    context,
                    SCAN_CAMERA_PERMISSION,
            ) == PackageManager.PERMISSION_GRANTED

    private val requestCameraPermissionLauncher =
            registerForActivityResult(
                    ActivityResultContracts.RequestPermission(),
            ) { isGranted: Boolean ->
                if (isGranted) {
                    navigateToCameraScanCard()
                }
            }

    private fun observeRationaleDialogResult() {
        findNavController().getNavigationResult<ActionDialogResult?>(ActionDialogFragment.ACTION_DIALOG_RESULT)
                ?.observe(viewLifecycleOwner) { dialogResult ->
                    dialogResult?.let { result ->
                        if (result.titleRes == R.string.CREDIT_CARD_CAMERA_PERMISSION_TITLE) {
                            if (result.positivePressed == true) {
                                requestCameraPermissionLauncher.launch(SCAN_CAMERA_PERMISSION)
                            }
                        }
                        findNavController().setNavigationResult(
                                ActionDialogFragment.ACTION_DIALOG_RESULT,
                                null,
                        )
                    }
                }
    }
}
