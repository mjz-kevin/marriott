package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel

sealed interface GiftCardDetailsIntent {
    data object OnNavigateBackClick : GiftCardDetailsIntent
    data object OnLockCardClick : GiftCardDetailsIntent
    data object OnReportLostClick : GiftCardDetailsIntent
    data object OnRemoveCardClick : GiftCardDetailsIntent
    data object OnRedeemGiftCardClick : GiftCardDetailsIntent
    data object OnViewMoreTransactionHistoryClick : GiftCardDetailsIntent
    data object OnRetryTransactionHistoryClick : GiftCardDetailsIntent
    data object OnLockCardConfirm : GiftCardDetailsIntent
    data object OnReportLostConfirm : GiftCardDetailsIntent
    data object OnRemoveCardConfirm : GiftCardDetailsIntent
    data object OnLockCardCancel : GiftCardDetailsIntent
    data object OnReportLostCancel : GiftCardDetailsIntent
    data object OnRemoveCardCancel : GiftCardDetailsIntent
    data class OnLockSwitchChanged(val isChecked: Boolean) : GiftCardDetailsIntent
    data class OnToggleTransactionList(val isTransactionListVisible: Boolean) : GiftCardDetailsIntent
}
