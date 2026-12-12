package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel

sealed class GiftCardDetailsEvent {
    data class OnNavigateBack(val isCardRemoved: Boolean = false) : GiftCardDetailsEvent()
    data object OnRemoveCardClicked : GiftCardDetailsEvent()
    data object NavigateToReportLostDialog : GiftCardDetailsEvent()
    data object NavigateToLockCardDialog : GiftCardDetailsEvent()
    data object NavigateToRedeemGiftCardDialogFragment : GiftCardDetailsEvent()
    data class OnErrorShowMessage(val errorMessage: String) : GiftCardDetailsEvent()
    data class OnHRTAPIFailShowMessage(val errorMessage: Int) : GiftCardDetailsEvent()
}
