package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.MenuTextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoState

@Composable
internal fun PaymentInfoPurposeSection(
    state: BookingAddEditPaymentInfoState,
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
) {
    MenuTextField(
        type = MenuTextField.Type.DROPDOWN,
        text = if (state.cardPurposeIndex in state.cardPurposeOptions.indices) {
            state.cardPurposeOptions[state.cardPurposeIndex]
        } else {
            ""
        },
        dropdownItems = state.cardPurposeOptions,
        onValueChange = {},
        onDropdownItemSelected = { index, _ ->
            processIntent(BookingAddEditPaymentInfoIntent.OnCardPurposeSelected(index))
        },
        hint = stringResource(R.string.CREDIT_CARD_PURPOSE),
        error = state.cardPurposeError?.let { stringResource(id = it) },
        modifier = Modifier
            .padding(top = generalDimens.space_medium)
            .testTag("purposeField"),
    )
    MenuTextField(
        text = state.cardNickname ?: "",
        onValueChange = {
            processIntent(BookingAddEditPaymentInfoIntent.OnCardNicknameChanged(it))
        },
        inputType = MenuTextField.InputType.TEXT_CAP_WORDS,
        hint = stringResource(id = R.string.CREDIT_CARD_NICK_NAME),
        modifier = Modifier
            .padding(top = generalDimens.space_medium)
            .testTag("nickNameField"),
    )
}

@MrtPreview
@Composable
private fun PaymentInfoPurposeSectionPreview() {
    BonvoyTheme {
        PaymentInfoPurposeSection(
            state = previewAddModeState().copy(
                shouldSaveCard = true,
                cardPurposeIndex = 0,
            ),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun PaymentInfoPurposeSectionEditModePreview() {
    BonvoyTheme {
        PaymentInfoPurposeSection(
            state = previewEditModeState().copy(cardPurposeIndex = 0),
            processIntent = {},
        )
    }
}
