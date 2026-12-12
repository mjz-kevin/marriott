package com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model.LifetimeStatusEvents
import com.marriott.mrt.v10.features.loyalty.sub_features.lifetime_status.view_model.LifetimeStatusViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LifetimeStatusFragment :
        MarriottBaseComposeFragment<LifetimeStatusViewModel>() {

    override val viewModel: LifetimeStatusViewModel by viewModels()

    @Composable
    override fun Content() {
        LifetimeStatusView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(
                lifecycleScope
        ) { viewState ->
            when (viewState) {
                is LifetimeStatusEvents.NavigateBackEvent -> navigateBack()
                LifetimeStatusEvents.NavigateShareFragment -> navigateToShareFragment()

            }
        }
    }

    override fun getSignInDestinationId() = R.id.myAccountSignedOutFragment

    private fun navigateToShareFragment() {
        findNavController().navigateSafe(
                LifetimeStatusFragmentDirections.actionLifetimeStatusFragmentToActionableSharingDialogFragment()
        )
    }

}
