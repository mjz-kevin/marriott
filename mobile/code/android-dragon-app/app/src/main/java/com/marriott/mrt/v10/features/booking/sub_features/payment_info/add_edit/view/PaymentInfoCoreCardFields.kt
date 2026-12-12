package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.core.text.isDigitsOnly
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.MenuTextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.removeWhitespace
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoState

internal const val MAX_NUMBER_LENGTH = 19
internal const val MAX_EXP_LENGTH = 5
internal const val MAX_CVV_LENGTH = 4

/**
 * Handles onValueChange for credit card number TextField.
 * Clears masked card number in edit mode and ensures only digits are passed.
 */
private fun handleCreditCardNumberChange(
    state: BookingAddEditPaymentInfoState,
    newValue: TextFieldValue,
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit
) {
    if (state.isEditMode) {
        val cardNumber = state.creditCardNumber ?: ""
        val initialCardNumber = state.initialCreditCardNumber ?: ""
        // Check if current card number matches the initial masked card number
        if (cardNumber == initialCardNumber && initialCardNumber.isNotEmpty()) {
            processIntent(BookingAddEditPaymentInfoIntent.OnCreditCardNumberChanged(""))
            return
        }
    }
    processIntent(
        BookingAddEditPaymentInfoIntent.OnCreditCardNumberChanged(
            newValue.text.take(MAX_NUMBER_LENGTH),
        ),
    )
}

@Composable
internal fun PaymentInfoCoreCardFields(
    state: BookingAddEditPaymentInfoState,
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
) {
    MenuTextField(
        type = MenuTextField.Type.CLEAR,
        text = TextFieldValue(
            state.creditCardNumber ?: "",
            TextRange(state.creditCardNumber?.length.getOrDefault()),
        ),
        onValueChange = { newValue ->
            handleCreditCardNumberChange(state, newValue, processIntent)
        },
        inputType = MenuTextField.InputType.NUMBER_PASSWORD,
        hint = stringResource(id = R.string.CREDIT_CARD_GUEST_INFO_CREDIT_CARD_NUMBER_TITLE),
        error = state.creditCardNumberError?.let { stringResource(id = it) },
        onFocusChanged = { focusState ->
            if (focusState.hasFocus && state.isEditMode &&
                state.creditCardNumber?.removeWhitespace()?.isDigitsOnly() == false
            ) {
                processIntent(BookingAddEditPaymentInfoIntent.OnCreditCardNumberChanged(""))
            }
        },
        modifier = Modifier
            .padding(top = generalDimens.space_medium)
            .testTag("creditCardNumberField"),
    )
    MenuTextField(
        type = MenuTextField.Type.DROPDOWN,
        text = if (state.cardTypeIndex in state.cardTypeOptions.indices) {
            state.cardTypeOptions[state.cardTypeIndex]
        } else {
            ""
        },
        dropdownItems = state.cardTypeOptions,
        onValueChange = {},
        onDropdownItemSelected = { index, _ ->
            processIntent(BookingAddEditPaymentInfoIntent.OnCardTypeSelected(index))
        },
        hint = stringResource(R.string.CREDIT_CARD_PROFILE_TYPE),
        error = state.cardTypeError?.let { stringResource(id = it) },
        modifier = Modifier
            .padding(top = generalDimens.space_medium)
            .testTag("cardTypeField"),
    )
    MenuTextField(
        text = TextFieldValue(
            state.expirationDate ?: "",
            TextRange(state.expirationDate?.length.getOrDefault()),
        ),
        onValueChange = {
            processIntent(
                BookingAddEditPaymentInfoIntent.OnExpirationDateChanged(
                    it.text.take(MAX_EXP_LENGTH),
                ),
            )
        },
        inputType = MenuTextField.InputType.NUMBER_PASSWORD,
        hint = stringResource(id = R.string.CREDIT_CARD_GUEST_INFO_CREDIT_CARD_EXPIRATION_TITLE),
        error = state.expirationDateError?.let { stringResource(id = it) },
        modifier = Modifier
            .padding(top = generalDimens.space_medium)
            .testTag("cardExpField"),
    )
}

@MrtPreview
@Composable
private fun PaymentInfoCoreCardFieldsAddModePreview() {
    BonvoyTheme {
        PaymentInfoCoreCardFields(
            state = previewAddModeState().copy(cardTypeIndex = 0),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun PaymentInfoCoreCardFieldsEditModeWithErrorPreview() {
    BonvoyTheme {
        PaymentInfoCoreCardFields(
            state = previewEditModeState().copy(
                cardTypeIndex = 0,
                creditCardNumberError = R.string.VALID_CARD_NUMBER_ERROR,
                expirationDateError = R.string.EXPIRATION_DATE_ERROR,
            ),
            processIntent = {},
        )
    }
}
