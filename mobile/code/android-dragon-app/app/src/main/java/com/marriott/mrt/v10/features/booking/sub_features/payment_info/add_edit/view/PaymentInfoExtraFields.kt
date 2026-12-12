package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListSwitch
import com.marriott.mrt.bonvoy_components.composables.MenuTextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoState

@Composable
internal fun PaymentInfoExtraFields(
    state: BookingAddEditPaymentInfoState,
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
) {
    if (!state.isEditMode) {
        MenuTextField(
            text = state.cardHolderName ?: "",
            onValueChange = {
                processIntent(BookingAddEditPaymentInfoIntent.OnCardHolderNameChanged(it))
            },
            inputType = MenuTextField.InputType.TEXT_CAP_WORDS,
            hint = stringResource(id = R.string.CREDIT_CARD_NAME_ON_CARD),
            error = state.cardHolderNameError?.let { stringResource(id = it) },
            modifier = Modifier
                .padding(top = generalDimens.space_medium)
                .testTag("cardHolderNameField"),
        )
        MenuTextField(
            text = state.cvv ?: "",
            onValueChange = {
                processIntent(
                    BookingAddEditPaymentInfoIntent.OnCvvChanged(it.take(MAX_CVV_LENGTH)),
                )
            },
            inputType = MenuTextField.InputType.NUMBER_PASSWORD,
            hint = stringResource(id = R.string.CREDIT_CARD_CVV),
            error = state.cvvError?.let { stringResource(id = it) },
            modifier = Modifier
                .padding(top = generalDimens.space_medium)
                .testTag("cvvField"),
        )
    }
    MenuTextField(
        text = state.zipCode ?: "",
        onValueChange = {
            processIntent(BookingAddEditPaymentInfoIntent.OnZipCodeChanged(it))
        },
        inputType = MenuTextField.InputType.TEXT,
        hint = stringResource(id = R.string.EDIT_GUEST_INFO_ZIPCODE_OPTIONAL_TITLE),
        modifier = Modifier
            .padding(top = generalDimens.space_medium)
            .testTag("zipCodeField"),
    )
    if (state.showSaveToggle) {
        ListSwitch(
            checked = state.shouldSaveCard,
            title = stringResource(id = R.string.CREDIT_CARD_SAVE_TO_MY_PROFILE),
            modifier = Modifier
                .padding(vertical = generalDimens.space_demi_xlarge)
                .testTag("saveCardSwitch"),
        ) { _ ->
            processIntent(BookingAddEditPaymentInfoIntent.OnSaveCardChanged)
        }
    }
}

@MrtPreview
@Composable
private fun PaymentInfoExtraFieldsAddModePreview() {
    BonvoyTheme {
        PaymentInfoExtraFields(
            state = previewAddModeState(),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun PaymentInfoExtraFieldsEditModePreview() {
    BonvoyTheme {
        PaymentInfoExtraFields(
            state = previewEditModeState(),
            processIntent = {},
        )
    }
}
