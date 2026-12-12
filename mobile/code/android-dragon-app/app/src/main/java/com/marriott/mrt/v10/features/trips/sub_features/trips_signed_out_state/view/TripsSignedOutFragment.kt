package com.marriott.mrt.v10.features.trips.sub_features.trips_signed_out_state.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_IS_SIGN_IN
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.trips.sub_features.trips_signed_out_state.view_model.TripsSignedOutEvents
import com.marriott.mrt.v10.features.trips.sub_features.trips_signed_out_state.view_model.TripsSignedOutViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TripsSignedOutFragment :
        MarriottBaseComposeFragment<TripsSignedOutViewModel>() {

    override val viewModel: TripsSignedOutViewModel by viewModels()

    override fun getSignInDestinationId() = DESTINATION_IS_SIGN_IN

    override fun bottomNavigationDisplayBehaviour() = BottomNavigationDisplayBehaviour.SHOW

    @Composable
    override fun Content() {
        TripsSignedOutView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(
                lifecycleScope
        ) { viewState ->
            when (viewState) {
                // Sign In
                is TripsSignedOutEvents.NavigateToSignIn -> navigateToSignIn()
                //Create Account
                TripsSignedOutEvents.NavigateToCreateAccount -> navigateToCreateAccount()
                //Look up reservation
                TripsSignedOutEvents.NavigateToLookUpReservation -> navigateToLookUpReservation()
            }
        }
    }

    private fun navigateToSignIn() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.signInDialogFragment)
    }

    private fun navigateToCreateAccount() {
        viewModel.saveIsNewJoinerFromTrips(true)
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.joinDialogFragment)
    }

    private fun navigateToLookUpReservation() {
        findNavController().navigateSafe(R.id.action_tripsSignedOutFragment_to_findReservationFragment)
    }
}
