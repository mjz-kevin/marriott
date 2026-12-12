package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_activity_cancelled.view_model

sealed class AccountActivityCancelledRewardsEvents {
    data class DisplayErrorMessage(val errorMessage: String) : AccountActivityCancelledRewardsEvents()
    data class DisplayMessage(val message: String) : AccountActivityCancelledRewardsEvents()
    data class DisplayFullScreenProgressLoader(val isVisible: Boolean) : AccountActivityCancelledRewardsEvents()
    data object OnNavigateBack : AccountActivityCancelledRewardsEvents()
}
