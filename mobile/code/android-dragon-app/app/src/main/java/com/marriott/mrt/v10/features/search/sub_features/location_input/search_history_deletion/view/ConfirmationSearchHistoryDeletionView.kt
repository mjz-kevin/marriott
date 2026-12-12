package com.marriott.mrt.v10.features.search.sub_features.location_input.search_history_deletion.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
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
import com.marriott.mrt.v10.features.search.sub_features.location_input.search_history_deletion.view_model.ConfirmationSearchHistoryDeletionViewModel

@Composable
fun ConfirmationSearchHistoryDeletionView(viewModel: ConfirmationSearchHistoryDeletionViewModel) {
    ConfirmationSearchHistoryDeletionView(
        viewModel::onConfirmDeleteAllButtonClick, viewModel::onCloseButtonClick
    )
}

@Composable
private fun ConfirmationSearchHistoryDeletionView(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    BottomSheet(onDismiss = onDismiss) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier
                .padding(bottom = BonvoyTheme.generalDimens.space_xlarge)
        ) {
            Divider(Modifier.padding(bottom = BonvoyTheme.generalDimens.space_large))
            Text(
                text = stringResource(R.string.CONFIRMATION_SEARCH_HISTORY_DELETION_TITLE),
                type = Text.Type.TITLE,
                textSize = Text.Size.SMALL,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .padding(bottom = BonvoyTheme.generalDimens.space_large)
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)

            )
            Text(
                text = stringResource(
                    R.string.CONFIRMATION_SEARCH_HISTORY_DELETION_DESCRIPTION
                ),
                type = Text.Type.BODY,
                textSize = Text.Size.MEDIUM,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
            )
            Divider(Modifier.padding(vertical = BonvoyTheme.generalDimens.space_large))
            PrimaryButton(
                label = stringResource(
                    R.string.CONFIRMATION_SEARCH_HISTORY_DELETION_CONFIRM
                ),
                modifier = Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
            ) {
                onConfirm()
            }
        }
    }
}

@Preview
@Composable
private fun ConfirmationSearchHistoryDeletionPreview() {
    BonvoyTheme {
        ConfirmationSearchHistoryDeletionView({}, {})
    }
}