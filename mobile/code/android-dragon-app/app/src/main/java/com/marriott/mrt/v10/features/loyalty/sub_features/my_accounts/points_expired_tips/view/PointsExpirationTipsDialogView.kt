package com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.points_expired_tips.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.points_expired_tips.view_model.PointExpirationTipsDialogState
import com.marriott.mrt.v10.features.loyalty.sub_features.my_accounts.points_expired_tips.view_model.PointsExpirationTipsDialogViewModel

@Composable
fun PointsExpirationTipsDialogView(viewModel: PointsExpirationTipsDialogViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    PointsExpirationTipsDialogViewContent(
            state, { viewModel.onButtonPressed(false) }, viewModel::onButtonPressed
    )
}

@Composable
private fun PointsExpirationTipsDialogViewContent(
        state: PointExpirationTipsDialogState,
        onClose: () -> Unit,
        onButtonClicked: (buttonRes: Int) -> Unit
) {
    BottomSheet(
            onDismiss = onClose, title = state.titleRes?.let { stringResource(it) }
    ) {
        Column(
                Modifier.verticalScroll(
                        rememberScrollState()
                ).padding(BonvoyTheme.generalDimens.space_xlarge),
                verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
        ) {
            state.body?.let {
                Text(it, Text.Type.SUB_TITLE, Text.Size.MEDIUM)
            }
            state.pointsExpireTip?.let {
                Text(it, Text.Type.SUB_TITLE, Text.Size.MEDIUM)
            }
            state.qualifyingActivityTip?.let {
                Text(it, Text.Type.BODY, Text.Size.SMALL, colorType = Text.ColorType.ALTERNATE)
            }
            Column {
                state.termsAndConditionsButtonRes?.let {
                    TextButton(
                            stringResource(it), rightIcon = R.drawable.ic_forward_arrow_10,
                            padding = PaddingValues(
                                    vertical = BonvoyTheme.generalDimens.space_demi_large
                            )
                    ) { onButtonClicked(it) }
                }
                state.missingStayButtonRes?.let {
                    TextButton(
                            stringResource(it), rightIcon = R.drawable.ic_forward_arrow_10,
                            padding = PaddingValues(
                                    vertical = BonvoyTheme.generalDimens.space_demi_large
                            )
                    ) { onButtonClicked(it) }
                }
            }
        }
    }
}

@Preview
@Composable
private fun PointsExpirationTipsDialogViewContentPreview() {
    BonvoyTheme {
        PointsExpirationTipsDialogViewContent(
                PointExpirationTipsDialogState(
                        R.string.POINT_EXPIRE_TIPS_TITLE,
                        "The date of your last Qualifying Activity* was Mar 01, 2024",
                        "Your account will remain active and Points won\'t expire as long as you stay or use some of your Points by Aug 01, 2025.",
                        "*Qualifying Activity refers to earning Points or Miles, converting Points to Miles or Miles to Points, redeeming Points, or purchasing Points as to remain active in the Loyalty Program and retain accumulated Points.",
                        R.string.LOYALTY_PROGRAM_TERMS_CONDITIONS,
                        R.string.MISSING_STAY_REQUEST_FORM
                ), {}, {}
        )
    }
}
