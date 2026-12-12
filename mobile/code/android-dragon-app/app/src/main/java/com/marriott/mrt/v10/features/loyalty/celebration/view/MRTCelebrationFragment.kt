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
import com.marriott.mrt.v10.features.common.main.MainViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.benefits.view.AccountHubBenefitsFragmentArgs
import com.marriott.mrt.v10.features.loyalty.actionable_sharing.view.CelebrationActionableSharingFragmentArgs
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.MRTCelebrationEvents
import com.marriott.mrt.v10.features.loyalty.celebration.view_model.MRTCelebrationViewModel
import com.marriott.mrt.v10.ui.common.navigation.MRTNavigationBuilder
import com.marriott.mrt.v10.ui.common.navigation.navigateSafeNestedGraph
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MRTCelebrationFragment : MarriottBaseComposeBottomSheetDialogFragment<MRTCelebrationViewModel>() {

    private val args by navArgs<MRTCelebrationFragmentArgs>()

    companion object {
        val TAG = MRTCelebrationFragment::class.simpleName
    }

    override val viewModel: MRTCelebrationViewModel by viewModels()

    @Composable
    override fun Content() {
        MRTCelebrationView(viewModel = viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) { events ->
            when (events) {
                MRTCelebrationEvents.NavigateBack -> dismiss()
                MRTCelebrationEvents.NavigateToExploreHotels -> navigateToExploreHotels()
                is MRTCelebrationEvents.NavigateToBenefitsFragment -> navigateToBenefitsFragment(events.level)
                is MRTCelebrationEvents.NavigateToShare -> navigateToShare(events.celebrationType)
            }
        }

        viewModel.setCelebrationType(args.celebrationType)
        when (args.celebrationType) {
            MainViewModel.CelebrationTypes.BIRTHDAY_CELEBRATION.name -> {
                /**
                 * Set the flag to true so that celebration is not shown
                 * again
                 */
                viewModel.setIsBirthdayCelebrationShown()
            }
        }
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

    private fun navigateToBenefitsFragment(level: String) {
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