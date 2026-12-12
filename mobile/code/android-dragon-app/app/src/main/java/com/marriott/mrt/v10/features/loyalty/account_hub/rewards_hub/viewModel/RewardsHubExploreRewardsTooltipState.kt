package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

data class RewardsHubExploreRewardsTooltipState(
        @DrawableRes val exploreRewardsIcon: Int = R.drawable.rewards_fna_10,
        @StringRes val exploreRewardsTitleText: Int = R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_TITLE,
        @StringRes val exploreRewardsSubTitleText: Int = R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_SUB_TITLE,
        @StringRes val exploreRewardsHowToEarnText: Int = R.string.ACCOUNT_TAB_REWARDS_FREE_NIGHT_AWARDS_HOW_TO_EARN_DESC,
        @StringRes val exploreRewardsHowToEarnHeaderText: Int = R.string.ACCOUNT_TAB_REWARDS_HUB_TOOLTIP_HOW_TO_EARN_TITLE,
        @StringRes val exploreRewardsButtonText: Int = R.string.LEARN_MORE,
        val isGiftCard: Boolean = true
)
