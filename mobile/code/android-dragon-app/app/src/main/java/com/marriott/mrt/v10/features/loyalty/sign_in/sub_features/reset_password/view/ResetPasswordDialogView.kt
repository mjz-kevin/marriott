package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.rememberNestedScrollInteropConnection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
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
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view_model.ResetPasswordDialogState
import com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.reset_password.view_model.ResetPasswordDialogViewModel

@Composable
fun ResetPasswordDialogView(viewModel: ResetPasswordDialogViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    ResetPasswordDialogViewContent(
            state,
            viewModel::onBackClicked,
            viewModel::onMemberNumberChanged,
            viewModel::onFirstNameChanged,
            viewModel::onLastNameChanged,
            viewModel::onCountrySelected,
            viewModel::performResetPassword,
            viewModel::onVisitHelpCenterClicked,
            viewModel::onLookUpMemberNumberClicked
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun ResetPasswordDialogViewContent(
        state: ResetPasswordDialogState,
        onUpClicked: () -> Unit,
        onMemberNumberChanged: (String) -> Unit,
        onFirstNameChanged: (String) -> Unit,
        onLastNameChanged: (String) -> Unit,
        onCountrySelected: (index: Int, name: String) -> Unit,
        onSubmitClicked: () -> Unit,
        onVisitHelpCenterClicked: () -> Unit,
        onLookUpMemberNumberClicked: () -> Unit
) {
    Box(Modifier.fillMaxSize()) {
        var showMemberNumberInfoBottomSheet by remember { mutableStateOf(false) }
        val bottomSheetVisibility by animateFloatAsState(
                if (showMemberNumberInfoBottomSheet) 1f else 0f, label = "fadeInOut"
        )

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
                                    .clickable { onUpClicked() }
                                    .align(Alignment.CenterStart)
                                    .testTag("backButton")
                    )
                }
            }
            Column(Modifier.fillMaxHeight()) {
                Text(
                        R.string.FORGOT_PASSWORD_TITLE, Text.Type.TITLE, Text.Size.SMALL,
                        modifier = Modifier
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                .padding(vertical = BonvoyTheme.generalDimens.space_large)
                                .testTag("resetPasswordPageTitle")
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
                                    .negativeHorizontalPadding(
                                            BonvoyTheme.generalDimens.space_xlarge
                                    )
                                    .background(BonvoyTheme.colors.contentBackground)
                                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                    .padding(bottom = 44.dp),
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

                        state.apiError?.let {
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
                                            top = BonvoyTheme.generalDimens.space_xlarge,
                                            bottom = BonvoyTheme.generalDimens.space_xlarge
                                    )
                            )
                        }

                        TextField(
                                state.userName ?: "",
                                {
                                    onMemberNumberChanged(it)
                                },
                                hint = state.userNameHint,
                                modifier = Modifier.testTag("memberField"),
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
                                                    .clickable {
                                                        showMemberNumberInfoBottomSheet = true
                                                    }.testTag("memberFieldIcon"),
                                            tint = BonvoyTheme.colors.actionSecondary,
                                    )
                                },
                                inputType = TextField.InputType.TEXT_EMAIL_ADDRESS,
                                enabled = !state.isSubmitButtonLoading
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
                                            error = state.firstNameErrorMsg?.let {
                                                stringResource(
                                                        it
                                                )
                                            },
                                            hint = stringResource(
                                                    R.string.FORGOT_PASSWORD_FIRST_NAME_LABEL
                                            ),
                                            enabled = !state.isSubmitButtonLoading,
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
                                            error = state.lastNameErrorMsg?.let {
                                                stringResource(
                                                        it
                                                )
                                            },
                                            hint = stringResource(
                                                    R.string.FORGOT_PASSWORD_LAST_NAME_LABEL
                                            ),
                                            enabled = !state.isSubmitButtonLoading,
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
                                hint = stringResource(R.string.FORGOT_PASSWORD_COUNTRY_LABEL),
                                modifier = Modifier.testTag("countryField")
                        )
                        Text(
                                R.string.FORGOT_PASSWORD_FORM_INSTRUCTIONS_LABEL,
                                Text.Type.BODY,
                                Text.Size.SMALL,
                                modifier = Modifier.testTag("instructionText")
                        )
                        PrimaryButton(
                                label = stringResource(
                                        R.string.FORGOT_PASSWORD_SUBMIT_BUTTON_TITLE
                                ),
                                modifier = Modifier.padding(
                                        top = BonvoyTheme.generalDimens.space_medium
                                ).testTag("submitButton"),
                                isLoading = state.isSubmitButtonLoading,
                                onClick = onSubmitClicked
                        )
                    }
                    Text(
                            R.string.NEED_MORE_HELP_TEXT, Text.Type.OVERLINE, Text.Size.MEDIUM,
                            Modifier
                                    .padding(top = generalDimens.space_xlarge)
                                    .testTag("needMoreHelpLabel")
                    )
                    ListLink(
                            header1 = stringResource(state.helpCenterTitle),
                            horizontalDivider = true,
                            modifier = Modifier.testTag("visitHelpCenterLink"),
                            endImage = {
                                Image(
                                        painterResource(
                                                state.helpCenterEndImageIcon
                                        ), null, colorFilter = ColorFilter.tint(
                                        BonvoyTheme.colors.iconDefault
                                )
                                )
                            },
                            onClick = onVisitHelpCenterClicked
                    )
                }
            }
        }

        if (bottomSheetVisibility > 0.01f) {
            Box(
                    Modifier
                            .fillMaxSize()
                            .alpha(bottomSheetVisibility)
                            .background(Color.Black.copy(alpha = 0.32f))
                            .clickable { showMemberNumberInfoBottomSheet = false })
        }
        AnimatedVisibility(
                showMemberNumberInfoBottomSheet, Modifier.align(Alignment.BottomCenter),
                enter = slideInVertically(initialOffsetY = { it }),
                exit = slideOutVertically(targetOffsetY = { it })
        ) {
            BottomSheet(
                    title = stringResource(
                            R.string.FORGOT_PASSWORD_MULTIPLE_ACCOUNTS_TITLE
                    ), onDismiss = { showMemberNumberInfoBottomSheet = false },
                    modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                val message = stringResource(R.string.FORGOT_PASSWORD_LOOKUP_MEMBER_NOTICE_TEXT)
                val cta = stringResource(R.string.FORGOT_PASSWORD_LOOKUP_MEMBER_LINK_TITLE)
                val annotatedText = buildAnnotatedString {
                    append(message)
                    append(" ")
                    withLink(
                            LinkAnnotation.Clickable(
                                    "lookup", TextLinkStyles(
                                    SpanStyle(textDecoration = TextDecoration.Underline, color = BonvoyTheme.colors.defaultText)
                            )
                            ) {
                                onLookUpMemberNumberClicked()
                            }) {
                        append(cta)
                    }
                }
                Column(
                        Modifier.padding(
                                horizontal = BonvoyTheme.generalDimens.space_xlarge,
                                vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                        )
                                .padding(bottom = BonvoyTheme.generalDimens.space_xlarge)
                ) {
                    Text(
                            annotatedText, Text.Type.BODY, Text.Size.SMALL,
                            colorType = Text.ColorType.ALTERNATE
                    )
                }
            }
        }
    }
}