package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.add_card.view_model

import android.content.res.Resources
import androidx.annotation.StringRes

data class AddGiftCardState(
    val giftCardNumber: String = "",
    val pin: String = "",
    val isSaveButtonLoading: Boolean = false,
    val showAddGiftCardFailedMessage: Boolean = false,
    @StringRes val cardNumberErrorText: Int = Resources.ID_NULL,
    @StringRes val pinNumberErrorText: Int = Resources.ID_NULL
) {
    val cardNumberError: Int? get() = cardNumberErrorText.takeIf { it != Resources.ID_NULL }
    val pinError: Int? get() = pinNumberErrorText.takeIf { it != Resources.ID_NULL }
}
