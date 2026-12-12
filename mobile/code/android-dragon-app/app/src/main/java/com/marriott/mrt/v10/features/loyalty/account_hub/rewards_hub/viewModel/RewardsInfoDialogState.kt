package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class RewardsInfoDialogState(
        @DrawableRes val icon: Int? = null,
        val rewardLevelCode: String? = null,
        val title: String? = null,
        val subtitle: String? = null,
        @StringRes val howToRedeemTitle: Int? = null,
        @StringRes val howToRedeemBody: Int? = null,
        val noteText: String? = null,
        @StringRes val buttonText: Int? = null,
        val buttonVisibility: Boolean = false
)