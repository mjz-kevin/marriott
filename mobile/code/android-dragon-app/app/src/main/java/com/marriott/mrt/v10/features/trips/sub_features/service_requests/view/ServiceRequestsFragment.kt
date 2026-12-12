package com.marriott.mrt.v10.features.trips.sub_features.service_requests.view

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
import com.marriott.mrt.v10.core.util.PhoneUtils.safeNavigateToDialer
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.ServiceRequestEvents
import com.marriott.mrt.v10.features.trips.sub_features.service_requests.view_model.ServiceRequestsViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ServiceRequestsFragment :
    MarriottBaseComposeFragment<ServiceRequestsViewModel>() {

    private val args: ServiceRequestsFragmentArgs by navArgs()
    override val viewModel: ServiceRequestsViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.getTripDetails(tripId = args.tripId)

        viewModel.observeEvents(lifecycleScope) { event ->
            when (event) {
                ServiceRequestEvents.NavigateBack -> navigateBack()
                ServiceRequestEvents.NavigateToMyRequests -> navigateToMyRequests()
                is ServiceRequestEvents.NavigateToPhoneCall -> startPhoneCallIntent(
                        event.phoneNumber
                )

                is ServiceRequestEvents.NavigateToServiceOptions -> navigateToServiceRequestOptions(
                        event.categoryId
                )
            }
        }
    }

    @Composable
    override fun Content() {
        ServiceRequestsView(viewModel = viewModel)
    }

    override fun getSignInDestinationId(): Int = R.id.tripsSignedOutFragment

    private fun navigateToServiceRequestOptions(categoryId: String) {
        val action = ServiceRequestsFragmentDirections.actionServiceRequestToServiceOptions(
                tripId = args.tripId,
                categoryId = categoryId
        )
        findNavController().navigateSafe(action)
    }

    private fun navigateToMyRequests() {
        val action = ServiceRequestsFragmentDirections.actionServiceRequestToMyRequests(
                tripId = args.tripId
        )
        findNavController().navigateSafe(action)
    }

    private fun startPhoneCallIntent(phoneNumber: String) {
        safeNavigateToDialer(phoneNumber)
    }
}
