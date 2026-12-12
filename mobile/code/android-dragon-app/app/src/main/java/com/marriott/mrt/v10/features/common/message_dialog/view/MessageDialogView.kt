package com.marriott.mrt.v10.features.common.message_dialog.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.common.message_dialog.view_model.MessageDialogState
import com.marriott.mrt.v10.features.common.message_dialog.view_model.MessageDialogViewModel

private const val DEFAULT_RES_ID = 0

@Composable
fun MessageDialogView(viewModel: MessageDialogViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    MessageDialogViewContent(
            state, { viewModel.onButtonPressed(false) }, viewModel::onButtonPressed
    )
}

@Composable
private fun MessageDialogViewContent(
        state: MessageDialogState,
        onClose: () -> Unit,
        onButtonClicked: (buttonRes: Int) -> Unit
) {
    BottomSheet(
            onDismiss = onClose,
            title = state.titleRes?.takeIf { it != DEFAULT_RES_ID }?.let { stringResource(it) }
                    ?: state.titleString
    ) {
        Column(
                Modifier
                        .verticalScroll(
                                rememberScrollState()
                        )
                        .padding(BonvoyTheme.generalDimens.space_xlarge),
                verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
        ) {
            (state.bodyRes?.takeIf { it != DEFAULT_RES_ID }?.let { stringResource(it) }
                    ?: state.bodyString)?.let {
                Text(
                        it, Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                        modifier = Modifier.testTag("description")
                )
            }

            state.detailListRes.forEach { res ->
                MessageDialogItem(res)
            }
            
            Column {
                state.buttonRes?.takeIf { it != DEFAULT_RES_ID }?.let {
                    TextButton(
                            stringResource(it), rightIcon = R.drawable.ic_forward_arrow_10,
                            padding = PaddingValues(
                                    vertical = BonvoyTheme.generalDimens.space_demi_large
                            ), modifier = Modifier.testTag("textButton1")
                    ) { onButtonClicked(it) }
                }
                state.button2Res?.takeIf { it != DEFAULT_RES_ID }?.let {
                    TextButton(
                            stringResource(it), rightIcon = R.drawable.ic_forward_arrow_10,
                            padding = PaddingValues(
                                    vertical = BonvoyTheme.generalDimens.space_demi_large
                            ), modifier = Modifier.testTag("textButton2")
                    ) { onButtonClicked(it) }
                }
            }
        }
    }
}

@Composable
private fun MessageDialogItem(res: Int) {
    Row {
        Text(
                stringResource(R.string.GENERAL_SYMBOL_BULLET),
                Text.Type.SUB_TITLE,
                Text.Size.MEDIUM,
                modifier = Modifier
                        .wrapContentSize()
                        .padding(horizontal = dimensionResource(R.dimen.space_large))
        )
        Text(
                stringResource(res),
                Text.Type.SUB_TITLE,
                Text.Size.MEDIUM,
                modifier = Modifier.weight(1.0f)
        )
    }
}

@Preview
@Composable
private fun MessageDialogViewContentPreview() {
    BonvoyTheme {
        MessageDialogViewContent(
                state = MessageDialogState(
                        titleRes = R.string.CN_ICP_DISCLAIMER_TITLE_TEXT,
                        bodyRes = R.string.CN_ICP_DISCLAIMER_BODY_TEXT,
                        buttonRes = R.string.MOBILE_KEY_HELP_FAQ_TITLE,
                        button2Res = R.string.PROFILE_HUB_DIALOG_TEXT_VIEW_ICP,
                        detailListRes = listOf(
                                R.string.PAST_STAY_TWO_WEEK_APPEAR,
                                R.string.PAST_STAY_POINTS_EARNING_STAYS_TWELVE_MONTHS,
                                R.string.BOOKING_CONDITIONS_NOT_ELIGIBLE_FOR_POINTS
                        )
                ), onClose = {}, onButtonClicked = {}
        )
    }
}
