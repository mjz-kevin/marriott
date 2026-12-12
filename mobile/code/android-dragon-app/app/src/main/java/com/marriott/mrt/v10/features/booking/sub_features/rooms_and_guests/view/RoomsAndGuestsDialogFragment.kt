package com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.core.os.bundleOf
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view.adapter_model.RoomsAndGuestsDialogView
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model.RoomsAndGuestsEvents
import com.marriott.mrt.v10.features.booking.sub_features.rooms_and_guests.view_model.RoomsAndGuestsViewModel
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view.SearchResultsFragment
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.snackbar.MRTSnackbar
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class RoomsAndGuestsDialogFragment : MarriottBaseComposeBottomSheetDialogFragment<RoomsAndGuestsViewModel>() {
    override val viewModel: RoomsAndGuestsViewModel by viewModels()

    companion object {
        val TAG: String by lazy {
            RoomsAndGuestsDialogFragment::class.simpleName ?: "RoomsAndGuestsDialogFragment"
        }
        const val ROOMS_AND_GUEST_PRIORITIZED_PROPERTY = "ROOMS_AND_GUEST_PRIORITIZED_PROPERTY"
    }

    @Composable
    override fun Content() {
        RoomsAndGuestsDialogView(viewModel)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val shouldPrioritizeProperty = arguments?.getBoolean(ROOMS_AND_GUEST_PRIORITIZED_PROPERTY) ?: false
        viewModel.setGlobalVars(shouldPrioritizeProperty)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                RoomsAndGuestsEvents.OnApplyClicked -> onApplyClicked()
                RoomsAndGuestsEvents.OnCancelClicked -> onCancelClicked()
                RoomsAndGuestsEvents.DisplayChildAgesNotSelected -> displayChildAgesNotSelected()
                RoomsAndGuestsEvents.NavigateTravelingWithPetsInfo -> navigateToTravelingWithPetsInfo()
                RoomsAndGuestsEvents.NavigateToRoomList -> navigateToRoomList()
            }
        }
    }

    private fun onApplyClicked() {
        navigateUp()
    }

    private fun onCancelClicked() {
        navigateUp()
    }

    private fun displayChildAgesNotSelected() {
        MRTSnackbar.makeAlertWithUserDismiss(requireView(), R.string.MISSING_CHILD_AGE_ERROR).show()
    }

    private fun navigateToTravelingWithPetsInfo() {
        findNavController().navigateSafe(R.id.action_roomsAndGuestsDialogFragment_to_travelingWithPetsInfoFragment)
    }

    private fun navigateToRoomList() {
        val bundle = bundleOf(SearchResultsFragment.SHOW_YOUR_SEARCH_ARGS_KEY to true)
        findNavController().navigateSafe(R.id.action_roomsAndGuestsDialogFragment_to_roomListFragment, bundle)
    }
}
