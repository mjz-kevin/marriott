package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view_model

import android.content.res.Resources
import androidx.lifecycle.viewModelScope
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_components.core.MarriottBaseComposeViewModel
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardModel
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.usecase.GetGiftCardsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject

@SuppressWarnings("UnusedPrivateProperty")
@HiltViewModel
class AddGiftCardViewModel @Inject constructor(
    private val getGiftCardsUseCase: GetGiftCardsUseCase,
    private val mrtContentResolver: MRTContentResolver
) : MarriottBaseComposeViewModel<AddGiftCardState, AddGiftCardEvent, AddGiftCardIntent>() {

    companion object {
        /** Minimum flattened digit count required to add a gift card. */
        private const val MIN_GIFT_CARD_DIGITS = 8

        /** Maximum flattened digit count */
        private const val MAX_GIFT_CARD_DIGITS = 25

        internal const val PIN_NUMBER_LENGTH = 4
    }

    val giftCardNumberWatcher: (String) -> Unit = { input ->
        val flattenGiftCardNumber = input.take(MAX_GIFT_CARD_DIGITS)
        if (flattenGiftCardNumber.length in MIN_GIFT_CARD_DIGITS..MAX_GIFT_CARD_DIGITS) {
            removeGiftCardErrorText()
        }
        removeAddGiftCardFailedMessage()
        updateState {
            copy(giftCardNumber = flattenGiftCardNumber)
        }
    }

    val giftCardPinWatcher = fun(pinNumber: String) {
        val pin = pinNumber.take(PIN_NUMBER_LENGTH)
        if (pin.length == PIN_NUMBER_LENGTH) {
            removePinNumberErrorText()
        }
        removeAddGiftCardFailedMessage()
        updateState {
            copy(pin = pin)
        }
    }

    override fun buildInitialState() = AddGiftCardState()

    fun onSaveClicked() {
        // Get card number without the spaces
        val cardNumberErrorText = getCardNumberErrorText(currentState.giftCardNumber)
        val pinNumberErrorText = getPinNumberErrorText(currentState.pin)

        updateState {
            copy(
                cardNumberErrorText = cardNumberErrorText,
                pinNumberErrorText = pinNumberErrorText
            )
        }
        if (cardNumberErrorText == Resources.ID_NULL && pinNumberErrorText == Resources.ID_NULL) {
            updateState {
                copy(isSaveButtonLoading = true)
            }
            performAddGiftCard()
        }
    }

    private fun performAddGiftCard() {
        viewModelScope.launch {
            val loadingState = getGiftCardsUseCase.addGiftCard(
                cardNumber = currentState.giftCardNumber,
                securityCode = currentState.pin
            ).filterTerminalValues().first()

            removeAddGiftCardFailedMessage()
            updateState {
                copy(
                    isSaveButtonLoading = false
                )
            }
            when (loadingState) {
                is LoadingState.Success -> {
                    onAddGiftCardSuccess(loadingState.value.giftCards)
                }

                is LoadingState.Error -> {
                    onAddGiftCardError()
                }

                is LoadingState.Loading -> {
                    // no-op
                }
            }
        }
    }

    private fun onAddGiftCardSuccess(giftCards: List<GiftCardModel>?) {
        giftCards?.find {
            foundMatchWithEnteredGiftCard(it)
        }?.let {
            sendEvent(
                AddGiftCardEvent.OnAddGiftCardSuccess(
                    giftCardAmount = it.certificateBalance.getOrDefault().toString(),
                    giftCardCurrency = it.cardCurrency.getOrDefault(),
                    giftCardExpiry = it.certificateExpirationDate.getOrDefault()
                )
            )
        }
    }

    private fun onAddGiftCardError() {
        updateState {
            copy(
                showAddGiftCardFailedMessage = true
            )
        }
    }

    private fun getCardNumberErrorText(cardNumber: String) =
        when {
            cardNumber.isEmpty() -> R.string.ADD_GIFT_CARD_EMPTY_CARD_NUMBER
            cardNumber.length !in MIN_GIFT_CARD_DIGITS..MAX_GIFT_CARD_DIGITS ->
                R.string.ADD_GIFT_CARD_INCORRECT_CARD_NUMBER

            else -> Resources.ID_NULL
        }

    private fun getPinNumberErrorText(pinNumber: String) =
        when {
            pinNumber.isEmpty() -> R.string.ADD_GIFT_CARD_EMPTY_PIN
            pinNumber.length < PIN_NUMBER_LENGTH -> R.string.ADD_GIFT_CARD_INCORRECT_PIN
            else -> Resources.ID_NULL
        }

    private fun removeGiftCardErrorText() {
        updateState {
            copy(
                cardNumberErrorText = Resources.ID_NULL
            )
        }
    }

    private fun removePinNumberErrorText() {
        updateState {
            copy(
                pinNumberErrorText = Resources.ID_NULL
            )
        }
    }

    private fun removeAddGiftCardFailedMessage() {
        updateState {
            copy(
                showAddGiftCardFailedMessage = false
            )
        }
    }

    /* Determine if a match exists i.e. if the added gift card's serial
     * matches that of an item in the add gift card response list
     */
    private fun foundMatchWithEnteredGiftCard(giftCardModel: GiftCardModel): Boolean {
        val enteredGiftCard = currentState.giftCardNumber
        val serial = giftCardModel.serialNumber.orEmpty()
        return serial.isNotEmpty() &&
            enteredGiftCard.length >= (serial.length + 1) &&
            enteredGiftCard.substring(
                enteredGiftCard.length - serial.length - 1,
                enteredGiftCard.length - 1
            ) == serial
    }

    override fun processIntent(intent: AddGiftCardIntent) {
        when (intent) {
            AddGiftCardIntent.OnCancelClick -> sendEvent(AddGiftCardEvent.OnCancelClick)
            AddGiftCardIntent.OnAddCardButtonClick -> onSaveClicked()
            is AddGiftCardIntent.OnCardNumberEdit -> giftCardNumberWatcher(intent.digitsInput)
            is AddGiftCardIntent.OnCardPinEdit -> giftCardPinWatcher(intent.digitsInput)
        }
    }
}
