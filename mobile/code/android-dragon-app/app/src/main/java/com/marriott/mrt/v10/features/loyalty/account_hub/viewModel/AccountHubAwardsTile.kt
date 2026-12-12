package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel

import androidx.annotation.DrawableRes

data class AccountHubAwardsItem(
        val title: String,
        val oldBadgeCount: Int = 0,
        val latestBadgeCount: Int = 0,
        val rewardsType: RewardsType = RewardsType.FNA,
        @DrawableRes val drawableSrc: Int,
        var shouldAnimate: Boolean = false
)

enum class RewardsType {
    FNA, //Free Night Awards
    NUA //Nightly Upgrade Awards
}
