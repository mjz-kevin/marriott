package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoState

@Composable
internal fun PaymentInfoDoneButton(
    state: BookingAddEditPaymentInfoState,
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
    modifier: Modifier = Modifier,
    @StringRes labelResId: Int = R.string.GENERAL_SAVE_BUTTON,
) {
    PrimaryButton(
        modifier = modifier.testTag("doneButton"),
        enabled = state.areInputsValid,
        isLoading = state.isSaveButtonLoading,
        label = stringResource(id = labelResId),
        loadingText = stringResource(id = R.string.GENERAL_SAVING_BUTTON),
        onClick = { processIntent(BookingAddEditPaymentInfoIntent.OnDoneClicked) },
    )
}

@Composable
internal fun PaymentInfoBottomBar(
    state: BookingAddEditPaymentInfoState,
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
) {
    Divider(Modifier.padding(bottom = 16.dp))
    PaymentInfoDoneButton(
        state = state,
        processIntent = processIntent,
        modifier = Modifier.padding(bottom = generalDimens.space_demi_xlarge),
    )
}

@Composable
internal fun PaymentInfoScrollDoneButton(
    state: BookingAddEditPaymentInfoState,
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
) {
    PaymentInfoDoneButton(
        state = state,
        processIntent = processIntent,
        labelResId = R.string.DONE_BUTTON_TITLE,
        modifier = Modifier.padding(bottom = generalDimens.space_large),
    )
}

@MrtPreview
@Composable
private fun PaymentInfoBottomBarAddModePreview() {
    BonvoyTheme {
        PaymentInfoBottomBar(
            state = previewAddModeState().copy(areInputsValid = true),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun PaymentInfoBottomBarEditModePreview() {
    BonvoyTheme {
        PaymentInfoBottomBar(
            state = previewEditModeState().copy(areInputsValid = true),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun PaymentInfoBottomBarLoadingPreview() {
    BonvoyTheme {
        PaymentInfoBottomBar(
            state = previewEditModeState().copy(
                areInputsValid = true,
                isSaveButtonLoading = true,
            ),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun PaymentInfoScrollDoneButtonPreview() {
    BonvoyTheme {
        PaymentInfoScrollDoneButton(
            state = previewAddModeState().copy(areInputsValid = true),
            processIntent = {},
        )
    }
}
