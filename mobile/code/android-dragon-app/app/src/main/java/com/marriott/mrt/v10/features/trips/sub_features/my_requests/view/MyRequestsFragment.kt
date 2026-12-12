package com.marriott.mrt.v10.features.trips.sub_features.my_requests.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.MyRequestsEvents
import com.marriott.mrt.v10.features.trips.sub_features.my_requests.view_model.MyRequestsViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

/**
 * View for handling the services requested by the user.
 */
@AndroidEntryPoint
class MyRequestsFragment :
        MarriottBaseComposeFragment<MyRequestsViewModel>() {

    private val args: MyRequestsFragmentArgs by navArgs()

    override val viewModel: MyRequestsViewModel by viewModels()

    @Composable
    override fun Content() {
        MyRequestsView(viewModel = viewModel)
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.getTripDetails(tripId = args.tripId)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                MyRequestsEvents.NavigateBack -> navigateBack()
                is MyRequestsEvents.NavigateToChat -> navigateToChat()
            }
        }
    }

    override fun getSignInDestinationId(): Int = R.id.tripsSignedOutFragment
    
    private fun navigateToChat() {
        val action = MyRequestsFragmentDirections.actionMyRequestsFragmentToChatMessage(
                confirmationCode = args.tripId
        )
        findNavController().navigateSafe(action)
    }
}
