package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view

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
import com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view_model.OnboardingViewEvent
import com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.view_model.OnboardingViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class OnboardingFragment : MarriottBaseComposeFragment<OnboardingViewModel>() {

    private val args: OnboardingFragmentArgs by navArgs()
    override val viewModel: OnboardingViewModel by viewModels()

    @Composable
    override fun Content() {
        OnboardingView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                is OnboardingViewEvent.NavigateToSignIn -> navigateToSignIn()
                is OnboardingViewEvent.NavigateToJoin -> navigateToJoin()
                is OnboardingViewEvent.NavigateBackToApp -> navigateBackToApp()
            }
        }

        if (args.shouldStartJoin) {
            navigateToJoin()
        }

        if (args.shouldStartSignIn) {
            navigateToSignIn()
        }
    }

    override fun getSignInDestinationId(): Int = DESTINATION_NO_SIGN_IN_REQUIRED

    private fun navigateToSignIn() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.signInDialogFragment)
    }

    private fun navigateToJoin() {
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.joinDialogFragment)
    }

    private fun navigateBackToApp() {
        findNavController().popBackStack(R.id.onboardingFragment, true)
    }

    override fun statusBarIconDisplayColor(): StatusIconColors {
        return StatusIconColors.LIGHT
    }
}
