package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.view

import android.os.Bundle
import android.view.View
import androidx.compose.runtime.Composable
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.marriott.mrt.R
import com.marriott.mrt.core.vm.observeEvents
import com.marriott.mrt.v10.core.android_components.view.MarriottBaseComposeFragment
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubEvent
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.RewardsHubViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.adapter_model.RewardTypeToExplore
import com.marriott.mrt.v10.features.web.WebController
import com.marriott.mrt.v10.ui.common.navigation.navigateSafe
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class RewardsHubFragment : MarriottBaseComposeFragment<RewardsHubViewModel>() {

    companion object {
        val TAG: String by lazy {
            RewardsHubFragment::class.java.simpleName ?: "RewardsHubFragment"
        }
    }

    @Inject
    lateinit var webController: WebController

    override val viewModel: RewardsHubViewModel by viewModels()

    override fun statusBarIconDisplayColor(): StatusIconColors {
        return StatusIconColors.LIGHT
    }

    override fun getSignInDestinationId(): Int = R.id.myAccountSignedOutFragment

    @Composable
    override fun Content() {
        RewardsHubView(viewModel)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.observeEvents(lifecycleScope) {
            when (it) {
                RewardsHubEvent.NavigateBack -> navigateBack()
                RewardsHubEvent.NavigateToPromotionLanding -> navigateToPromotionsListFragment()
                is RewardsHubEvent.NavigateToWebView -> navigateToWebViewFragment(it.url)
                is RewardsHubEvent.NavigateToExploreRewardsTooltip -> {
                    navigateToExploreRewardsTooltipFragment(it.rewardTypeToExplore)
                }
                is RewardsHubEvent.ShowRewardDetailBottomSheet -> {
                    navigateToRewardInfoDialogFragment(
                            it.rewardsImage,
                            it.rewardLevelType,
                            it.rewardName,
                            it.expireDate
                    )
                }
            }
        }
    }

    private fun navigateToWebViewFragment(url: String) {
        webController.openWeb(url, activity) {
            findNavController().navigateSafe(
                    RewardsHubFragmentDirections.actionRewardsHubFragmentToWebViewFragment(it)
            )
        }
    }

    private fun navigateToPromotionsListFragment() {
        val action = RewardsHubFragmentDirections
                .actionRewardsHubFragmentToPromotionLandingFragment(promotionId = "")
        findNavController().navigateSafe(action)
    }

    private fun navigateToExploreRewardsTooltipFragment(rewardTypeToExplore: RewardTypeToExplore) {
        findNavController().navigateSafe(
                RewardsHubFragmentDirections.actionRewardsHubFragmentToRewardsHubExploreRewardsTooltipFragment(
                        rewardTypeToExplore = rewardTypeToExplore
                )
        )
    }

    private fun navigateToRewardInfoDialogFragment(
            rewardsImage: Int,
            rewardLevelCode: String?,
            rewardName: String,
            expireDate: String
    ) {
        findNavController().navigateSafe(
                RewardsHubFragmentDirections.actionRewardsHubFragmentToRewardsInfoDialogFragment(
                        rewardsTypeIcon = rewardsImage,
                        rewardLevelCode = rewardLevelCode,
                        rewardName = rewardName,
                        expireDate = expireDate
                )
        )
    }
}
