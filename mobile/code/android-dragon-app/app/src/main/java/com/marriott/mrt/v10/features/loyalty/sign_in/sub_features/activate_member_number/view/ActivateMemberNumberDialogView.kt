package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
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
import com.marriott.mrt.core.util.StringConstants.UNITED_STATES_COUNTRY_CODE
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateMemberNumberDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.activate_member_number.view_model.ActivateMemberNumberViewModel

@Composable
fun ActivateMemberNumberDialogView(viewModel: ActivateMemberNumberViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    ActivateMemberNumberDialogViewContent(
            state,
            viewModel::onBackClicked,
            viewModel::onMemberNumberChanged,
            viewModel::onFirstNameChanged,
            viewModel::onLastNameChanged,
            viewModel::onCountrySelected,
            viewModel::onPostalCodeChanged,
            viewModel::onContinueClicked,
            viewModel::onVisitHelpCenterClicked,
            viewModel::onDataPrivacyCenterClicked,
            viewModel::onInfoClicked
    )
}

@Composable
fun ActivateMemberNumberDialogViewContent(
        state: ActivateMemberNumberDialogState,
        onUpClicked: () -> Unit,
        onMemberNumberChanged: (String) -> Unit,
        onFirstNameChanged: (String) -> Unit,
        onLastNameChanged: (String) -> Unit,
        onCountrySelected: (index: Int, name: String) -> Unit,
        onPostalCodeChanged: (String) -> Unit,
        onContinueClicked: () -> Unit,
        onVisitHelpCenterClicked: () -> Unit,
        onDataPrivacyCenterClicked: () -> Unit,
        onInfoClicked: () -> Unit
) {
    BottomSheet(onDismiss = onUpClicked, modifier = Modifier.fillMaxHeight()) {
        Column(Modifier.fillMaxHeight()) {
            Text(
                    R.string.ACTIVATE_ACCOUNT_TITLE_LABEL, Text.Type.TITLE, Text.Size.SMALL,
                    modifier = Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(bottom = BonvoyTheme.generalDimens.space_large)
                            .testTag("ActivateAccountPageTitle")
            )
            Text(
                    stringResource(R.string.STEP_X_OF_Y, 1, 2), Text.Type.LABEL, Text.Size.X_SMALL,
                    Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(bottom = BonvoyTheme.generalDimens.space_medium)
                            .testTag("steps")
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
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge),
                        verticalArrangement = Arrangement.spacedBy(
                                BonvoyTheme.generalDimens.space_demi_xlarge
                        )
                ) {
                    val maxFirstNameLength =
                            LocalContext.current.resources.getInteger(
                                    R.integer.first_name_max_length
                            )
                    val maxLastNameLength =
                            LocalContext.current.resources.getInteger(
                                    R.integer.last_name_max_length
                            )
                    val countryNameList = remember(state.countryList) {
                        state.countryList.map { it.description ?: "" }
                    }

                    state.activateMemberNumberApiError?.let {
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

                    TextField(
                            state.memberNumber ?: "",
                            {
                                onMemberNumberChanged(it.filter { it.isDigit() })
                            },
                            hint = stringResource(R.string.STAY_FOLIO_TEXT_MEMBER_NUMBER),
                            modifier = Modifier.testTag("memberNumberField"),
                            error = state.memberNumberErrorMsg?.let {
                                stringResource(it)
                            },
                            singleLine = true,
                            trailingIcon = {
                                Icon(
                                        painterResource(
                                                R.drawable.ic_info_10
                                        ),
                                        contentDescription = null,
                                        modifier = Modifier
                                                .size(24.dp)
                                                .clickable(onClick = onInfoClicked)
                                                .testTag("memberNumberFieldIcon"),
                                        tint = BonvoyTheme.colors.actionSecondary,
                                )
                            }
                    )

                    val nameFields = listOf<@Composable () -> Unit>(
                            {
                                TextField(
                                        state.firstName ?: "",
                                        {
                                            onFirstNameChanged(it.take(maxFirstNameLength))
                                        },
                                        imeAction = ImeAction.Next,
                                        singleLine = true,
                                        error = state.firstNameErrorMsg?.let { stringResource(it) },
                                        hint = stringResource(
                                                R.string.FORGOT_PASSWORD_FIRST_NAME_LABEL
                                        ),
                                        modifier = Modifier.weight(1f).testTag("firstNameField")
                                )
                            },
                            {
                                TextField(
                                        state.lastName ?: "",
                                        {
                                            onLastNameChanged(it.take(maxLastNameLength))
                                        },
                                        imeAction = ImeAction.Done,
                                        singleLine = true,
                                        error = state.lastNameErrorMsg?.let { stringResource(it) },
                                        hint = stringResource(R.string.FORGOT_PASSWORD_LAST_NAME_LABEL),
                                        modifier = Modifier.weight(1f).testTag("lastNameField")
                                )
                            }
                    )
                    Row(
                            horizontalArrangement = Arrangement.spacedBy(
                                    BonvoyTheme.generalDimens.space_medium
                            )
                    ) {
                        if (LocaleUtils.isMainlandChinaLocale()) {
                            nameFields.reversed().forEach { it() }
                        } else {
                            nameFields.forEach { it() }
                        }
                    }
                    TextField(
                            state.selectedCountryName ?: "",
                            {},
                            type = TextField.Type.DROPDOWN,
                            dropdownItems = countryNameList,
                            onDropdownItemSelected = onCountrySelected,
                            singleLine = true,
                            error = state.countryErrorMsg?.let {
                                stringResource(it)
                            },
                            hint = stringResource(R.string.FORGOT_PASSWORD_COUNTRY_LABEL),
                            modifier = Modifier.testTag("countryField")
                    )
                    state.postalCodeLabel?.let { postalCodeLabel ->
                        TextField(
                                state.zipCode ?: "",
                                {
                                    val value = if (state.selectedCountryCode == UNITED_STATES_COUNTRY_CODE) {
                                        it.filter { it.isDigit() }
                                    } else it
                                    onPostalCodeChanged(value)
                                },
                                type = TextField.Type.CLEAR,
                                singleLine = true,
                                error = state.zipCodeErrorMsg?.let {
                                    stringResource(it)
                                },
                                inputType = if (state.selectedCountryCode == UNITED_STATES_COUNTRY_CODE) {
                                    TextField.InputType.NUMBER
                                } else TextField.InputType.TEXT,
                                hint = stringResource(postalCodeLabel),
                                modifier = Modifier.testTag("zipCodeField")
                        )
                    }
                    PrimaryButton(
                            label = stringResource(R.string.CONTINUE_BUTTON_TITLE),
                            modifier = Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_medium,
                                    bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                            ).testTag("continueButton"),
                            enabled = !state.isContinueButtonLoading,
                            isLoading = state.isContinueButtonLoading,
                            onClick = onContinueClicked
                    )
                }
                Text(
                        R.string.NEED_MORE_HELP_TEXT, Text.Type.OVERLINE, Text.Size.MEDIUM,
                        Modifier
                                .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                                .testTag("needMoreHelpLabel")
                )
                ListLink(
                        header1 = stringResource(state.helpCenterTitle),
                        horizontalDivider = true,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_demi_xlarge
                        ).testTag("visitHelpCenterLink"),
                        onClick = onVisitHelpCenterClicked
                )
                ListLink(
                        header1 = stringResource(R.string.ACTIVATE_PRIVACY_STATEMENT),
                        horizontalDivider = true,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_large
                        ).testTag("dataPrivacyLink"),
                        onClick = onDataPrivacyCenterClicked
                )
            }
        }
    }
}

@Preview
@Composable
fun ActivateMemberNumberDialogViewContentPreview() {
    ActivateMemberNumberDialogViewContent(ActivateMemberNumberDialogState(
    ), {}, {}, {}, {}, {_, _ ->}, {}, {}, {}, {}, {})
}