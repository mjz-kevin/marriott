package com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItem

data class AccountHubWalletItem(
    val currentPoints: Int = 0,
    val previousPoints: Int = 0,
    val expiredDate: String? = null,
    val showExpirationWarning: Boolean = false,
    val rewardsLevel: RewardsLevels = RewardsLevels.BASIC,
    val shouldAnimatePoints: Boolean = false,
    val rewardsItem: WalletRewardsItem? = null,
    val giftCardItem: WalletRewardsItem? = null,
    val coBrandLoyaltyOfferItems: List<CoBrandLoyaltyOfferItem>? = null,
)

data class WalletRewardsItem(
    val total: String = "0",
    val status: WalletRewardsItemStatus? = null,
)

sealed interface WalletRewardsItemStatus {
    data class ExpiringSoon(val total: Int) : WalletRewardsItemStatus
    data object New : WalletRewardsItemStatus

    @Composable
    fun color() =
        when (this) {
            is ExpiringSoon -> colors.attentionText
            New -> colors.successText
        }

    @Composable
    fun text() =
        stringResource(
            when (this) {
                is ExpiringSoon -> R.string.ACCOUNT_HUB_QUICK_MY_REWARDS_BADGE_EXPIRING
                New -> R.string.ACCOUNT_HUB_QUICK_MY_REWARDS_BADGE_NEW
            }
        )
}
