package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.protect_your_account.view

import android.os.Bundle
import android.view.View
import androidx.activity.ComponentDialog
import androidx.activity.addCallback
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.common.main.MainActivity
import com.marriott.mrt.v10.features.common.mfa.view.MFAFragmentArgs
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model.ProtectYourAccountDialogEvent
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model.ProtectYourAccountDialogViewModel
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint

/**
 * This screen/dialog is presented to the user as an onBoarding after sign or from settings if user has not opted/agreed
 * for multi-factor authentication. Prompt to enhance security through MFA.
 */
@AndroidEntryPoint
class ProtectYourAccountPhaseOneFragment : MarriottBaseComposeBottomSheetDialogFragment<ProtectYourAccountDialogViewModel>() {

    override val viewModel: ProtectYourAccountDialogViewModel by viewModels()

    @Composable
    override fun Content() {
        ProtectYourAccountView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                ProtectYourAccountDialogEvent.NavigateCloseEvent -> handleCloseClick()
                ProtectYourAccountDialogEvent.NavigateToNotificationModalFragment -> navigateToNotificationModalFragment()
                ProtectYourAccountDialogEvent.NavigateToMarketingConsentFragment -> navigateToMarketingConsentFragment()
                is ProtectYourAccountDialogEvent.NavigateToMFAFragment -> {
                    findNavController().navigateSafeNestedGraph(
                            nestedGraphId = R.id.mfa_10,
                            resId = R.id.mfaFragment,
                            args = MFAFragmentArgs(
                                    navigateTo = it.navigateTo.orEmpty(),
                                    shouldUpdateAuthPref = true,
                                    isMFAEnabled = true
                            ).toBundle()
                    )
                }
            }

        }

        (dialog as ComponentDialog).onBackPressedDispatcher.addCallback(viewLifecycleOwner) {
            viewModel.onCloseClicked()
        }
    }

    private fun navigateToNotificationModalFragment() {
        navigateUp()
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.enableNotificationFragment)
    }

    private fun navigateToMarketingConsentFragment() {
        navigateUp()
        findNavController().navigateSafeNestedGraph(R.id.sign_in, R.id.marketingPushNotificationNudgeFragment)
    }

    private fun handleCloseClick() {
        if (activity is MainActivity) {
            (activity as MainActivity).onEnhancedSecurityNudgeClosed()
        }

        navigateUp()
    }
}
