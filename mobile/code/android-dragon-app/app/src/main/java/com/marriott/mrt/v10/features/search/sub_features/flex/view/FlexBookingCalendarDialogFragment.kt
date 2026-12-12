package com.marriott.mrt.v10.features.search.sub_features.flex.view

import android.os.Bundle
import android.view.View
import android.view.accessibility.AccessibilityManager
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.core.content.ContextCompat
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.bonvoy_components.composables.SnackbarDelegate
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.CalendarDayItemView
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.CalendarPickerView
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarEvent
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * FlexBookingCalendarDialogFragment
 *
 * In the previous version, the calendar picker was a custom view, and so communication flowed from the
 * viewmodel to the fragment via events, and then from the fragment to the calendar via datababinding.
 *
 * The new version uses a jetpack compose calendar tied to the viewmodel and viewstates and the fragment no
 * longer communicates with the calendar picker.
 *
 * This fragment uses the [ComposeFlexCalendarDialogView] which is the specific top level composable for the non-flexible
 * date picker. Within, [ComposeFlexCalendarDialogView] uses a shared [CalendarPickerView] with [CalendarDayItemView]s that
 * use standard interfaces to work with both calendar types (regular and flex)
 */
@AndroidEntryPoint
class FlexBookingCalendarDialogFragment :
    MarriottBaseComposeBottomSheetDialogFragment<FlexBookingCalendarViewModel>() {

    override val viewModel: FlexBookingCalendarViewModel by viewModels()

    companion object {
        val TAG: String by lazy {
            FlexBookingCalendarDialogFragment::class.simpleName
                    ?: "FlexBookingCalendarDialogFragment"
        }
    }

    private val accessibilityManager by lazy {
        ContextCompat.getSystemService(requireContext(), AccessibilityManager::class.java)
    }

    private var snackbarDelegate: SnackbarDelegate? = null
    fun getSnackbarDelegate(): SnackbarDelegate? = snackbarDelegate

    @Composable
    override fun Content() {
        val snackbarHostState = remember { SnackbarHostState() }
        val scope = rememberCoroutineScope()
        val delegate: SnackbarDelegate = remember { SnackbarDelegate() }
        delegate.apply {
            this.snackbarHostState = snackbarHostState
            this.coroutineScope = scope
        }
        snackbarDelegate = delegate
        ComposeFlexCalendarDialogView(viewModel, snackbarHostState, delegate)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        //start embrace moments for tracking
        viewModel.startEmbraceTransaction()

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                FlexBookingCalendarEvent.SendDatesSelectedADAAnnouncement -> datesSelectedADA()
                FlexBookingCalendarEvent.NavigateBack -> navigateUp()
                FlexBookingCalendarEvent.DisplayRetryAlert -> displayRetryAlert()
                FlexBookingCalendarEvent.NavigateToRoomList -> navigateToRoomList()
                is FlexBookingCalendarEvent.DisplayAlert -> displayAlert(it.message)
                is FlexBookingCalendarEvent.DisplayMessage -> displayMessage(it.message)
                is FlexBookingCalendarEvent.DialogCancellable -> {
                    isCancelable = it.isCancellable
                }

                is FlexBookingCalendarEvent.DisplayErrorMessage -> displayCalendarErrorMessage(it.message)
            }
        }
    }

    private fun datesSelectedADA() {
        if (accessibilityManager?.isEnabled == true) {
            viewLifecycleOwner.lifecycleScope.launch {
                delay(2000)
                accessibilityManager?.interrupt()
                viewModel.focusCta()
            }
        }
    }

    private fun navigateToRoomList() {
        findNavController().navigateSafe(
                R.id.action_flexBookingCalendarDialogFragment_to_roomListFragment
        )
    }

    private fun displayRetryAlert() {
        context?.let { ctx ->
            getSnackbarDelegate()?.showErrorSnackbar(
                message = ctx.getString(R.string.GENERAL_RETRY_AGAIN_MESSAGE),
                context = ctx,
                primaryAction = SnackbarAction(
                    text = ctx.getString(R.string.GENERAL_RETRY_BUTTON),
                    action = {
                        viewModel.isRetried = true
                        viewModel.loadFailedRates()
                    }
                ),
                dismissAction = SnackbarAction(
                    text = ctx.getString(R.string.GENERAL_DISMISS_BUTTON),
                    action = {}
                )
            )
        }
    }

    private fun displayMessage(message: String) {
        context?.let { ctx ->
            getSnackbarDelegate()?.showDefaultSnackbar(
                message = message,
                context = ctx,
                dismissIconAction = SnackbarAction(
                    text = ctx.getString(R.string.CLOSE_BUTTON),
                    icon = R.drawable.ic_close_10,
                    action = {}),
                duration = SnackbarDuration.Short
            )
        }
    }

    private fun displayCalendarErrorMessage(message: String) {
        context?.let { ctx ->
            getSnackbarDelegate()?.showDefaultSnackbar(
                message = message,
                context = ctx,
                dismissIconAction = SnackbarAction(
                    text = ctx.getString(R.string.CLOSE_BUTTON),
                    icon = R.drawable.ic_close_10,
                    action = {}
                ),
                duration = SnackbarDuration.Short
            )
        }
    }

    private fun displayAlert(message: String) {
        context?.let { ctx ->
            getSnackbarDelegate()?.showErrorSnackbar(
                message = message,
                context = ctx,
                dismissIconAction = SnackbarAction(
                    text = ctx.getString(R.string.CLOSE_BUTTON),
                    icon = R.drawable.ic_close_10,
                    action = {}),
                duration = SnackbarDuration.Short
            )
        }
    }
}
