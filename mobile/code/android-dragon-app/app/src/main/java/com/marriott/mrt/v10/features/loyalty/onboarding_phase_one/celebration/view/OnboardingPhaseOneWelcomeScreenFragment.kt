package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.celebration.view

import android.graphics.Color
import android.os.Bundle
import android.view.View
import androidx.core.net.toUri
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.databinding.LoyaltyFragmentOnboardingPhaseOneWelcomeCelebration10Binding
import com.marriott.mrt.v10.core.android_components.view.Inflater
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseDataBindingBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.celebration.view_model.OnboardingPhaseOneWelcomeCelebrationEvents
import com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.celebration.view_model.OnboardingPhaseOneWelcomeCelebrationViewModel
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import dagger.hilt.android.AndroidEntryPoint

/**
 * Fragment contains the UI for [OnboardingPhaseOneWelcomeScreenFragment] screen
 * Invision Link : @see [this](https://marriott.invisionapp.com/console/N.App-Redesign---Loyalty-ckqn0bnyt7gzh01v2q5lyyey3/clinu44wm1yxn01b85kmy7c0r/play)
 */
@AndroidEntryPoint
class OnboardingPhaseOneWelcomeScreenFragment :
        MarriottBaseDataBindingBottomSheetDialogFragment<LoyaltyFragmentOnboardingPhaseOneWelcomeCelebration10Binding, OnboardingPhaseOneWelcomeCelebrationViewModel>() {

    override val viewModel: OnboardingPhaseOneWelcomeCelebrationViewModel by viewModels()

    companion object {
        val TAG: String by lazy {
            OnboardingPhaseOneWelcomeScreenFragment::class.java.simpleName
                    ?: "OnboardingPhaseOneWelcomeScreenFragment"
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { events ->
            when (events) {
                OnboardingPhaseOneWelcomeCelebrationEvents.NavigateBack -> dismiss()
                OnboardingPhaseOneWelcomeCelebrationEvents.NavigateToHome -> dismiss()
                OnboardingPhaseOneWelcomeCelebrationEvents.NavigateToAccountDetails -> navigateToAccountDetails()
                OnboardingPhaseOneWelcomeCelebrationEvents.StartConfetti -> showConfetti()
                is OnboardingPhaseOneWelcomeCelebrationEvents.NavigateToBookATrip -> navigateToBookATrip(
                    events.isMGPLocationSearchRedesignEnabled
                )
                is OnboardingPhaseOneWelcomeCelebrationEvents.MboxNavigation -> navigateToMboxDetail(events.uri)
            }
        }
    }

    override fun bindingInflater(): Inflater<LoyaltyFragmentOnboardingPhaseOneWelcomeCelebration10Binding> =
            LoyaltyFragmentOnboardingPhaseOneWelcomeCelebration10Binding::inflate

    override fun onDialogShow(bottomSheetDialog: BottomSheetDialog) {
        super.onDialogShow(bottomSheetDialog)
        // set background to be transparent for this bottom sheet dialog so the logo can
        // overhang the bottom sheet and the confetti will appear above it
        bottomSheetDialog.window?.decorView?.findViewById<View>(R.id.design_bottom_sheet)
            ?.setBackgroundColor(Color.TRANSPARENT)
    }

    private fun navigateToBookATrip(isMGPLocationSearchRedesignEnabled: Boolean) {
        dismiss()
        MGPSearchUtils.getFragmentNavigationToSearchLocationId(
                origin = TAG,
                isRedesignEnabled = isMGPLocationSearchRedesignEnabled
        ) {
            startActivity(
                    MRTNavigationBuilder(
                            deepLinkGraphId = R.navigation.home_10,
                            deepLinkDestinationId = it
                    ).buildIntent(context)
            )
        }
    }

    private fun navigateToAccountDetails() {
        dismiss()
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.loyalty_account_hub_10,
                        R.id.accountHubFragment
                ).buildIntent(context)
        )
    }

    private fun showConfetti() {
        binding.confettiAnimationView.setAnimation(R.raw.basic_member_celebration_confetti_10)
        binding.confettiAnimationView.playAnimation()
    }

    private fun navigateToMboxDetail(uri: String) {
        dismiss()
        startActivity(
                MRTNavigationBuilder(deepLinkUri = uri.toUri())
                        .buildIntent(context)
        )
    }

}
