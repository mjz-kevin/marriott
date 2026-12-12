package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.cn_change_password.view_model.ChinaChangePasswordViaEmailViewModel

@Composable
fun ChinaChangePasswordViaEmailView(viewModel: ChinaChangePasswordViaEmailViewModel) {

    ChinaChangePasswordViaEmailContent(
            onBackClicked = viewModel::onBackClicked,
            onContinueClick = viewModel::onContinueClick
    )
}

@Composable
fun ChinaChangePasswordViaEmailContent(
        onBackClicked: () -> Unit,
        onContinueClick: () -> Unit
) {
    BottomSheet(
            title = stringResource(R.string.FORGOT_PASSWORD_RESET_PASSWORD_VIA_EMAIL),
            onDismiss = onBackClicked
    ) {
        Column(
                modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(bottom = BonvoyTheme.generalDimens.space_xlarge)
        ) {
            Text(
                    text = stringResource(
                            id = R.string.FORGOT_PASSWORD_CHANGE_VERIFICATION_TYPE_DIALOG_TIPS
                    ),
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                    start = BonvoyTheme.generalDimens.space_xlarge,
                                    top = BonvoyTheme.generalDimens.space_xlarge,
                                    end = BonvoyTheme.generalDimens.space_xlarge
                            )
            )

            Row(
                    modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                    horizontal = BonvoyTheme.generalDimens.space_xlarge,
                                    vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                            ),
                    horizontalArrangement = Arrangement.SpaceBetween
            ) {
                PrimaryButton(
                        onClick = { onBackClicked() },
                        modifier = Modifier.weight(1f),
                        label = stringResource(id = R.string.BACK_ADA)
                )

                Spacer(modifier = Modifier.width(BonvoyTheme.generalDimens.space_small))

                SecondaryButton(
                        action = { onContinueClick() },
                        modifier = Modifier.weight(1f),
                        label = stringResource(id = R.string.CONTINUE_BUTTON_TITLE)
                )
            }
        }
    }
}

@Preview
@Composable
private fun ChinaChangePasswordViaEmailContentPreview() {
    BonvoyTheme {
        ChinaChangePasswordViaEmailContent(
                onBackClicked = {},
                onContinueClick = {}
        )
    }
}
