package com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.DESTINATION_NO_SIGN_IN_REQUIRED
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view_model.EligibleAwardsEvents
import com.marriott.mrt.v10.features.booking.sub_features.eligible_awards.view_model.EligibleAwardsViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EligibleAwardsFragment :
        MarriottBaseComposeFragment<EligibleAwardsViewModel>() {

    override val viewModel: EligibleAwardsViewModel by viewModels()

    private val args: EligibleAwardsFragmentArgs by navArgs()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.initializeAwardList(args.eligibleFNAsList.toList(), args.cartId)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                EligibleAwardsEvents.NavigateBack -> navigateBack()
                EligibleAwardsEvents.NavigateToAllAwards -> navigateToAllAwardScreen()
                is EligibleAwardsEvents.DisplayMessage -> showMessageSnackbarWithUserDismiss(it.message)
                is EligibleAwardsEvents.DisplayErrorMessage -> {
                    showAlertSnackbarWithUserDismiss(getString(it.errorMsgId))
                    navigateBack()
                }
            }
        }
    }

    @Composable
    override fun Content() {
        EligibleAwardsView(viewModel = viewModel)
    }

    override fun getSignInDestinationId() = DESTINATION_NO_SIGN_IN_REQUIRED

    private fun navigateToAllAwardScreen() {
        findNavController().navigateSafe(R.id.action_eligibleAwardsFragment_to_freeNightAwardsInfoFragment)
    }

}
