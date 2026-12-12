package com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.core.extensions.simpleDialog
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.common.message_dialog.view.MessageDialogFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.shared_keys.view.MobileKeySharedKeysFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.nua.view.NUAModifyMenuFragment
import com.marriott.mrt.v10.features.trips.sub_features.nua.view.NUAModifyMenuFragmentArgs
import com.marriott.mrt.v10.features.trips.sub_features.nua.view.NUARequestFlowFragment
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesEvents
import com.marriott.mrt.v10.features.trips.sub_features.trip_updates.view_model.TripUpdatesViewModel
import com.marriott.mrt.v10.ui.common.navigation.getNavigationResult
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import com.marriott.mrt.v10.ui.common.navigation.removeNavigationResult
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TripUpdatesFragment : MarriottBaseComposeFragment<TripUpdatesViewModel>() {

    companion object {
        val TAG: String by lazy { TripUpdatesFragment::class.simpleName ?: "TripUpdatesFragment" }

        const val TRIP_UPDATES_CONFIRMATION_NUMBER = "tripId"
        const val TRIP_UPDATES_IS_FROM_PUSH = "isFromPush"
    }

    private val args: TripUpdatesFragmentArgs by navArgs()

    override val viewModel: TripUpdatesViewModel by viewModels()

    override fun getSignInDestinationId(): Int = R.id.tripsSignedOutFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(args.tripId, args.isFromPush)
    }

    @Composable
    override fun Content() {
        TripUpdatesView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                TripUpdatesEvents.NavigateBack -> navigateBack()
                TripUpdatesEvents.NavigateToMobileKeyTutorial -> navigateToMobileKeyTutorial()
                is TripUpdatesEvents.NavigateToSharedMobileKeys -> navigateToSharedKeysFragment(it.confirmationNumber)
                is TripUpdatesEvents.NavigateToNUARequest -> navigateToNUA(it.confirmationNumber, it.isEdit)
                is TripUpdatesEvents.NavigateToNUAModify -> navigateToModifyNUA(it.brandCode)
                is TripUpdatesEvents.DisplayToast -> displayToast(it.message)
                is TripUpdatesEvents.DisplayFullScreenProgressLoader -> toggleFullScreenLoaderVisibility(it.isVisible)
                is TripUpdatesEvents.DisplayError -> displayErrorMessage(it.message)
                is TripUpdatesEvents.DisplayHotelMessages -> displayHotelMessages(it.message)
            }
        }

        //Handle NUA Navigation Requests.
        findNavController().getNavigationResult<Boolean>(NUARequestFlowFragment.NUA_REQUEST_RESULT)
                ?.observe(this.viewLifecycleOwner) { nuaRefresh ->
                    if (nuaRefresh) {
                        viewModel.refreshNUA()
                    }
                }
    }

    override fun onDestroyView() {
        viewModel.setUpdatesToRead()
        findNavController().removeNavigationResult<Boolean>(NUARequestFlowFragment.NUA_REQUEST_RESULT)
        super.onDestroyView()
    }

    private fun navigateToMobileKeyTutorial() {
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.mobile_key,
                resId = R.id.mobileKeyTutorialFragment
        )
    }

    private fun navigateToSharedKeysFragment(confirmationNumber: String) {
        val args = MobileKeySharedKeysFragmentArgs(
                tripId = confirmationNumber,
        ).toBundle()

        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.mobile_key,
                resId = R.id.mobileKeySharedKeysFragment,
                args = args
        )
    }

    private fun navigateToNUA(confirmationNumber: String, isEdit: Boolean) {
        val bundle = bundleOf(
                NUARequestFlowFragment.NUA_REQUEST_TRIP_ID to confirmationNumber,
                NUARequestFlowFragment.NUA_REQUEST_IS_EDIT to isEdit
        )
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.nuaRequestFlowFragment,
                args = bundle
        )
    }

    private fun navigateToModifyNUA(brandCode: String?) {
        findNavController().removeNavigationResult<String>(NUAModifyMenuFragment.NUA_MODIFY_MENU_SELECTED)
        findNavController().getNavigationResult<String>(NUAModifyMenuFragment.NUA_MODIFY_MENU_SELECTED)
                ?.observe(viewLifecycleOwner, nuaModifyObserver)

        val args = NUAModifyMenuFragmentArgs(brandCode = brandCode)
        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_booking_10,
                resId = R.id.nuaModifyFragment,
                args = args.toBundle()
        )
    }

    private val nuaModifyObserver = Observer<String> { nuaModifyEvent ->
        findNavController().getNavigationResult<String>(
                NUAModifyMenuFragment.NUA_MODIFY_MENU_SELECTED
        )?.removeObservers(viewLifecycleOwner)
        when (nuaModifyEvent) {
            NUAModifyMenuFragment.NUA_MODIFY_MENU_CANCEL -> showCancelNUADialog()
            NUAModifyMenuFragment.NUA_MODIFY_MENU_EDIT -> viewModel.editNUARequest()
        }
    }

    /**
     * Shows cancel reservation confirmation dialog message.
     */
    private fun showCancelNUADialog() = context?.simpleDialog(
            title = getString(R.string.SNA_CANCEL_HEADER),
            body = getString(R.string.NUA_CANCEL_BODY),
            positive = getString(R.string.CONTINUE_BUTTON_TITLE),
            negative = getString(R.string.GENERAL_DISMISS_BUTTON)
    ) { dialogSelection ->
        when (dialogSelection) {
            DialogSelection.Positive -> viewModel.cancelNUARequest()
            else -> {}
        }
    }

    /**
     * Displays a toast message with an action button to dismiss.
     *
     * @param message the message.
     */
    private fun displayToast(message: String) = MRTSnackbar.makeMessageWithUserDismiss(requireView(), message).show()

    private fun displayHotelMessages(message: String) {
        val args = MessageDialogFragmentArgs(
                titleString = getString(R.string.HOTEL_MESSAGES),
                bodyString = message,
                isTitleCenterAligned = true
        )

        findNavController().navigateSafeNestedGraph(
                nestedGraphId = R.id.shared_components_10,
                resId = R.id.messageDialogFragment,
                args = args.toBundle()
        )
    }
}
