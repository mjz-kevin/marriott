package com.marriott.mrt.v10.features.trips.sub_features.service_options.view

import android.os.Bundle
import android.view.View
import android.view.WindowManager
import androidx.compose.material3.SnackbarDuration
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.trips.common.timepicker.view.TimePickerDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptionsEvents
import com.marriott.mrt.v10.features.trips.sub_features.service_options.view_model.ServiceOptionsViewModel
import dagger.hilt.android.AndroidEntryPoint
import java.util.Calendar

@AndroidEntryPoint
class ServiceOptionsFragment :
    MarriottBaseComposeFragment<ServiceOptionsViewModel>(),
    TimePickerDialogFragment.TimePickerCallback {

    val args: ServiceOptionsFragmentArgs by navArgs()

    override val viewModel: ServiceOptionsViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.tripsSignedOutFragment

    @Composable
    override fun Content() {
        ServiceOptionsView(viewModel = viewModel)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(
                tripId = args.tripId,
                categoryId = args.categoryId
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        //To avoid the issue of keyboard hiding the comment box
        activity?.window?.setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_PAN)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                ServiceOptionsEvents.NavigateBack -> dismissKeyboardAndNavigateBack()
                ServiceOptionsEvents.DisplayNoSelectionInfoMessage -> displayNoSelectionInfoMessage()
                ServiceOptionsEvents.DisplayServiceRequestSubmissionSuccessMessage -> displayServiceRequestSubmissionSuccessMessage()
                ServiceOptionsEvents.DisplayServiceRequestSubmissionViaChatSuccessMessage -> displayServiceRequestSubmissionSuccessMessage(
                        isViaChat = true
                )

                ServiceOptionsEvents.DisplayValetNumberMissingInfoMessage -> displayValetNumberMissingInfoMessage()
                ServiceOptionsEvents.DisplayWakeUpCallMissingInfoMessage -> displayWakeUpCallMissingInfoMessage()
                is ServiceOptionsEvents.DisplayServiceRequestSubmissionErrorMessage -> displayServiceRequestSubmissionErrorMessage(
                        phoneNumber = event.phoneNumber
                )

                is ServiceOptionsEvents.NavigateToWakeUpCallTimeDialog -> navigateToWakeUpCallDialog(
                        title = event.title,
                        startDate = event.startDate,
                        minTime = event.minTime,
                        maxTime = event.maxTime,
                        default = event.default,
                        showSingleDatePicker = event.showSingleDatePicker
                )
            }
        }
    }

    override fun onTimeSelected(selectedDateTime: Calendar) {
        viewModel.setWakeUpCallTimeSelections(selectedDateTime = selectedDateTime)
    }

    private fun displayNoSelectionInfoMessage() {
        showMessageSnackbarWithUserDismiss(getString(R.string.STAY_SERVICES_SELECT_ITEM_ERROR))
    }

    private fun displayServiceRequestSubmissionSuccessMessage(isViaChat: Boolean = false) {
        navigateBack()
        showMessageSnackbarWithUserDismiss(
                getString(
                        if (isViaChat) {
                            R.string.STAY_SERVICES_SUBMIT_CHAT_SUCCESS
                        } else {
                            R.string.STAY_SERVICES_SUBMIT_SUCCESS
                        }
                )
        )
    }

    private fun displayValetNumberMissingInfoMessage() {
        showMessageSnackbarWithUserDismiss(getString(R.string.STAY_SERVICES_VALET_ERROR_MESSAGE))
    }

    private fun displayWakeUpCallMissingInfoMessage() {
        showMessageSnackbarWithUserDismiss(
                getString(R.string.STAY_SERVICES_WAKE_UP_CALL_ERROR_MESSAGE)
        )
    }

    private fun displayServiceRequestSubmissionErrorMessage(phoneNumber: String) {
        showAlertSnackbarWithUserDismiss(
                message = getString(R.string.STAY_SERVICES_REQUEST_SUBMIT_ERROR),
                duration = SnackbarDuration.Indefinite,
                additionalAction = SnackbarAction(
                        text = getString(R.string.PAST_TRIPS_CALL_HOTEL),
                        action = { safeNavigateToDialer(phoneNumber) }))

    }

    /**
     * Call this function to display the WakeUpCall time picker.
     *
     * @param title dialog title
     * @param startDate the trip's start date.
     * @param minTime the earliest time the guest may select.
     * @param maxTime the latest time the guest may select.
     * @param default the default selected time.
     * @param showSingleDatePicker whether to show only single date picker
     */
    private fun navigateToWakeUpCallDialog(
            title: String,
            startDate: Calendar,
            minTime: Calendar,
            maxTime: Calendar,
            default: Calendar?,
            showSingleDatePicker: Boolean
    ) {
        val dialogFragment = TimePickerDialogFragment.newInstance(
                title = title,
                startDate = startDate,
                lowerBoundTime = minTime,
                upperBoundTime = maxTime,
                defaultTime = default,
                isWakeUpCallTimePicker = true,
                showSingleDatePicker = showSingleDatePicker
        )
        dialogFragment.callback = this
        dialogFragment.show(requireActivity().supportFragmentManager, TimePickerDialogFragment.TAG)
    }
}
