package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.InlineMessage
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.RadioButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.v10.core.repositories.assess_customer_risks.AssessCustomerRiskAuthenticationMethodTypes
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view_model.EAAMFAViewModel
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.eaa.view_model.EAAMFAViewState
import com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.mfa.MFAEditPersonalInfoChangePasswordListItem
import com.marriott.mrt.v10.features.loyalty.sub_features.view.adapter.model.mfa.MFAEditPersonalInfoChangePasswordListItemActions

@Composable
fun EAAMFAView(viewModel: EAAMFAViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    EAAMFAViewContent(
            state = state,
            onClose = viewModel::onClickBackButton,
            onCantAccessCodeInfoClick = viewModel::onCantAccessCodeInfoPressed,
            onClickSubmit = viewModel::onClickSubmit,
            onClickTermsConditions = viewModel::onClickTermsAndConditions,
            onVerificationCodeChange = viewModel::onVerificationCodeTextChanged,
            onRequestNewCodeClick = viewModel::onClickRequestANewOne,
            onVerifyClick = viewModel::onClickVerify,
            onContactCareClick = viewModel::onClickContactCustomerCareButton,
            onVisitHelpCenterClick = viewModel::onClickVisitHelpCenter
    )
}

@Composable
fun EAAMFAViewContent(
        state: EAAMFAViewState,
        onClose: () -> Unit,
        onCantAccessCodeInfoClick: () -> Unit,
        onClickSubmit: () -> Unit,
        onClickTermsConditions: () -> Unit,
        onVerificationCodeChange: (String) -> Unit,
        onRequestNewCodeClick: () -> Unit,
        onVerifyClick: () -> Unit,
        onContactCareClick: () -> Unit,
        onVisitHelpCenterClick: () -> Unit
) {
    Column(
            modifier = Modifier.fillMaxSize()
                    .nestedScroll(rememberNestedScrollInteropConnection())
                    .background(
                            colors.contentBackground, RoundedCornerShape(
                            generalDimens.border_radius_demi_xlarge,
                            generalDimens.border_radius_demi_xlarge
                    )
                    ), horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(Modifier.fillMaxWidth()) {
            Box(
                    Modifier
                            .padding(top = generalDimens.space_medium)
                            .size(47.dp, 4.dp)
                            .align(Alignment.TopCenter)
                            .background(colors.iconAlt, RoundedCornerShape(50))
            )
            Box(
                    Modifier
                            .fillMaxWidth()
                            .height(64.dp)
                            .padding(
                                    top = generalDimens.space_demi_xlarge,
                                    bottom = generalDimens.space_large
                            )
            ) {
                    Icon(
                            painterResource(
                                    com.marriott.mrt.bonvoy_components.R.drawable.ic_arrow_back),
                            stringResource(com.marriott.mrt.bonvoy_components.R.string.BACK_ADA),
                            tint = colors.iconDefault,
                            modifier = Modifier
                                    .padding(
                                            start = generalDimens.space_xlarge,
                                    )
                                    .clickable { onClose() }
                                    .align(Alignment.CenterStart)
                    )
            }
        }
        Text(
                text = stringResource(id = R.string.OTP_OPTIONS_SCREEN_TITLE_TEXT),
                type = Text.Type.TITLE,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                        .padding(horizontal = generalDimens.space_xlarge)
                        .padding(top = generalDimens.space_medium)
                        .align(Alignment.Start)
        )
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
                            .padding(bottom = generalDimens.space_xlarge)
                            .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (state.noneVisible) {
                    OtpNoOptionsView(
                            onContactCareClick = onContactCareClick
                    )
                } else {
                    if (state.isOTPViewEnabled) {
                        OtpVerifyView(
                                state = state,
                                onVerificationCodeChanged = onVerificationCodeChange,
                                onRequestNewCodeClick = onRequestNewCodeClick,
                                onVerifyClick = onVerifyClick
                        )
                    } else {
                        OtpOptionsView(
                                state = state,
                                onCantAccessCodeInfoClick = onCantAccessCodeInfoClick,
                                onClickSubmit = onClickSubmit,
                                onClickTermsConditions = onClickTermsConditions
                        )
                    }
                }
            }
            ListLink(
                    type = ListLink.Type.LARGE,
                    header1 = state.helpCenterTitle?.let {
                        stringResource(
                                id = state.helpCenterTitle
                        )
                    },
                    endImage = state.helpCenterEndImageIcon?.let {
                        {
                            Icon(
                                    painterResource(id = state.helpCenterEndImageIcon),
                                    contentDescription = null,
                                    tint = colors.iconDefault
                            )
                        }
                    },
                    overline = stringResource(id = R.string.NEED_MORE_HELP_TEXT),
                    modifier = Modifier.padding(
                            horizontal = generalDimens.space_xlarge,
                            vertical = generalDimens.space_large
                    )
            ) {
                onVisitHelpCenterClick()
            }
        }
    }
}

@Composable
fun OtpNoOptionsView(onContactCareClick: () -> Unit) {
    Text(
            text = stringResource(id = R.string.OTP_NO_OPTIONS_HEADER_LABEL_TEXT),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
            modifier = Modifier.padding(top = generalDimens.space_large)
    )
    PrimaryButton(
            label = stringResource(id = R.string.OTP_OPTIONS_CALL_BUTTON_TEXT),
            modifier = Modifier.padding(top = generalDimens.space_xlarge)
    ) {
        onContactCareClick()
    }
}

@Composable
fun OtpVerifyView(
        state: EAAMFAViewState,
        onVerificationCodeChanged: (String) -> Unit,
        onRequestNewCodeClick: () -> Unit,
        onVerifyClick: () -> Unit
) {
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start) {
        state.errorMessage?.let {
            InlineMessage(
                    bodyText = state.errorMessage,
                    bodyStyle = textStyles.textBodyXSmall,
                    icon = {
                        Image(
                                painterResource(
                                        id = R.drawable.ic_info_10
                                ),
                                null,
                                modifier = Modifier.size(16.dp),
                                colorFilter = ColorFilter.tint(colors.messageBorderError)
                        )
                    },
                    borderColor = colors.messageBorderError,
                    modifier = Modifier
                            .padding(top = generalDimens.space_demi_xlarge)
            )
        }
        Text(
                text = state.codeSentViaText,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.padding(top = generalDimens.space_xlarge)
        )
        TextField(
                text = state.verificationCode,
                type = TextField.Type.CLEAR,
                onValueChange = onVerificationCodeChanged,
                inputType = TextField.InputType.NUMBER,
                hint = stringResource(id = R.string.OTP_SUBMIT_TEXTFIELD_LABEL_TEXT),
                modifier = Modifier.padding(top = generalDimens.space_large)
        )
        Text(
                text = stringResource(id = R.string.OTP_SUBMIT_REQUEST_NEW_LABEL_TEXT),
                type = Text.Type.OVERLINE,
                textSize = Text.Size.SMALL,
                modifier = Modifier.padding(top = generalDimens.space_demi_xlarge)
        )
        TextButton(
                label = stringResource(id = R.string.OTP_SUBMIT_REQUEST_NEW_BUTTON_TEXT),
                rightIcon = R.drawable.ic_forward_arrow_10,
                padding = PaddingValues(0.dp),
                modifier = Modifier.padding(vertical = generalDimens.space_medium)
        ) {
            onRequestNewCodeClick()
        }
        PrimaryButton(
                label = stringResource(id = R.string.OTP_SUBMIT_DONE_BUTTON_TEXT),
                isLoading = state.isVerifyButtonLoading,
                modifier = Modifier.padding(
                        top = generalDimens.space_xlarge,
                        bottom = generalDimens.space_large
                )
        ) {
            onVerifyClick()
        }
    }
}

@Composable
fun OtpOptionsView(
        state: EAAMFAViewState, onCantAccessCodeInfoClick: () -> Unit, onClickSubmit: () -> Unit,
        onClickTermsConditions: () -> Unit
) {

    Text(
            text = stringResource(id = R.string.OTP_OPTIONS_CODE_INFO_LABEL_TEXT),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
            modifier = Modifier.padding(top = generalDimens.space_large)
    )
    Row(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_demi_xlarge),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
    ) {
        Text(
                text = state.codeSentTipText,
                type = Text.Type.OVERLINE,
                textSize = Text.Size.SMALL
        )
        Icon(
                painter = painterResource(id = R.drawable.ic_info_10),
                contentDescription = null,
                tint = colors.actionDisabledAlternate,
                modifier = Modifier
                        .padding(horizontal = 2.dp)
                        .size(13.dp)
                        .clickable { onCantAccessCodeInfoClick() })
        Text(
                text = state.codeSentViaColon,
                type = Text.Type.OVERLINE,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                        .padding(start = 2.dp)
                        .clickable { onCantAccessCodeInfoClick() }
        )
    }
    Column(
            Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_large),
            horizontalAlignment = Alignment.Start
    ) {
        state.otpViaTypeList.forEach { item ->
            item.emailAddressOrPhoneNumber?.let {
                RadioButton(
                        checked = item.isChecked,
                        label = item.emailAddressOrPhoneNumber,
                        textStyle = textStyles.textButtonLarge,
                        modifier = Modifier.padding(
                                vertical = generalDimens.space_large,
                                horizontal = generalDimens.space_small
                        )
                ) {
                    item.actions.onOTPRadioButtonClicked(item)
                }
            }
        }
    }
    PrimaryButton(
            label = stringResource(id = R.string.OTP_OPTIONS_DONE_BUTTON_TEXT),
            isLoading = state.isVerifyButtonLoading,
            modifier = Modifier.padding(top = generalDimens.space_xlarge)
    ) {
        onClickSubmit()
    }
    Text(
            text = stringResource(
                    id = R.string.OTP_OPTIONS_SMS_DATA_RATES_MESSAGE_LABEL_TEXT
            ),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = generalDimens.space_demi_xlarge)
    )
    TextButton(
            label = stringResource(id = R.string.ABOUT_MENU_TERMS_TITLE),
            rightIcon = R.drawable.ic_forward_arrow_10,
            modifier = Modifier.padding(vertical = generalDimens.space_medium)
    ) {
        onClickTermsConditions()
    }
}

@Preview
@Composable
fun EAAMFAViewPreview() {
    BonvoyTheme {
        Column {
            EAAMFAViewContent(
                    state = EAAMFAViewState(isOTPViewEnabled = true, otpViaTypeList = listOf(
                            MFAEditPersonalInfoChangePasswordListItem(
                                    authenticationMethod = AssessCustomerRiskAuthenticationMethodTypes.OOB_EMAIL,
                                    emailAddressOrPhoneNumber = stringResource(
                                            R.string.OTP_OPTIONS_EMAIL_LABEL_TEXT,
                                            "jo...@gamifu.com"
                                    ),
                                    maskedEmailOrPhoneNumber = "jo...@gamifu.com",
                                    false,
                                    phoneNumberLastFourDigits = "",
                                    actions = object :
                                        MFAEditPersonalInfoChangePasswordListItemActions {
                                        override fun onOTPRadioButtonClicked(
                                                otpItem: MFAEditPersonalInfoChangePasswordListItem
                                        ) {
                                            // Nothing
                                        }
                                    }
                            )
                    ), codeSentTipText = stringResource(
                            id = R.string.OTP_OPTIONS_DETAIL_LABEL_TEXT
                    ).filter { it != ':' }, codeSentViaColon = ":",
                                            helpCenterTitle = R.string.VISIT_HELP_CENTER_TEXT
                    ), {}, {}, {}, {}, {}, {}, {}, {}, {})
        }
    }
}