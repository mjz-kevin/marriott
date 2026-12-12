package com.marriott.mrt.v10.features.loyalty.account_hub.rewards_hub.viewModel

sealed class RewardsInfoDialogEvent {
    data object DismissDialog : RewardsInfoDialogEvent()

    data class NavigateToBooking(val isMGPLocationSearchRedesignEnabled: Boolean) : RewardsInfoDialogEvent()
}
