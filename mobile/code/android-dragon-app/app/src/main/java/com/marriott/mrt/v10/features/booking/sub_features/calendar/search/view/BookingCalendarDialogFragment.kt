package com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view

import android.annotation.SuppressLint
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
import androidx.navigation.NavController
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.navigation.navOptions
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SnackbarAction
import com.marriott.mrt.bonvoy_components.composables.SnackbarDelegate
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.BookingCalendarEvent
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.BookingCalendarViewModel
import com.marriott.mrt.v10.features.search.sub_features.flex.view.FlexBookingCalendarDialogFragmentArgs
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * BookingCalendarDialogFragment
 *
 * In the previous version, the calendar picker was a custom view, and so communication flowed from the
 * viewmodel to the fragment via events, and then from the fragment to the calendar via datababinding.
 *
 * The new version uses a jetpack compose calendar tied to the viewmodel and viewstates and the fragment no
 * longer communicates with the calendar picker.
 *
 * This fragment uses the [ComposeCalendarDialogView] which is the specific top level composable for the non-flexible
 * date picker. Within, [ComposeCalendarDialogView] uses a shared [CalendarPickerView] with [CalendarDayItemView]s that
 * use standard interfaces to work with both calendar types (regular and flex)
 */
@AndroidEntryPoint
class BookingCalendarDialogFragment :
    MarriottBaseComposeBottomSheetDialogFragment<BookingCalendarViewModel>() {

    override val viewModel: BookingCalendarViewModel by viewModels()

    private val args by navArgs<BookingCalendarDialogFragmentArgs>()
    private var isFromHotelDetailsOffer = false

    companion object {
        val TAG: String by lazy {
            BookingCalendarDialogFragment::class.simpleName ?: "BookingCalendarDialogFragment"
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
        ComposeCalendarDialogView(viewModel, snackbarHostState, delegate)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        isFromHotelDetailsOffer = args.isFromHotelDetailsOffer

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                BookingCalendarEvent.CancelSearch,
                BookingCalendarEvent.NavigateUp -> navigateUp()
                BookingCalendarEvent.SendDatesSelectedADAAnnouncement -> datesSelectedADA()
                is BookingCalendarEvent.NavigateToLocation -> navigateToLocation()
                is BookingCalendarEvent.NavigateToFlexCalendar -> navigateToFlexCalendar()
                is BookingCalendarEvent.DisplayMessage -> displayMessage(it.message)
                BookingCalendarEvent.NavigateToRoomList -> {
                    findNavController().navigateSafe(R.id.action_searchCalendarDialogFragment_to_roomListFragment)
                }

                BookingCalendarEvent.NavigateToSearchResults -> {
                    findNavController().navigateSafe(R.id.action_searchCalendarDialogFragment_to_searchResultsFragment)
                }
                is BookingCalendarEvent.DialogCancellable -> {
                    isCancelable = it.isCancellable
                }

                is BookingCalendarEvent.DisplayErrorMessage -> {
                    displayCalendarErrorMessage(it.message)
                }
            }
        }

        arguments?.clear()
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

    private fun navigateToLocation() {
        findNavController().navigateSafe(R.id.action_searchCalendarDialogFragment_to_locationInputDialogFragment)
    }

    private fun navigateToFlexCalendar() {
        val navController = findNavController()
        val flexCalendarArgs = FlexBookingCalendarDialogFragmentArgs(
            isFromHotelDetailsOffer = isFromHotelDetailsOffer,
        )
        findNavController().navigateSafe(
            R.id.action_searchCalendarDialogFragment_to_flexBookingCalendarDialogFragment,
            flexCalendarArgs.toBundle(),
            navOptions = navOptions {
                // removes current dialog before introducing the new one
                // by popping new dialog into the current fragment on top of the stack
                // if new route is a fragment (super edge case) then nothing is changed
                // and the fragment will still be the top most view on the view stack
                getParentFragmentId(navController)?.let { parentFragmentId ->
                    this.popUpTo(parentFragmentId)
                }
            }
            )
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

    /**
     * Get parent fragment id that the current dialog is
     * launched from. This will allow us to use the parent fragment id
     * as the popTo destination.
     *
     * @param navController
     * @return parent fragment id of dialog
     */
    @SuppressLint("RestrictedApi")
    private fun getParentFragmentId(navController: NavController): Int? {
        val backstack = navController.currentBackStack.value
        for (i in backstack.indices.reversed()) {
            if (backstack[i].destination.label?.contains("Dialog") == false) {
                return backstack[i].destination.id
            }
        }
        return null
    }
}
