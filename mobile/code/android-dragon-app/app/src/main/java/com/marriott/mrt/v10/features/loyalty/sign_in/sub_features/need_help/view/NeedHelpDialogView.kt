package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view_model.NeedHelpDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.need_help.view_model.NeedHelpDialogViewModel

@Composable
fun NeedHelpDialogView(viewModel: NeedHelpDialogViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    NeedHelpDialogViewContent(
            state,
            viewModel::onForgotPasswordClicked,
            viewModel::onForgotMemberNumberClicked,
            viewModel::onForgotEmailClicked,
            viewModel::onVisitHelpCenterClicked,
            viewModel::onBackClicked
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun NeedHelpDialogViewContent(
        state: NeedHelpDialogState,
        onForgotPasswordClicked: () -> Unit,
        onForgotNumberClicked: () -> Unit,
        onForgotEmailClicked: () -> Unit,
        onVisitHelpCenterClicked: () -> Unit,
        onUp: () -> Unit
) {
    Column(
            Modifier
                    .fillMaxHeight()
                    .nestedScroll(rememberNestedScrollInteropConnection())
                    .fillMaxWidth()
                    .background(
                            colors.contentBackground,
                            RoundedCornerShape(
                                    generalDimens.border_radius_demi_xlarge,
                                    generalDimens.border_radius_demi_xlarge
                            )
                    ).semantics { testTagsAsResourceId = true },
            horizontalAlignment = Alignment.CenterHorizontally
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
                                com.marriott.mrt.bonvoy_components.R.drawable.ic_arrow_back
                        ),
                        stringResource(com.marriott.mrt.bonvoy_components.R.string.CLOSE_ADA),
                        tint = colors.iconAction,
                        modifier = Modifier
                                .padding(
                                        start = generalDimens.space_xlarge,
                                )
                                .clickable { onUp() }
                                .align(Alignment.CenterStart)
                                .testTag("backButton")
                )
            }
        }
        Column(
                Modifier
                        .fillMaxSize()
                        .background(colors.baseBackground)
                        .verticalScroll(rememberScrollState())
        ) {
            Column(
                    Modifier
                            .background(colors.contentBackground)
                            .padding(
                                    top = generalDimens.space_large,
                                    bottom = generalDimens.space_xlarge
                            )
            ) {
                Text(
                        R.string.NEED_HELP_SIGNING_IN_TITLE, Text.Type.TITLE, Text.Size.SMALL,
                        Modifier
                                .padding(horizontal = generalDimens.space_xlarge)
                                .testTag("needHelpPageTitle")
                )
                ListLink(
                        header1 = stringResource(
                                R.string.LOGIN_PAGE_FORGOT_PASSWORD_BUTTON_TITLE
                        ),
                        autosizeText = false,
                        body = state.resetPasswordHintText?.let { stringResource(it) },
                        onClick = onForgotPasswordClicked,
                        horizontalDivider = true,
                        modifier = Modifier.padding(
                                horizontal = generalDimens.space_xlarge
                        ).testTag("forgotPasswordLink")
                )
                ListLink(
                        header1 = stringResource(
                                R.string.NEED_HELP_PAGE_FORGOT_MEMBER_NUMBER_TITLE
                        ),
                        body = stringResource(
                                R.string.NEED_HELP_PAGE_FORGOT_MEMBER_NUMBER_SUBTITLE
                        ),
                        autosizeText = false,
                        onClick = onForgotNumberClicked,
                        horizontalDivider = true,
                        modifier = Modifier.padding(
                                horizontal = generalDimens.space_xlarge
                        ).testTag("forgotMemberNumberLink")
                )
                ListLink(
                        header1 = stringResource(
                                R.string.NEED_HELP_PAGE_FORGOT_EMAIL_ADDRESS_TITLE
                        ),
                        body = state.phoneNumber,
                        bodyStyle = BonvoyTheme.textStyles.textBodySmall.copy(
                                color = colors.alternateText
                        ),
                        onClick = onForgotEmailClicked,
                        endImage = {
                            Image(
                                    painterResource(R.drawable.ic_call_10), null,
                                    colorFilter = ColorFilter.tint(
                                            colors.iconDefault
                                    )
                            )
                        },
                        modifier = Modifier.padding(
                                horizontal = generalDimens.space_xlarge
                        ).testTag("forgotEmailLink")
                )
            }
            ListLink(
                    Modifier
                            .padding(horizontal = generalDimens.space_xlarge)
                            .padding(top = generalDimens.space_demi_xlarge)
                            .testTag("needMoreHelpLink"),
                    header1 = state.helpCenterTitle?.let { stringResource(it) },
                    overline = stringResource(R.string.NEED_MORE_HELP_TEXT),
                    endImage = state.helpCenterEndImageIcon?.let {
                        {
                            Image(
                                    painterResource(
                                            it
                                    ), null,
                                    colorFilter = ColorFilter.tint(colors.iconDefault)
                            )
                        }
                    },
                    onClick = onVisitHelpCenterClicked,
                    horizontalDivider = true
            )
        }
    }
}

@Preview
@Composable
private fun NeedHelpDialogViewContentPreview() {
    BonvoyTheme {
        NeedHelpDialogViewContent(
                NeedHelpDialogState(

                ), {}, {}, {}, {}, {})
    }
}