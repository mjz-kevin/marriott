package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model

import androidx.compose.runtime.Composable
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.view.WalletMemberCardView

data class WalletMemberCardItem(
    val cardNumber: String,
    val points: Int,
    val userName: String,
    val level: RewardLevelTypes.RewardsLevels,
) : WalletDetailComposeItem {

    @Composable
    override fun Content(processIntent: (WalletDetailIntent) -> Unit) {
        WalletMemberCardView(
            item = this,
            processIntent = processIntent,
        )
    }
}
