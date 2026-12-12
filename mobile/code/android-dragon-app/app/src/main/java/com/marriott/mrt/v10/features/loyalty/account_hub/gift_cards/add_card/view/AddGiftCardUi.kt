package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view_model.AddGiftCardIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view_model.AddGiftCardState

internal object AddGiftCardUi : BaseComposeUI<AddGiftCardState, AddGiftCardIntent>() {
    @Composable
    override fun BuildUI(
        state: AddGiftCardState,
        processIntent: (AddGiftCardIntent) -> Unit,
    ) {
        val cardNumberErrorMessage = state.cardNumberError?.let { stringResource(it) }
        val cardPinErrorMessage = state.pinError?.let { stringResource(it) }

        AddGiftCardBottomSheet(
            isFailedAddingCard = state.showAddGiftCardFailedMessage,
            cardNumber = state.giftCardNumber,
            cardPin = state.pin,
            cardNumberErrorMessage = cardNumberErrorMessage,
            cardPinErrorMessage = cardPinErrorMessage,
            isSaveButtonLoading = state.isSaveButtonLoading,
            onCardNumberChange = { input ->
                val newText = input.filter { it.isDigit() }
                processIntent(AddGiftCardIntent.OnCardNumberEdit(newText))
            },
            onPinChange = { input ->
                val newText = input.filter { it.isDigit() }
                processIntent(AddGiftCardIntent.OnCardPinEdit(newText))
            },
            processIntent = processIntent,
            onDismiss = { processIntent(AddGiftCardIntent.OnCancelClick) }
        )
    }
}
