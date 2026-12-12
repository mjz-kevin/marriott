package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.MrtScrollablePreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState

object ReservationConfirmationComposeUi :
    BaseComposeUI<ReservationConfirmationState, ReservationConfirmationIntent>() {

    @Composable
    override fun BuildUI(
        state: ReservationConfirmationState,
        processIntent: (ReservationConfirmationIntent) -> Unit,
    ) {
        BuildComposeUI(
            state = state,
            processIntent = processIntent,
        )
    }

    @Composable
    fun BuildComposeUI(
        state: ReservationConfirmationState,
        processIntent: (ReservationConfirmationIntent) -> Unit,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .background(colors.contentBackground),
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(top = generalDimens.shadow_02),
            ) {
                if (state.isLoading) {
                    item {
                        ReservationConfirmationSkeleton()
                    }
                } else {
                    reservationConfirmationContentItems(
                        state = state,
                        processIntent = processIntent,
                    )
                }
            }

            PrimaryButton(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = generalDimens.space_xlarge,
                        end = generalDimens.space_xlarge,
                        bottom = generalDimens.space_demi_xlarge,
                    ),
                label = stringResource(R.string.DONE_BUTTON_TITLE),
                enabled = !state.isDoneButtonLoading,
                isLoading = state.isDoneButtonLoading,
                loadingText = stringResource(R.string.GENERAL_SAVING_BUTTON),
                onClick = { processIntent(ReservationConfirmationIntent.OnDoneButtonClicked) },
            )
        }
        ReservationConfirmationDialogs(
            state = state,
            processIntent = processIntent,
        )
    }
}

@MrtScrollablePreview
@MrtPreview
@Composable
internal fun ReservationConfirmationComposeUiFullPreview() {
    BonvoyTheme {
        ReservationConfirmationComposeUi.BuildComposeUI(
            state = ReservationConfirmationPreviewData.fullContentState,
            processIntent = {},
        )
    }
}

@MrtScrollablePreview
@MrtPreview
@Composable
internal fun ReservationConfirmationComposeUiLoadingPreview() {
    BonvoyTheme {
        ReservationConfirmationComposeUi.BuildComposeUI(
            state = ReservationConfirmationState(isLoading = true),
            processIntent = {},
        )
    }
}

@MrtScrollablePreview
@MrtPreview
@Composable
internal fun ReservationConfirmationComposeUiDoneLoadingPreview() {
    BonvoyTheme {
        ReservationConfirmationComposeUi.BuildComposeUI(
            state = ReservationConfirmationPreviewData.fullContentState.copy(
                isDoneButtonLoading = true,
            ),
            processIntent = {},
        )
    }
}

@MrtScrollablePreview
@MrtPreview
@Composable
internal fun ReservationConfirmationComposeUiDoneLoadingBottomPreview() {
    BonvoyTheme {
        ReservationConfirmationComposeUi.BuildComposeUI(
            state = ReservationConfirmationPreviewData.fullContentState.copy(
                isDoneButtonLoading = true,
            ),
            processIntent = {}
        )
    }
}
