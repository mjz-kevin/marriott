package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model

import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.QuickAccessItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.RedeemEarnContent

sealed class MyAccountSignedOutIntent {
    data class NavigateToBenefitDetail(val levelType: RewardLevelTypes.RewardsLevels) : MyAccountSignedOutIntent()
    data object NavigateToSignIn : MyAccountSignedOutIntent()
    data object NavigateToJoin : MyAccountSignedOutIntent()
    data class SwitchAppearanceLightStatusBars(val isAppearanceLightStatusBars: Boolean) : MyAccountSignedOutIntent()
    data class OnQuickAccessItemClicked(val type: QuickAccessItem.Type) : MyAccountSignedOutIntent()

    data class OnMerchandisingClick(
        val index: Int,
        val item: RedeemEarnContent,
        val mbox: String,
    ) : MyAccountSignedOutIntent()

    data class OnMerchandisingImpression(
        val index: Int,
        val item: RedeemEarnContent,
        val mbox: String
    ) : MyAccountSignedOutIntent()
}
