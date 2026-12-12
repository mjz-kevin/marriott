package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel

import com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel.adapter_model.RewardTypeToExplore

sealed class RewardsHubEvent {
    data object NavigateBack : RewardsHubEvent()
    data class ShowRewardDetailBottomSheet(
            val rewardsImage: Int,
            val rewardLevelType: String?,
            val rewardName: String,
            val expireDate: String
    ) : RewardsHubEvent()

    data object NavigateToPromotionLanding : RewardsHubEvent()
    data class NavigateToWebView(val url: String) : RewardsHubEvent()
    data class NavigateToExploreRewardsTooltip(
            val rewardTypeToExplore: RewardTypeToExplore
    ) : RewardsHubEvent()
}
