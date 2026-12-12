package com.marriott.mrt.v10.features.trips.sub_features.reserve_ride.view

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.trips.sub_features.reserve_ride.view_model.ReserveRideBottomSheetViewModel
import com.marriott.mrt.v10.features.trips.sub_features.reserve_ride.view_model.ReserveRideEvents
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ReserveRideBottomSheetFragment :
    MarriottBaseComposeBottomSheetDialogFragment<ReserveRideBottomSheetViewModel>() {
    @Composable
    override fun Content() {
        ReserveRideBottomSheetView(viewModel)
    }

    override val viewModel: ReserveRideBottomSheetViewModel by viewModels()

    val args: ReserveRideBottomSheetFragmentArgs by navArgs()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        viewModel.init(latitude = args.latitude, longitude = args.longitude, address = args.address)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                ReserveRideEvents.NavigateBack -> dismissDialog()
                is ReserveRideEvents.NavigateToUberApp -> navigateToUberApp(
                        deeplLink = event.deepLink
                )
            }
        }
    }

    /**
     * Dismiss dialog
     */
    private fun dismissDialog() {
        navigateUp()
    }

    /**
     * Deep links into the Uber app's reserve ride flow
     * Navigates to the Uber app using a deep link so the user can either...
     * 1) Reserve an Uber Ride
     * 2) Link accounts to earn points
     */
    private fun navigateToUberApp(deeplLink: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(deeplLink))
        startActivity(intent)
    }
}
