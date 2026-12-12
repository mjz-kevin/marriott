package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.entry

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@Composable
fun GroupReservationEntryDialogView(viewModel: GroupReservationEntryDialogViewModel) {
    GroupReservationEntryDialogContent(
        onCloseClick = remember { viewModel::closeDialog },
        onCtaClick = remember { viewModel::onCtaClick }
    )
}

@Composable
fun GroupReservationEntryDialogContent(
    onCloseClick: () -> Unit = {},
    onCtaClick: () -> Unit = {}
) {
    BottomSheet(onDismiss = onCloseClick) {
        Column(
            modifier = Modifier.padding(vertical = generalDimens.space_large),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_large, Alignment.CenterVertically)
        ) {
            Text(
                modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
                text = stringResource(R.string.GROUP_RESERVATION_INVOKE_DIALOG_TITLE),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.X_LARGE,
                textAlign = TextAlign.Center
            )
            Text(
                modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
                text = stringResource(R.string.GROUP_RESERVATION_INVOKE_DIALOG_DESCRIPTION),
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM,
                textAlign = TextAlign.Center
            )
            Divider()
            PrimaryButton(
                modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
                label = stringResource(R.string.GROUP_RESERVATION_INVOKE_DIALOG_CTA),
                onClick = onCtaClick
            )
        }
    }
}

@Preview
@Composable
private fun GroupReservationEntryDialogContentPreview() {
    BonvoyTheme {
        GroupReservationEntryDialogContent()
    }
}
