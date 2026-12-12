package com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ModalBottomSheet
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model.RateVerificationIntent
import com.marriott.mrt.v10.features.booking.sub_features.rate_verification.view_model.RateVerificationState

object RateVerificationUI : BaseComposeUI<RateVerificationState, RateVerificationIntent>() {

    @Composable
    override fun BuildUI(
        state: RateVerificationState,
        processIntent: (RateVerificationIntent) -> Unit,
    ) {
        @OptIn(ExperimentalMaterial3Api::class)
        ModalBottomSheet(
            onDismiss = { processIntent(RateVerificationIntent.NavigateBack) },
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    painterResource(R.drawable.icon_rate_verification_explore),
                    contentDescription = null,
                    tint = colors.iconDefault,
                )

                if (state.title != null) {
                    Text(
                        modifier = Modifier
                            .padding(top = generalDimens.space_large)
                            .padding(horizontal = generalDimens.space_xlarge),
                        text = stringResource(state.title),
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.X_LARGE,
                        textAlign = TextAlign.Center,
                    )
                }

                if (state.message != null) {
                    Text(
                        modifier = Modifier
                            .padding(top = generalDimens.space_large)
                            .padding(horizontal = generalDimens.space_xlarge),
                        text = stringResource(state.message),
                        type = Text.Type.BODY,
                        textSize = Text.Size.MEDIUM,
                        textAlign = TextAlign.Center,
                    )
                }

                if (state.showGoToVerifyButton) {
                    HorizontalDivider(
                        modifier = Modifier.padding(top = generalDimens.space_large),
                        color = colors.divider,
                    )

                    PrimaryButton(
                        modifier = Modifier
                            .padding(top = generalDimens.space_large)
                            .padding(horizontal = generalDimens.space_xlarge),
                        label = stringResource(R.string.VERIFY_EMPLOYMENT),
                        enabled = state.isButtonLoading.not(),
                        isLoading = state.isButtonLoading,
                        onClick = {
                            processIntent(RateVerificationIntent.OnVerifyEmploymentClicked)
                        },
                    )

                    Spacer(modifier = Modifier.height(generalDimens.space_large))
                } else {
                    if (state.subText != null) {
                        Text(
                            modifier = Modifier
                                .padding(top = 40.dp)
                                .padding(horizontal = generalDimens.space_xlarge),
                            text = stringResource(state.subText),
                            type = Text.Type.BODY,
                            textSize = Text.Size.X_SMALL,
                            colorType = Text.ColorType.ALTERNATE,
                            textAlign = TextAlign.Center,
                        )
                    }

                    Spacer(modifier = Modifier.height(generalDimens.space_xlarge))
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ExplorePreview() {
    BonvoyTheme {
        RateVerificationUI.BuildUI(
            state = RateVerificationState(
                title = R.string.EMPLOYEE_VERIFIED_RATE_TITLE,
                message = R.string.EMPLOYEE_VERIFIED_RATE_MESSAGE,
                subText = R.string.EMPLOYEE_VERIFIED_RATE_SUBTEXT,
            ),
            processIntent = {},
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CorporatePreview() {
    BonvoyTheme {
        RateVerificationUI.BuildUI(
            state = RateVerificationState(
                title = R.string.CORPORATE_VERIFIED_RATE_TITLE,
                message = R.string.CORPORATE_VERIFIED_RATE_MESSAGE,
                showGoToVerifyButton = true,
            ),
            processIntent = {},
        )
    }
}
