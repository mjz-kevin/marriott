package com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FindReservationDialogEvent
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FindReservationDialogViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class FindReservationDialogFragment :
    MarriottBaseComposeFragment<FindReservationDialogViewModel>() {

    override val viewModel: FindReservationDialogViewModel by viewModels()

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    @Composable
    override fun Content() {
        FindReservationView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                FindReservationDialogEvent.NavigateBackEvent -> dismissKeyboardAndNavigateBack()
                FindReservationDialogEvent.NavigateToConfirmationInfoDialog -> navigateToConfirmationInfoFragment()
                is FindReservationDialogEvent.NavigateToPhoneCall -> startPhoneCallIntent(
                        event.phoneNumber
                )

                is FindReservationDialogEvent.OnFirstFailureEvent -> {
                    event.errorMessage?.let { showAlertSnackbarWithUserDismiss(it) }
                }

                is FindReservationDialogEvent.OnMultipleFailureEvent -> {
                    showAlertSnackbarWithUserDismiss(
                            event.errorMessage, additionalAction = SnackbarAction(
                            getString(R.string.CALL_CUSTOMER_CARE_TEXT), action = {
                        startPhoneCallIntent(event.callCustomerCareNumber)
                    }))
                }

                is FindReservationDialogEvent.NavigateToReservationDetailsEvent -> navigateToReservationDetails(
                        confirmationNumber = event.confirmationNumber,
                        startDate = event.startDate,
                        endDate = event.endDate,
                        itemId = event.itemId,
                        propertyCode = event.propertyCode,
                        orderId = event.orderId
                )

                is FindReservationDialogEvent.NavigateToLegacyReservationDetailsEvent -> navigateToLegacyReservationDetails(
                        confirmationNumber = event.confirmationNumber,
                        startDate = event.startDate,
                        endDate = event.endDate,
                        itemId = event.itemId,
                        propertyCode = event.propertyCode,
                        orderId = event.orderId
                )
            }
        }
    }

    private fun startPhoneCallIntent(phoneNumber: String) = safeNavigateToDialer(phoneNumber)

    private fun navigateToConfirmationInfoFragment() = findNavController().navigateSafe(
            FindReservationDialogFragmentDirections
                    .actionFindReservationFragmentToConfirmationNumberInfoFragment()
    )

    private fun navigateToReservationDetails(
            confirmationNumber: String,
            startDate: String,
            endDate: String,
            itemId: String,
            propertyCode: String,
            orderId: String
    ) = findNavController().navigateSafe(
            FindReservationDialogFragmentDirections.actionFindReservationFragmentToReservationDetailsFragment(
                    tripId = confirmationNumber,
                    startDate = startDate,
                    endDate = endDate,
                    itemId = itemId,
                    propertyCode = propertyCode,
                    orderId = orderId
            )
    )

    @Deprecated("Cleanup when MRTNewReservationDetailsFeature is removed.")
    private fun navigateToLegacyReservationDetails(
            confirmationNumber: String,
            startDate: String,
            endDate: String,
            itemId: String,
            propertyCode: String,
            orderId: String
    ) = findNavController().navigateSafe(
            FindReservationDialogFragmentDirections.actionFindReservationFragmentToLegacyReservationDetailsFragment(
                    tripId = confirmationNumber,
                    startDate = startDate,
                    endDate = endDate,
                    itemId = itemId,
                    propertyCode = propertyCode,
                    orderId = orderId
            )
    )
}
