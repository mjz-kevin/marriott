package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Dialog
import com.marriott.mrt.core.extensions.DialogSelection
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState

@Composable
internal fun ReservationConfirmationDialogs(
    state: ReservationConfirmationState,
    processIntent: (ReservationConfirmationIntent) -> Unit,
) {
    if (state.showCancelNuaDialog) {
        Dialog(
            title = stringResource(R.string.SNA_CANCEL_HEADER),
            message = stringResource(R.string.SNA_CANCEL_BODY),
            positiveAction = stringResource(R.string.CONTINUE_BUTTON_TITLE),
            negativeAction = stringResource(R.string.GENERAL_DISMISS_BUTTON),
            cancelable = false,
        ) { dialogSelection ->
            when (dialogSelection) {
                DialogSelection.Positive -> {
                    processIntent(ReservationConfirmationIntent.OnCancelNuaConfirm)
                }
                DialogSelection.Negative,
                DialogSelection.Cancel -> {
                    processIntent(ReservationConfirmationIntent.OnCancelNuaCancel)
                }
            }
        }
    }
}
