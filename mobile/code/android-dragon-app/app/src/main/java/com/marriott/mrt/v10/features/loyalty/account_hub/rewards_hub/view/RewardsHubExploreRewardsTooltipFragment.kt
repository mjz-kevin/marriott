package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.view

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
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubExploreRewardsTooltipEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubExploreRewardsTooltipViewModel
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch
import javax.inject.Inject

@AndroidEntryPoint
class RewardsHubExploreRewardsTooltipFragment :
    MarriottBaseComposeBottomSheetDialogFragment<RewardsHubExploreRewardsTooltipViewModel>() {

    @Inject
    lateinit var webController: WebController

    private val args: RewardsHubExploreRewardsTooltipFragmentArgs by navArgs()

    @Composable
    override fun Content() {
        RewardsHubExploreRewardsTooltipView(viewModel)
    }

    override val viewModel: RewardsHubExploreRewardsTooltipViewModel by viewModels()

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        viewModel.buildTooltipContent(args.rewardTypeToExplore)
        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                RewardsHubExploreRewardsTooltipEvent.DismissTooltip -> navigateUp()
                is RewardsHubExploreRewardsTooltipEvent.NavigateToWebView -> navigateToWebView(it.url)
            }
        }
    }

    private fun navigateToWebView(url: String) {
        webController.openWeb(
            urlStr = url,
            fragment = this,
            onNavigateComplete = {
                // ensure to run on main thread
                lifecycleScope.launch {
                    navigateUpIfTooltipIsStillVisible()
                }
            }
        ) {
            findNavController().navigateSafe(
                RewardsHubExploreRewardsTooltipFragmentDirections
                    .actionRewardsHubExploreRewardsTooltipFragmentToWebViewFragment(it)
            )
        }
    }

    private fun navigateUpIfTooltipIsStillVisible() {
        if (findNavController().currentDestination?.id == R.id.rewardsHubExploreRewardsTooltipFragment) {
            navigateUp()
        }
    }
}
