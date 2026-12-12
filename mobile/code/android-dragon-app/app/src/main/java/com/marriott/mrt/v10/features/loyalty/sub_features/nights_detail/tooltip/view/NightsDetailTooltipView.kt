package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model.NightsDetailTooltipState
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.tooltip.view_model.NightsDetailTooltipViewModel

@Composable
fun NightsDetailTooltipView(
        viewModel: NightsDetailTooltipViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    NightsDetailTooltipViewContent(state, viewModel::reportMissingStay, viewModel::onBackClicked)
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NightsDetailTooltipViewContent(
        state: NightsDetailTooltipState,
        onReportMissingStay: () -> Unit,
        onCloseClicked: () -> Unit
) {
    Column(Modifier.padding(bottom = BonvoyTheme.generalDimens.space_demi_xlarge).semantics { testTagsAsResourceId = true }) {
        Row(
                Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_medium,
                        start = BonvoyTheme.generalDimens.space_medium
                ), verticalAlignment = Alignment.CenterVertically) {
            Icon(
                    painterResource(R.drawable.ic_close_10), stringResource(R.string.CLOSE_ADA),
                    Modifier

                            .size(56.dp)
                            .clickable { onCloseClicked() }
                            .padding(BonvoyTheme.generalDimens.space_large)
                            .testTag("closeToolTip"),
                    tint = BonvoyTheme.colors.iconDefault
            )
            state.nightsDetailTooltipHeaderTitleTextRes?.let {
                Text(stringResource(it), Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                modifier = Modifier.testTag("toolTipTitle"))
            }
        }
        Divider()
        Column(Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)) {
            state.nightsDetailTooltipBodyTextRes?.let {
                Text(
                        stringResource(it), Text.Type.BODY, Text.Size.SMALL, Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_demi_xlarge
                ).testTag("toolTipDescription")
                )
            }
            if (state.shouldDisplayMissingStayReasons) {
                state.missingStayReasonsList.forEach {
                    Row(
                            Modifier
                                    .padding(start = BonvoyTheme.generalDimens.space_medium)
                                    .padding(vertical = BonvoyTheme.generalDimens.space_medium),
                            horizontalArrangement = Arrangement.spacedBy(
                                    BonvoyTheme.generalDimens.space_large
                            )
                    ) {
                        Text(
                                stringResource(R.string.GENERAL_SYMBOL_BULLET), Text.Type.BODY,
                                Text.Size.MEDIUM
                        )
                        Text(
                                stringResource(it.textRes), Text.Type.BODY,
                                Text.Size.MEDIUM,modifier = Modifier.testTag("toolTipBpText")
                        )
                    }
                }
                TextButton(stringResource(R.string.REPORT_A_MISSING_STAY), rightIcon = R.drawable.ic_forward_arrow_10,
                           modifier = Modifier.testTag("toolTipTextLink")) {
                    onReportMissingStay()
                }
            }
        }
    }
}

@Preview
@Composable
private fun NightsDetailTooltipViewPreview() {
    BonvoyTheme {
        NightsDetailTooltipViewContent(
                NightsDetailTooltipState(
                        R.string.NIGHTS_DETAIL_BONUS_NIGHTS,
                        R.string.NIGHTS_DETAIL_TOOLTIP_BONUS_NIGHTS_DESCRIPTION
                ),
                {}, {}
        )
    }
}