package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel

sealed class RewardsHubExploreRewardsTooltipEvent {
    data object DismissTooltip : RewardsHubExploreRewardsTooltipEvent()
    data class NavigateToWebView(val url: String) : RewardsHubExploreRewardsTooltipEvent()
}
