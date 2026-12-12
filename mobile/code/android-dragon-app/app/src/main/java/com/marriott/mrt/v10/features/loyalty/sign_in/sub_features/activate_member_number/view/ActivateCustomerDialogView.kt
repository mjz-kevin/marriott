package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.InlineMessage
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.extension.negativeHorizontalPadding
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateCustomerDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateCustomerViewModel

@Composable
fun ActivateCustomerDialogView(
        viewModel: ActivateCustomerViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    ActivateCustomerDialogViewContent(
            state,
            viewModel::onBackClicked,
            viewModel::openDialingCodeDropDown,
            viewModel::onCnMobileChanged,
            viewModel::onEmailAddressChanged,
            viewModel::onPasswordChanged,
            viewModel::onConfirmPasswordChanged,
            viewModel::onPasswordFieldGainedFocus,
            viewModel::onSubmitClicked,
            viewModel::onVisitHelpCenterClicked,
            viewModel::onDataPrivacyCenterClicked
    )
}

@Composable
private fun ActivateCustomerDialogViewContent(
        state: ActivateCustomerDialogState,
        onUpClicked: () -> Unit,
        onCnDropDownSelected: () -> Unit,
        onCnMobileChanged: (String) -> Unit,
        onEmailAddressChanged: (String) -> Unit,
        onPasswordChanged: (String) -> Unit,
        onConfirmPasswordChanged: (String) -> Unit,
        onPasswordFieldGainedFocus: () -> Unit,
        onSubmitClicked: () -> Unit,
        onVisitHelpCenterClicked: () -> Unit,
        onDataPrivacyCenterClicked: () -> Unit
) {
    BottomSheet(onDismiss = onUpClicked, modifier = Modifier.fillMaxHeight()) {
        Column(Modifier.fillMaxHeight()) {
            Text(
                    R.string.ACTIVATE_ACCOUNT_TITLE_LABEL, Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(bottom = BonvoyTheme.generalDimens.space_large)
            )
            Text(
                    stringResource(R.string.STEP_X_OF_Y, 2, 2), Text.Type.LABEL, Text.Size.X_SMALL,
                    Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(bottom = BonvoyTheme.generalDimens.space_medium)
            )
            Column(
                    Modifier
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                            .background(BonvoyTheme.colors.baseBackground)
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
            ) {
                Column(
                        Modifier
                                .negativeHorizontalPadding(BonvoyTheme.generalDimens.space_xlarge)
                                .background(BonvoyTheme.colors.contentBackground)
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                ) {
                    val maxPasswordLength =
                            LocalContext.current.resources.getInteger(R.integer.password_max_length)
                    val maxEmailLength =
                            LocalContext.current.resources.getInteger(R.integer.email_max_length)

                    state.activateCustomerApiError?.let {
                        InlineMessage(
                                it,
                                borderColor = BonvoyTheme.colors.messageBorderError,
                                icon = {
                                    Image(
                                            painterResource(id = R.drawable.ic_alert),
                                            null,
                                            modifier = Modifier.size(16.dp),
                                            colorFilter = ColorFilter.tint(
                                                    BonvoyTheme.colors.messageBorderError
                                            )
                                    )
                                },
                                modifier = Modifier.padding(
                                        top = BonvoyTheme.generalDimens.space_small,
                                        bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                                )
                        )
                    }
                    if (state.isChineseLocal) {
                        Text(
                                text = stringResource(id = state.mobileTitle),
                                type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE,
                                modifier = Modifier.padding(top = generalDimens.space_medium)
                        )
                        Row(modifier = Modifier.fillMaxWidth()) {
                            TextField(
                                    text = state.dialingCodeSelected,
                                    onValueChange = {},
                                    type = TextField.Type.DROPDOWN,
                                    onDropdownIconSelected = onCnDropDownSelected,
                                    modifier = Modifier.width(100.dp)
                            )
                            TextField(
                                    text = state.mobile,
                                    onValueChange = onCnMobileChanged,
                                    type = TextField.Type.CLEAR,
                                    error = state.mobileError?.let { stringResource(id = it) },
                                    inputType = TextField.InputType.PHONE,
                                    imeAction = ImeAction.Next,
                                    modifier = Modifier
                                            .padding(start = 10.dp)
                                            .fillMaxWidth()
                                            .height(40.dp)
                            )
                        }
                    }
                    TextField(
                            state.emailAddress,
                            {
                                onEmailAddressChanged(it.take(maxEmailLength))
                            },
                            hint = stringResource(state.emailHintText),
                            error = state.emailAddressErrorMsg?.let {
                                stringResource(it)
                            },
                            singleLine = true
                    )
                    TextField(
                            state.password,
                            {
                                onPasswordChanged(it.take(maxPasswordLength))
                            },
                            type = TextField.Type.PASSWORD,
                            singleLine = true,
                            hint = stringResource(R.string.JOIN_NOW_PASSWORD),
                            modifier = Modifier.onFocusChanged {
                                if (it.hasFocus) {
                                    onPasswordFieldGainedFocus()
                                }
                            }
                    )
                    if (state.showPasswordRules) {
                        Text(
                                R.string.JOIN_NOW_PASSWORD_TITLE, Text.Type.BODY, Text.Size.SMALL,
                                Modifier
                                        .padding(
                                                top = BonvoyTheme.generalDimens.space_large,
                                                bottom = BonvoyTheme.generalDimens.space_small
                                        )
                        )
                        state.passwordRulesWrapper.passwordRulesList.forEach { rule ->
                            Row(
                                    Modifier.padding(top = BonvoyTheme.generalDimens.space_medium),
                                    horizontalArrangement = Arrangement.spacedBy(
                                            BonvoyTheme.generalDimens.space_medium
                                    ),
                                    verticalAlignment = Alignment.CenterVertically
                            ) {
                                Image(painterResource(rule.passwordCriteriaMatchIcon), null)
                                Text(rule.title, Text.Type.BODY, Text.Size.SMALL)
                            }
                        }
                    }
                    TextField(
                            state.confirmPassword,
                            {
                                onConfirmPasswordChanged(it.take(maxPasswordLength))
                            },
                            type = TextField.Type.PASSWORD,
                            singleLine = true,
                            hint = stringResource(R.string.JOIN_NOW_CONFIRM_PASSWORD),
                            error = state.confirmPasswordErrorMsg?.let {
                                stringResource(it)
                            }
                    )
                    PrimaryButton(
                            label = stringResource(R.string.OTP_OPTIONS_DONE_BUTTON_TEXT),
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_xlarge,
                                    bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                            ),
                            isLoading = state.isSubmitButtonLoading,
                            onClick = onSubmitClicked
                    )
                }
                Text(
                        R.string.NEED_MORE_HELP_TEXT, Text.Type.OVERLINE, Text.Size.MEDIUM,
                        Modifier
                                .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                )
                ListLink(
                        header1 = stringResource(state.helpCenterTitle),
                        horizontalDivider = true,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_demi_xlarge
                        ),
                        onClick = onVisitHelpCenterClicked
                )
                ListLink(
                        header1 = stringResource(R.string.ACTIVATE_PRIVACY_STATEMENT),
                        horizontalDivider = true,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_large
                        ),
                        onClick = onDataPrivacyCenterClicked
                )
            }
        }
    }
}


@Preview
@Composable
private fun ActivateCustomerDialogViewContentPreview() {
    BonvoyTheme {
        ActivateCustomerDialogViewContent(
                ActivateCustomerDialogState(
                        "First",
                        "Last",
                        "1234567890",
                        isChineseLocal = true,
                ), {}, {}, {}, {}, {}, {}, {}, {}, {}, {}
        )
    }
}