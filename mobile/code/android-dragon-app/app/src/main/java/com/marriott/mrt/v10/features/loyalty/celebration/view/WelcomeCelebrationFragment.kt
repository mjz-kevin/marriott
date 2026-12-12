package com.marriott.mrt.v10.features.loyalty.celebration.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeBottomSheetDialogFragment
import com.marriott.mrt.v10.features.booking.common.MGPSearchUtils
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view.AccountHubBenefitsFragmentArgs
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view.CelebrationActionableSharingFragmentArgs
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.WelcomeCelebrationEvents
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.WelcomeCelebrationViewModel
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class WelcomeCelebrationFragment :
        MarriottBaseComposeBottomSheetDialogFragment<WelcomeCelebrationViewModel>() {

    override val viewModel: WelcomeCelebrationViewModel by viewModels()

    private val args by navArgs<WelcomeCelebrationFragmentArgs>()

    companion object {
        val TAG: String by lazy {
            WelcomeCelebrationFragment::class.java.simpleName ?: "WelcomeCelebrationFragment"
        }
    }

    @Composable
    override fun Content() {
        WelcomeCelebrationView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { events ->
            when (events) {
                WelcomeCelebrationEvents.NavigateBack -> dismiss()
                WelcomeCelebrationEvents.NavigateToExploreHotels -> navigateToExploreHotels()
                is WelcomeCelebrationEvents.NavigateToBenefits -> navigateToBenefits(
                        events.level
                )
                is WelcomeCelebrationEvents.NavigateToBookATrip -> navigateToBookATrip(
                        events.isMGPLocationSearchRedesignEnabled
                )
                is WelcomeCelebrationEvents.NavigateToShare -> navigateToShare(events.celebrationType)
            }
        }

        viewModel.setCelebrationTypeAndUpdateUI(args.celebrationType)
    }
    
    private fun navigateToExploreHotels() {
        dismiss()
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.home_10,
                        R.id.homeFragment
                ).buildIntent(context)
        )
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

    private fun navigateToBenefits(level: String) {
        dismiss()
        val args = AccountHubBenefitsFragmentArgs(benefitsLevel = level)
        startActivity(
                MRTNavigationBuilder(
                        R.navigation.loyalty_account_hub_10,
                        R.id.benefitsFragment
                ).addExtras(args.toBundle()).buildIntent(context)
        )
    }

    private fun navigateToShare(celebrationType: String) {
        val args = CelebrationActionableSharingFragmentArgs(celebrationType = celebrationType)
        findNavController()
                .navigateSafeNestedGraph(
                        R.id.sign_in,
                        R.id.celebrationActionableSharingFragment,
                        args.toBundle()
                )
    }
}
