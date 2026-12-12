package com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model

import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.QuickAccessItem

sealed class MyAccountSignedOutEvents {
    data object NavigateToSignIn : MyAccountSignedOutEvents()
    data object NavigateToCreateAccount : MyAccountSignedOutEvents()
    data class NavigateToBenefitDetail(val levelType: RewardLevelTypes.RewardsLevels) : MyAccountSignedOutEvents()
    data class SwitchAppearanceLightStatusBars(val isAppearanceLightStatusBars: Boolean) : MyAccountSignedOutEvents()
    data class OnQuickAccessItemClicked(val type: QuickAccessItem.Type) : MyAccountSignedOutEvents()
    data object UserSignedIn : MyAccountSignedOutEvents()
    data object UserNotSignedIn : MyAccountSignedOutEvents()
    data class NavigateToWeb(val url: String, val title: String? = null) : MyAccountSignedOutEvents()
}
