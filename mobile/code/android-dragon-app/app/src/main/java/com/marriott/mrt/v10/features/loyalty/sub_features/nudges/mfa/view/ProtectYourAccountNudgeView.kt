package com.marriott.mrt.v10.features.loyalty.sub_features.nudges.mfa.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model.ProtectYourAccountDialogViewModel

@Composable
fun ProtectYourAccountNudgeView(viewModel: ProtectYourAccountDialogViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    ProtectYourAccountNudgeViewContent(
            onCloseClick = viewModel::onCloseClicked,
            onEnableClick = viewModel::onGetStartedClicked
    )
}

@Composable
fun ProtectYourAccountNudgeViewContent(
        onCloseClick: () -> Unit,
        onEnableClick: () -> Unit
) {
    BottomSheet(onDismiss = onCloseClick) {
        Column(
                Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                    painter = painterResource(id = R.drawable.ic_mfa_secure_account_10),
                    contentDescription = null,
                    modifier = Modifier
                            .padding(top = generalDimens.space_medium)
                            .testTag("syaImage")
            )
            Text(
                    text = stringResource(id = R.string.PROTECT_YOUR_ACCOUNT_HEADER_TITLE),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.X_LARGE,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = generalDimens.space_large)
                            .testTag("syaTitle")
            )
            Text(
                    text = stringResource(id = R.string.MOBILE_KEY_MFA_PROMPT_REASON),
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = generalDimens.space_large)
                            .testTag("syaSubTitle")
            )
            Row(
                    Modifier
                            .padding(vertical = generalDimens.space_xlarge)
                            .fillMaxWidth()
                            .height(72.dp)
                            .background(
                                    colors.tooltipContainer,
                                    RoundedCornerShape(generalDimens.border_radius_card_default)
                            ),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                        modifier = Modifier
                                .padding(16.dp)
                                .size(40.dp)
                                .background(colors.contentBackground, RoundedCornerShape(12.dp))
                ) {
                    Image(
                            painter = painterResource(id = R.drawable.ic_mfa_tool_tip_10),
                            contentDescription = null,
                            modifier = Modifier.align(Alignment.Center)
                                    .testTag("syaToolTipImage")
                    )
                }
                Text(
                        text = stringResource(id = R.string.PROTECT_YOUR_ACCOUNT_MOBILE_KEY),
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        modifier = Modifier.padding(end = generalDimens.space_large)
                                .testTag("syaToolTopText")
                )
            }
            PrimaryButton(
                    label = stringResource(id = R.string.TURN_ON_BUTTON_LABEL),
                    modifier = Modifier.padding(bottom = generalDimens.space_demi_xlarge)
                            .testTag("syaCTA")
            ) {
                onEnableClick()
            }
        }
    }
}

@Preview
@Composable
fun ProtectYourAccountNudgeViewPreview() {
    BonvoyTheme {
        Column {
            ProtectYourAccountNudgeViewContent({}, {})
        }
    }
}