package com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.ConfirmationNumberInfoViewModel

@Composable
fun ConfirmationNumberInfoView(viewModel: ConfirmationNumberInfoViewModel) {
    ConfirmationNumberInfoViewContent(viewModel::onCloseButtonClicked)
}

@Composable
private fun ConfirmationNumberInfoViewContent(onClose: () -> Unit) {
    BottomSheet(onDismiss = onClose) {
        Column(
                Modifier
                        .padding(
                                top = BonvoyTheme.generalDimens.space_xlarge,
                                bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                        )
                        .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                    R.string.CONFIRMATION_NUM_INFO_HEADER_LABEL, Text.Type.SUB_TITLE,
                    Text.Size.X_LARGE,modifier = Modifier.testTag("toolTipTitle")
            )
            Text(
                    R.string.CONFIRMATION_NUM_INFO_SUBTITLE_HEADER_LABEL, Text.Type.BODY,
                    Text.Size.MEDIUM, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                            .testTag("tooltipSubtitle")
            )
            Text(
                    R.string.CONFIRMATION_NUM_INFO_TEXT, Text.Type.BODY,
                    Text.Size.MEDIUM, textAlign = TextAlign.Center,
                    modifier = Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_medium,
                            bottom = BonvoyTheme.generalDimens.space_xlarge
                    ).testTag("tooltipInfo")
            )
            PrimaryButton(label = stringResource(R.string.DONE_BUTTON_TITLE), onClick = onClose, modifier = Modifier.testTag("doneButton"))
        }
    }
}

@Preview
@Composable
private fun ConfirmationNumberInfoViewContentPreview() {
    BonvoyTheme {
        ConfirmationNumberInfoViewContent {}
    }
}