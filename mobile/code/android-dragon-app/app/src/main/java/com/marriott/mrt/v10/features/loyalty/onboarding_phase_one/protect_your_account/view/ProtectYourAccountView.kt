package com.marriott.mrt.v10.features.loyalty.onboarding_phase_one.protect_your_account.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.mfa.view_model.ProtectYourAccountDialogViewModel

@Composable
fun ProtectYourAccountView(viewModel: ProtectYourAccountDialogViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    ProtectYourAccountViewContent(onSkipClick = viewModel::onCloseClicked, onEnableClick = viewModel::onGetStartedClicked
    )
}

@Composable
fun ProtectYourAccountViewContent(onSkipClick: () -> Unit, onEnableClick: () -> Unit) {
    Column(
            Modifier
                    .fillMaxSize()
                    .background(colors.contentBackground)
                    .padding(horizontal = generalDimens.space_xlarge)
    ) {
        Column(
                Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            TextButton(
                    label = stringResource(id = R.string.SKIP_BUTTON_LABEL),
                    modifier = Modifier
                            .align(Alignment.End)
                            .padding(top = generalDimens.space_demi_xlarge)
            ) {
                onSkipClick()
            }
            Image(
                    painter = painterResource(id = R.drawable.ic_mfa_secure_your_account_10),
                    contentDescription = null,
                    modifier = Modifier
                            .padding(top = 68.dp)
            )
            Text(
                    text = stringResource(id = R.string.PROTECT_YOUR_ACCOUNT_HEADER_TITLE),
                    type = Text.Type.TITLE,
                    textSize = Text.Size.SMALL,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 40.dp)
            )
            Text(
                    text = stringResource(id = R.string.PROTECT_YOUR_ACCOUNT_HEADER_TITLE_BODY),
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = generalDimens.space_large)
            )
            Row(
                    Modifier
                            .padding(top = 90.dp, bottom = 32.dp)
                            .fillMaxWidth()
                            .height(72.dp)
                            .background(
                                    colors.tooltipContainer,
                                    RoundedCornerShape(generalDimens.border_radius_card_default)
                            ),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                        painter = painterResource(id = R.drawable.ic_mfa_tool_tip_10),
                        contentDescription = null,
                        modifier = Modifier
                                .padding(generalDimens.space_large)
                                .size(40.dp)
                )
                Text(
                        text = stringResource(id = R.string.PROTECT_YOUR_ACCOUNT_MOBILE_KEY),
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.SMALL,
                        modifier = Modifier.padding(end = generalDimens.space_medium)
                )
            }
        }
        Divider(Modifier.padding(bottom = generalDimens.space_large))
        PrimaryButton(
                label = stringResource(id = R.string.TURN_ON_BUTTON_LABEL),
                modifier = Modifier.padding(bottom = generalDimens.space_demi_xlarge)
        ) {
            onEnableClick()
        }
    }
}

@Preview
@Composable
fun ProtectYourAccountViewPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize().background(colors.actionBackground)) {
            ProtectYourAccountViewContent({}, {})
        }
    }
}