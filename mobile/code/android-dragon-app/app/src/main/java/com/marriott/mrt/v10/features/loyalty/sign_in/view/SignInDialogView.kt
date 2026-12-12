package com.marriott.mrt.v10.features.loyalty.sign_in.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.InlineMessage
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.ListSwitch
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.quick_login.QuickLoginItem
import com.marriott.mrt.v10.features.loyalty.sign_in.view_model.SignInDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.view_model.SignInDialogViewModel

@Composable
fun SignInDialogView(viewModel: SignInDialogViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    SignInDialogViewContent(
            state = state,
            onCloseClick = viewModel::closeDialog,
            onChangePasswordClicked = viewModel::onClickChangePassword,
            onUsernameChanged = viewModel::onUsernameChanged,
            onPasswordChanged = viewModel::onPasswordChanged,
            onTouchIdToggled = viewModel::onTouchIdToggled,
            onQuickLoginItemSelected = viewModel::onClickQuickLoginItems,
            onSignInClicked = viewModel::handleSignInButtonClick,
            onNeedHelpClicked = viewModel::onNeedHelpClicked,
            onJoinClicked = viewModel::onJoinMarriottClicked,
            onPrivacyCenterClicked = viewModel::onDataPrivacyCenterClicked,
            onActivateAccountClicked = viewModel::onActivateAccountClicked,
    )
}

@Composable
fun SignInDialogViewContent(
        state: SignInDialogState,
        onCloseClick: (Boolean) -> Unit,
        onChangePasswordClicked: () -> Unit,
        onUsernameChanged: (String) -> Unit,
        onPasswordChanged: (String) -> Unit,
        onTouchIdToggled: (Boolean) -> Unit,
        onQuickLoginItemSelected: (QuickLoginItem) -> Unit,
        onSignInClicked: () -> Unit,
        onNeedHelpClicked: () -> Unit,
        onJoinClicked: () -> Unit,
        onPrivacyCenterClicked: () -> Unit,
        onActivateAccountClicked: () -> Unit,
) {
    val maxPasswordLength = LocalContext.current.resources.getInteger(R.integer.password_max_length)
    BottomSheet(onDismiss = { onCloseClick(true) }, modifier = Modifier.fillMaxSize()) {
        Row(
                modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(top = generalDimens.space_large),
                verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                    text = stringResource(id = R.string.SIGN_IN_HEADER_TEXT),
                    type = Text.Type.TITLE,
                    textSize = Text.Size.SMALL,
                    modifier = Modifier
                            .weight(1f)
                            .testTag("pageTitle")
            )

            Row(
                    modifier = Modifier
                            .wrapContentSize()
                            .offset(x = generalDimens.space_small)
                            .clickable(onClick = onJoinClicked)
                            .padding(all = generalDimens.space_small),
                    verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                        text = stringResource(id = R.string.LOGIN_PAGE_JOIN_MARRIOTT_BONVOY),
                        type = Text.Type.BUTTON,
                        textSize = Text.Size.SMALL,
                )
                Icon(
                        modifier = Modifier.padding(start = generalDimens.space_small),
                        painter = painterResource(R.drawable.ic_arrow_forward_10),
                        contentDescription = null,
                        tint = colors.iconDefault,
                )
            }
        }
        Column(
                modifier = Modifier
                        .fillMaxSize()
                        .background(colors.baseBackground)
                        .verticalScroll(rememberScrollState())
        ) {
            Column(
                    modifier = Modifier
                            .background(colors.contentBackground)
                            .padding(horizontal = generalDimens.space_xlarge)
                            .fillMaxWidth()
            ) {
                state.sigInApiError?.let {
                    InlineMessage(
                            headerText = state.messageInlineErrorTitle,
                            bodyText = state.sigInApiError,
                            contentColor = colors.errorText,
                            button = {
                                state.messageInlineErrorButtonText?.let {
                                    Row {
                                        Text(
                                                text = state.messageInlineErrorButtonText,
                                                type = Text.Type.ERROR,
                                                textSize = Text.Size.X_SMALL,
                                                modifier = Modifier.testTag("errorMessage")
                                        )
                                    }
                                }
                            },
                            borderColor = colors.messageBorderError,
                            icon = {
                                Image(
                                        painterResource(
                                                id = R.drawable.ic_info_10
                                        ),
                                        null,
                                        modifier = Modifier.size(16.dp).testTag("errorIcon"),
                                        colorFilter = ColorFilter.tint(colors.messageBorderError)
                                )
                            },
                            modifier = Modifier
                                    .padding(top = generalDimens.space_demi_xlarge)
                                    .clickable {
                                        onChangePasswordClicked()
                                    }
                    )
                }


                CompositionLocalProvider(
                        with(StaticBonvoyColors) {
                            val colors = LocalBonvoyColors.current
                            val isDarkMode = BonvoyTheme.darkTheme

                            LocalBonvoyColors provides remember(isDarkMode) {
                                colors.copy(
                                        textFieldUnderline = neutral_30,
                                        textFieldUnderlineFocused = if (isDarkMode) base_20 else base_10,
                                )
                            }
                        }
                ) {
                    TextField(
                            text = state.maskedUserName ?: state.userName,
                            onValueChange = { onUsernameChanged(it) },
                            type = TextField.Type.CLEAR,
                            inputType = TextField.InputType.TEXT_EMAIL_ADDRESS,
                            hint = state.userNameHint,
                            error = state.userNameErrorMsg,
                            enabled = !state.isSignInButtonLoading,
                            modifier = Modifier
                                    .padding(top = generalDimens.space_large)
                                    .onFocusChanged { focusState ->
                                        state.maskedUserName?.let {
                                            if (focusState.isFocused) onUsernameChanged("")
                                        }
                                    }.testTag("emailField")
                    )
                    TextField(
                            text = state.password,
                            onValueChange = { onPasswordChanged(it.take(maxPasswordLength)) },
                            type = TextField.Type.PASSWORD,
                            inputType = TextField.InputType.PASSWORD,
                            hint = stringResource(id = R.string.LOGIN_PAGE_PASSWORD_TITLE),
                            error = state.passErrorMsg,
                            enabled = !state.isSignInButtonLoading,
                            modifier = Modifier
                                    .padding(top = generalDimens.space_large)
                                    .testTag("passwordField")
                    )
                    ListSwitch(
                            checked = state.isBiometricEnabled,
                            title = stringResource(id = R.string.ENABLE_BIOMETRICS),
                            onCheckedChange = onTouchIdToggled,
                            useLegacySwitch = true,
                            modifier = Modifier
                                    .padding(top = generalDimens.space_large)
                                    .testTag("biometricsSwitch")
                    )
                    Divider(Modifier.padding(top = generalDimens.space_large))
                    if (state.quickLoginEnabled) {
                        TextField(
                                text = stringResource(
                                        id = R.string.QUICK_LOGIN_DROPDOWN_DESCRIPTION_TEXT
                                ),
                                onValueChange = {},
                                type = TextField.Type.DROPDOWN,
                                hint = stringResource(id = R.string.QUICK_LOGIN_DROPDOWN_HINT_HEADER),
                                dropdownItems = state.quickLoginDescriptions,
                                onDropdownItemSelected = { index: Int, _: String ->
                                    onQuickLoginItemSelected(
                                            state.quickLogins[index]
                                    )
                                },
                                modifier = Modifier
                                        .padding(top = generalDimens.space_medium)
                                        .testTag("quickLoginField")
                        )
                    }
                }
                PrimaryButton(
                        label = stringResource(id = R.string.LOGIN_PAGE_SIGNIN_BUTTON_TITLE),
                        loadingText = stringResource(
                                id = R.string.LOGIN_PAGE_SIGNIN_BUTTON_SIGNING_TITLE
                        ),
                        isLoading = state.isSignInButtonLoading,
                        modifier = Modifier
                                .padding(vertical = generalDimens.space_demi_xlarge)
                                .testTag("signInButton")
                ) {
                    onSignInClicked()
                }

                Divider()

                ListLink(
                        header1 = stringResource(R.string.NEED_HELP_PAGE_NEED_TO_CREATE_PASSWORD_TITLE),
                        body = stringResource(R.string.NEED_HELP_PAGE_NEED_TO_CREATE_PASSWORD_SUBTITLE),
                        autosizeText = false,
                        onClick = onActivateAccountClicked,
                        innerPadding = PaddingValues(
                                top = 6.dp,
                                bottom = generalDimens.space_demi_xlarge,
                        ),
                        modifier = Modifier.testTag("needToActivateAccountLink")
                )
            }
            Column(
                    Modifier
                            .fillMaxWidth()
                            .padding(horizontal = generalDimens.space_xlarge)
            ) {
                ListLink(
                        type = ListLink.Type.LARGE,
                        header1 = stringResource(id = R.string.NEED_HELP_SIGNING_IN_TITLE),
                        endImage = {
                            Icon(
                                    painter = painterResource(id = R.drawable.ic_arrow_right_10),
                                    contentDescription = null,
                                    tint = colors.iconDefault
                            )
                        },
                        horizontalDivider = true,
                        modifier = Modifier.testTag("needHelpLink")
                ) {
                    onNeedHelpClicked()
                }
                ListLink(
                        type = ListLink.Type.LARGE,
                        header1 = stringResource(id = R.string.LOGIN_PAGE_DATA_PRIVACY_CENTER),
                        endImage = {
                            Icon(
                                    painter = painterResource(id = R.drawable.ic_arrow_right_10),
                                    contentDescription = null,
                                    tint = colors.iconDefault
                            )
                        },
                        horizontalDivider = true,
                        modifier = Modifier.testTag("dataPrivacyLink")
                ) {
                    onPrivacyCenterClicked()
                }
            }
        }
    }

}

@Preview
@Composable
fun SignInDialogViewPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            SignInDialogViewContent(
                    state = SignInDialogState(
                            sigInApiError = stringResource(
                                    id = R.string.FINGERPRINT_NOT_ENROLLED_ERROR
                            ),
                            userNameHint = stringResource(
                                    id = R.string.LOGIN_PAGE_EMAIL_OR_REWARDS_NUMBER_TITLE
                            ),
                            quickLoginEnabled = true,
                            quickLoginDescriptions = listOf("Profile", "Trips")
                    ),
                    onCloseClick = {},
                    onChangePasswordClicked = {},
                    onUsernameChanged = {},
                    onPasswordChanged = {},
                    onTouchIdToggled = {},
                    onQuickLoginItemSelected = {},
                    onSignInClicked = {},
                    onNeedHelpClicked = {},
                    onJoinClicked = {},
                    onPrivacyCenterClicked = {},
                    onActivateAccountClicked = {},
            )
        }
    }
}