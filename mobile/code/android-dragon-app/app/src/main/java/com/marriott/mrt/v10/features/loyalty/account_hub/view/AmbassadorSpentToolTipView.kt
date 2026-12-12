package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSpentToolTipViewModel
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.AmbassadorSpentTooltipViewState

@Composable
fun AmbassadorSpentToolTipView(viewModel: AmbassadorSpentToolTipViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    AmbassadorSpentToolTipViewContent(
            state, viewModel::onDismiss
    )
}

@Composable
private fun AmbassadorSpentToolTipViewContent(
        state: AmbassadorSpentTooltipViewState,
        onClose: () -> Unit
) {
    BottomSheet(
            onDismiss = onClose, title = stringResource(R.string.REDESIGN_ANNUAL_QUALIFYING_SPEND)
    ) {
        Column(
                Modifier
                        .verticalScroll(
                                rememberScrollState()
                        )
                        .padding(BonvoyTheme.generalDimens.space_xlarge)
        ) {
            Text(state.bodyText, Text.Type.BODY, Text.Size.SMALL)
        }
    }
}

@Preview
@Composable
private fun AmbassadorSpentToolTipViewContentPreview() {
    BonvoyTheme {
        AmbassadorSpentToolTipViewContent(
                AmbassadorSpentTooltipViewState(
                        stringResource(R.string.ANNUAL_QUALIFYING_SPENT_INFO)
                ), {},
        )
    }
}
