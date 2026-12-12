package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view_model.ProfileRefreshNudgeState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.profile_refresh.view_model.ProfileRefreshNudgeViewModel

@Composable
fun ProfileRefreshNudgeView(viewModel: ProfileRefreshNudgeViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    ProfileRefreshNudgeViewContent(
            state = state, onCloseClick = viewModel::onCloseClicked,
            onConfirmClick = viewModel::onConfirmClicked,
            onEditInfoClick = viewModel::onEditPersonalInformationClicked
    )
}

@Composable
fun ProfileRefreshNudgeViewContent(
        state: ProfileRefreshNudgeState, onCloseClick: () -> Unit, onConfirmClick: () -> Unit,
        onEditInfoClick: (Boolean) -> Unit
) {
    BottomSheet(onDismiss = onCloseClick) {
        Column(
                modifier = Modifier
                        .padding(top = generalDimens.space_medium, bottom = generalDimens.space_demi_xlarge)
                        .fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                    painter = painterResource(id = R.drawable.ic_shield_10),
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    colorFilter = ColorFilter.tint(colors.iconDefault)
            )
            Text(
                    text = state.title,
                    type = Text.Type.TITLE,
                    textSize = Text.Size.SMALL,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                            .padding(top = generalDimens.space_large)
                            .padding(horizontal = generalDimens.space_xlarge)
                            .fillMaxWidth()
            )
            Text(
                    text = state.body,
                    type = Text.Type.BODY,
                    textSize = Text.Size.MEDIUM,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                            .padding(top = generalDimens.space_large)
                            .padding(horizontal = 45.dp)
                            .fillMaxWidth()
            )
            if (state.showPersonalInformationTitle) {
                Divider(
                        modifier = Modifier
                                .padding(top = generalDimens.space_xlarge)
                                .padding(horizontal = generalDimens.space_demi_xlarge)
                                .fillMaxWidth(),
                        height = generalDimens.border_width_hairline
                )
                Text(
                        text = stringResource(id = R.string.PERSONAL_INFORMATION_LABEL),
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        textAlign = TextAlign.Start,
                        modifier = Modifier
                                .padding(top = generalDimens.space_demi_xlarge, start = generalDimens.space_small)
                                .padding(horizontal = generalDimens.space_demi_xlarge)
                                .fillMaxWidth()
                )
            }
            if (state.showPhoneNumber) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start, verticalAlignment = Alignment.CenterVertically) {
                    Text(
                            text = state.phoneNumberText,
                            type = Text.Type.BODY,
                            textSize = Text.Size.MEDIUM,
                            modifier = Modifier
                                    .padding(
                                            start = 28.dp,
                                            top = generalDimens.space_small
                                    )
                    )
                    if (!state.isPhoneNumberAuthEnabled) {
                        Text(
                                text = stringResource(
                                        id = R.string.PROFILE_REFRESH_PHONE_UNVERIFIED_LABEL
                                ),
                                type = Text.Type.ERROR,
                                textSize = Text.Size.SMALL,
                                modifier = Modifier.padding(
                                        start = generalDimens.space_small,
                                        top = generalDimens.space_small
                                )
                        )
                    }
                }
            }
            if (state.showEmailAddress) {
                Text(
                        text = state.emailAddressText,
                        type = Text.Type.BODY,
                        textSize = Text.Size.MEDIUM,
                        modifier = Modifier
                                .padding(horizontal = 28.dp)
                                .fillMaxWidth()
                )
            }
            Divider(
                    modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
                    height = generalDimens.border_width_hairline
            )
            PrimaryButton(
                    label = state.buttonText,
                    modifier = Modifier
                            .padding(top = generalDimens.space_demi_xlarge)
                            .padding(horizontal = generalDimens.space_xlarge)
                            .fillMaxWidth()
            ) {
                onConfirmClick()
            }
            if (state.showEditPersonalInformationButton) {
                TextButton(
                        label = stringResource(
                                id = R.string.PROFILE_REFRESH_EDIT_PERSONAL_INFORMATION_BUTTON_TEXT
                        ),
                        modifier = Modifier.padding(top = generalDimens.space_medium),
                        rightIcon = R.drawable.ic_forward_arrow_10
                ) {
                    onEditInfoClick(true)
                }
            }
        }
    }
}

@Preview
@Composable
fun ProfileRefreshNudgeViewPreview() {
    BonvoyTheme {
        Column {
            ProfileRefreshNudgeViewContent(
                    state = ProfileRefreshNudgeState(
                            title = "Verify Your Info",
                            body = "Please verify your account details to ensure they are up to date.",
                            showPersonalInformationTitle = true,
                            showPhoneNumber = true,
                            phoneNumberText = "Mobile phone: 8012345678",
                            isPhoneNumberAuthEnabled = false,
                            showEmailAddress = true,
                            emailAddressText = "Email Address: mrt_tester@marriott.com",
                            buttonText = "Confirm",
                            showEditPersonalInformationButton = true
                    ),
                    onCloseClick = {},
                    onConfirmClick = {},
                    onEditInfoClick = {}
            )
        }
    }
}