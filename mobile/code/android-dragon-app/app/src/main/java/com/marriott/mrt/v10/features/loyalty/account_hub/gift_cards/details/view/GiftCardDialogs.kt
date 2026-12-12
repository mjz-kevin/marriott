package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Dialog
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsState

@Composable
fun GiftCardDialogs(
    state: GiftCardDetailsState,
    processIntent: (GiftCardDetailsIntent) -> Unit
) {
    if (state.showLockCardDialog) {
        Dialog(
            title = stringResource(R.string.GIFT_CARD_LOCK_CARD_DIALOG_TITLE),
            message = stringResource(R.string.GIFT_CARD_LOCK_CARD_DIALOG_MESSAGE),
            positiveAction = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_LOCK_CARD_DIALOG_POSITIVE_BUTTON_LABEL),
            negativeAction = stringResource(R.string.CANCEL_BUTTON_TITLE),
            cancelable = false
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive -> {
                    processIntent(GiftCardDetailsIntent.OnLockCardConfirm)
                }
                DialogSelection.Negative, DialogSelection.Cancel -> {
                    processIntent(GiftCardDetailsIntent.OnLockCardCancel)
                }
            }
        }
    }

    if (state.showReportLostDialog) {
        Dialog(
            title = stringResource(R.string.GIFT_CARD_REPORT_LOST_DIALOG_TITLE),
            message = stringResource(R.string.GIFT_CARD_REPORT_LOST_DIALOG_MESSAGE),
            positiveAction = stringResource(R.string.GIFT_CARD_REPORT_LOST_CONFIRM_BUTTON),
            negativeAction = stringResource(R.string.CANCEL_BUTTON_TITLE),
            cancelable = false
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive -> {
                    processIntent(GiftCardDetailsIntent.OnReportLostConfirm)
                }
                DialogSelection.Negative, DialogSelection.Cancel -> {
                    processIntent(GiftCardDetailsIntent.OnReportLostCancel)
                }
            }
        }
    }

    if (state.showRemoveCardDialog) {
        Dialog(
            title = stringResource(R.string.GIFT_CARD_REMOVE_CARD_DIALOG_TITLE),
            message = stringResource(R.string.GIFT_CARD_REMOVE_CARD_DIALOG_MESSAGE),
            positiveAction = stringResource(R.string.GIFT_CARD_REMOVE_CARD_CONFIRM_BUTTON),
            negativeAction = stringResource(R.string.CANCEL_BUTTON_TITLE),
            cancelable = false
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive -> {
                    processIntent(GiftCardDetailsIntent.OnRemoveCardConfirm)
                }
                DialogSelection.Negative, DialogSelection.Cancel -> {
                    processIntent(GiftCardDetailsIntent.OnRemoveCardCancel)
                }
            }
        }
    }
}
