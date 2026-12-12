package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.marriott.mrt.R

data class RewardsHubState(
        val rewardSections: List<RewardsSection>? = null,
        val rewardsLevelType: String? = null,
        val isScreenLoading: Boolean = true,
        val isCoBrandUser: Boolean = false,
        val creditCardUrl: String? = null
)

data class RewardsSection(
        @StringRes val titleRes: Int,
        val awardsCount: Int?,
        val items: List<RewardDetailTileItem>
)

data class RewardDetailTileItem(
        @DrawableRes
        val rewardTypeIcon: Int = R.drawable.ic_fna_10,
        val rewardName: String,
        val expiryMessage: String,
        val isExpiring: Boolean
)