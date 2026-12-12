package com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.EditPersonalInformationViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.EditPersonalInformationViewModel.Companion.COUNTRY_CODE_OF_CHINA
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view_model.EditPersonalInformationViewState
import java.util.Locale

@Composable
fun EditPersonalInformationView(viewModel: EditPersonalInformationViewModel) {

    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    EditPersonalInformationViewContent(
            state = state,
            onAddressLine1Changed = viewModel.onAddressLine1Changed,
            onAddressLine2Changed = viewModel.onAddressLine2Changed,
            onCityChanged = viewModel.onCityChanged,
            onStateDropdownClicked = { titleId ->
                viewModel.onStateDropdownClicked(
                        titleId
                )
            },
            onStateChanged = viewModel.onStateChanged,
            onCountryDropdownClicked = { titleId ->
                viewModel.onCountryDropdownClicked(
                        false, titleId
                )
            },
            onZipCodeChanged = viewModel.onZipCodeChanged,
            onEmailChanged = viewModel.onEmailChanged,
            onReEnterEmailChanged = viewModel.onReEnterEmailChanged,
            onMobilePhoneCountryDropdownClicked = { titleId ->
                viewModel.onCountryDropdownClicked(
                        true, titleId
                )
            },
            onMobilePhoneChanged = viewModel.onPhoneNumberChanged,
            onHomePhoneCountryDropdownClicked = { titleId ->
                viewModel.onCountryDropdownClicked(
                        true, titleId
                )
            },
            onHomePhoneChanged = viewModel.onHomePhoneNumberChanged,
            onBusinessPhoneCountryDropdownClicked = { titleId ->
                viewModel.onCountryDropdownClicked(
                        true, titleId
                )
            },
            onBusinessPhoneChanged = viewModel.onBusinessPhoneNumberChanged,
            onDateOfBirthClicked = { viewModel.onDateOfBirthClicked() },
            onWeddingAnniversaryClicked = { viewModel.onDateOfWeddingClicked() },
            genderArray = viewModel.genderArray,
            selectedGenderIndex = viewModel.selectedGenderPosition.value ?: 0,
            onGenderIndexSelected = { index ->
                viewModel.selectedGenderPosition.value = index
                viewModel.selectedGenderPosition.postValue(index)
            },
            onBackClicked = { viewModel.onBackClicked() },
            onHelpCenterClicked = { viewModel.onVisitHelpCenterClicked() },
            onCancelDeleteClicked = viewModel::openCancelAndDelete,
            onSaveClicked = { viewModel.onSaveClicked() },
            onDialPhoneNumber = { viewModel.onDialPhoneNumber(it) }
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
fun EditPersonalInformationViewContent(
        state: EditPersonalInformationViewState,
        onAddressLine1Changed: (String) -> Unit,
        onAddressLine2Changed: (String) -> Unit,
        onCityChanged: (String) -> Unit,
        onStateDropdownClicked: (Int) -> Unit,
        onStateChanged: (String) -> Unit,
        onCountryDropdownClicked: (Int) -> Unit,
        onZipCodeChanged: (String) -> Unit,
        onEmailChanged: (String) -> Unit,
        onReEnterEmailChanged: (String) -> Unit,
        onMobilePhoneCountryDropdownClicked: (Int) -> Unit,
        onMobilePhoneChanged: (String) -> Unit,
        onHomePhoneCountryDropdownClicked: (Int) -> Unit,
        onHomePhoneChanged: (String) -> Unit,
        onBusinessPhoneCountryDropdownClicked: (Int) -> Unit,
        onBusinessPhoneChanged: (String) -> Unit,
        onDateOfBirthClicked: () -> Unit,
        onWeddingAnniversaryClicked: () -> Unit,
        genderArray: ArrayList<String>,
        selectedGenderIndex: Int,
        onGenderIndexSelected: (Int) -> Unit,
        onBackClicked: () -> Unit,
        onHelpCenterClicked: () -> Unit,
        onCancelDeleteClicked: () -> Unit,
        onSaveClicked: () -> Unit,
        onDialPhoneNumber: (String) -> Unit
) {
    val context = LocalContext.current
    var genderIndex by remember { mutableIntStateOf(selectedGenderIndex) }

    LaunchedEffect(selectedGenderIndex) {
        genderIndex = selectedGenderIndex
    }

    ConstraintLayout(
        Modifier
            .fillMaxSize()
            .imePadding(),
    ) {
        val (infoRef, ctaRef) = createRefs()
        Box(Modifier.constrainAs(infoRef) {
            start.linkTo(parent.start)
            top.linkTo(parent.top)
            bottom.linkTo(ctaRef.top)
            height = Dimension.fillToConstraints
        }) {
            CollapsibleHeaderLayout(
                    title = context.getString(R.string.EDIT_PROFILE_TITLE),
                    onLeftIconClicked = onBackClicked
            ) {
                Column(
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .background(colors.baseBackground)
                            .testTag("pageScroll")
                ) {
                    Column(
                        Modifier
                            .fillMaxSize()
                            .background(colors.contentBackground)
                            .padding(
                                start = generalDimens.space_xlarge,
                                end = generalDimens.space_xlarge,
                                bottom = generalDimens.space_xlarge
                            ),
                    ) {
                        // MAIN PERSONAL INFO HERE
                        Text(
                                modifier = Modifier.padding(top = generalDimens.space_large),
                                text = context.getString(
                                        R.string.EDIT_PROFILE_NOTICE_PART_ONE_LABEL_TEXT
                                ),
                                type = Text.Type.BODY, textSize = Text.Size.SMALL,
                                colorType = Text.ColorType.ALTERNATE
                        )
                        val decoHeader = buildAnnotatedString {
                            val start =
                                    state.headerNoticeText.indexOf(
                                            state.customerCarePhoneNumberText
                                    )
                            val end = start + state.customerCarePhoneNumberText.length
                            append(state.headerNoticeText)
                            if (start != -1) {
                                addStyle(
                                        style = SpanStyle(
                                                color = colors.defaultText,
                                                textDecoration = TextDecoration.Underline
                                        ), start, end
                                )
                            }
                        }
                        Text(
                                modifier = Modifier
                                    .padding(top = generalDimens.space_small)
                                    .clickable(
                                        enabled = decoHeader.indexOf(
                                            state.customerCarePhoneNumberText
                                        ) != -1
                                    ) {
                                        onDialPhoneNumber(state.customerCarePhoneNumberText)
                                    }
                                    .testTag("customerCarePhoneNumber"),
                                text = decoHeader, type = Text.Type.BODY,
                                textSize = Text.Size.SMALL, colorType = Text.ColorType.ALTERNATE
                        )
                        Text(
                                modifier = Modifier.padding(top = generalDimens.space_xlarge),
                                text = context.getString(R.string.EDIT_PROFILE_NAME_TITLE),
                                type = Text.Type.BODY, textSize = Text.Size.SMALL,
                                colorType = Text.ColorType.ALTERNATE
                        )
                        state.userName?.let {
                            Text(
                                    modifier = Modifier
                                        .padding(top = generalDimens.space_small)
                                        .testTag("memberName"),
                                    text = state.userName, type = Text.Type.BODY,
                                    textSize = Text.Size.LARGE
                            )
                        }
                        TextField(
                                modifier = Modifier
                                    .padding(top = generalDimens.space_xlarge)
                                    .testTag("address1"),
                                type = TextField.Type.CLEAR, text = state.streetAddressLine1,
                                onValueChange = onAddressLine1Changed,
                                hint = context.getString(R.string.EDIT_PROFILE_ADDRESS_TITLE)
                        )
                        TextField(
                                modifier = Modifier
                                    .padding(top = generalDimens.space_large)
                                    .testTag("address2"),
                                type = TextField.Type.CLEAR, text = state.streetAddressLine2,
                                onValueChange = onAddressLine2Changed,
                                hint = context.getString(R.string.EDIT_PROFILE_ADDRESS2_TITLE)
                        )
                        TextField(
                                modifier = Modifier
                                    .padding(top = generalDimens.space_large)
                                    .testTag("cityField"),
                                type = TextField.Type.CLEAR,
                                text = state.city ?: "",
                                error = state.cityErrorMsg?.let { context.getString(it) },
                                onValueChange = onCityChanged,
                                hint = context.getString(R.string.EDIT_PROFILE_CITY_TITLE)
                        )
                        TextField(
                                modifier = Modifier
                                    .padding(top = 20.dp, bottom = 8.dp)
                                    .testTag("countryDropDown"),
                                type = TextField.Type.DROPDOWN, text = state.country ?: "",
                                onValueChange = {},
                                hint = context.getString(R.string.JOIN_NOW_COUNTRY_TITLE),
                                onDropdownIconSelected = {
                                    onCountryDropdownClicked(
                                            R.string.JOIN_NOW_COUNTRY_TITLE
                                    )
                                },
                                onDropdownItemSelected = { index, value -> }
                        )
                        if (state.stateList.isNotEmpty()) {
                            TextField(
                                    modifier = Modifier
                                        .padding(top = 20.dp, bottom = 8.dp)
                                        .testTag("stateDropDown"),
                                    type = TextField.Type.DROPDOWN, text = state.stateName ?: "",
                                    error = state.stateErrorMsg?.let { context.getString(it) },
                                    onValueChange = onStateChanged,
                                    hint = context.getString(R.string.EDIT_PROFILE_STATE_TITLE),
                                    dropdownItems = null,
                                    onDropdownIconSelected = {
                                        onStateDropdownClicked(
                                                R.string.EDIT_PROFILE_STATE_TITLE
                                        )
                                    },
                                    onDropdownItemSelected = { index, value ->
                                        onStateChanged(
                                                value
                                        )
                                    }
                            )
                        } else {
                            TextField(
                                modifier = Modifier
                                    .padding(
                                        top = generalDimens.space_large,
                                        bottom = generalDimens.space_medium
                                    ),
                                type = TextField.Type.CLEAR,
                                text = state.stateCode ?: "",
                                error = state.stateErrorMsg?.let { context.getString(it) },
                                onValueChange = onStateChanged,
                                hint = context.getString(R.string.EDIT_PROFILE_STATE_TITLE),
                            )
                        }
                        TextField(
                                modifier = Modifier
                                    .padding(top = generalDimens.space_demi_xlarge)
                                    .testTag("zipCodeField"),
                                type = TextField.Type.CLEAR, text = state.zipCode,
                                error = state.zipCodeErrorMsg?.let { context.getString(it) },
                                onValueChange = onZipCodeChanged,
                                hint = context.getString(R.string.EDIT_GUEST_INFO_ZIPCODE_TITLE)
                        )
                        TextField(
                                modifier = Modifier
                                    .padding(top = generalDimens.space_demi_xlarge)
                                    .testTag("emailField"),
                                type = TextField.Type.CLEAR, text = state.userEmail,
                                error = state.userEmailErrorMsg?.let { context.getString(it) },
                                onValueChange = onEmailChanged,
                                hint = context.getString(R.string.EDIT_PROFILE_EMAIL_TITLE)
                        )
                        TextField(
                                modifier = Modifier
                                    .padding(top = generalDimens.space_demi_xlarge)
                                    .testTag("reEnterEmailField"),
                                type = TextField.Type.CLEAR, text = state.userReEnterEmail,
                                error = state.userReEnterEmailErrorMsg?.let {
                                    context.getString(
                                            it
                                    )
                                },
                                onValueChange = onReEnterEmailChanged,
                                hint = context.getString(R.string.EDIT_PROFILE_CONFIRM_EMAIL_TITLE)
                        )
                        Text(
                                modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
                                text = state.userPhoneHint.orEmpty(),
                                type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE
                        )
                        PhoneNumberRow(
                                countryCode = state.countryCodeSelectedText,
                                onCountryCodeClick = {
                                    onMobilePhoneCountryDropdownClicked(
                                        if (state.countryCode == COUNTRY_CODE_OF_CHINA) {
                                            R.string.EDIT_PROFILE_MOBILE_PHONE_TITLE
                                        } else {
                                            R.string.JOIN_NOW_PHONENUMBER_TITLE
                                        }
                                    )
                                },
                                countryCodeTestTag = "mobilePhoneDropDown",
                        ) { phoneModifier ->
                            FormattedPhoneEditText(
                                    phone = state.userPhoneNumber ?: "",
                                    error = state.userPhoneErrorMessage,
                                    onChange = onMobilePhoneChanged,
                                    modifier = phoneModifier,
                            )
                        }
                        Text(
                                modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
                                text = context.getString(
                                        R.string.EDIT_PROFILE_HOME_PHONE_TITLE_OPTIONAL
                                ),
                                type = Text.Type.BODY, textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE
                        )
                        PhoneNumberRow(
                            countryCode = state.homeCountryCodeSelectedText,
                            onCountryCodeClick = {
                                onHomePhoneCountryDropdownClicked(
                                    R.string.EDIT_PROFILE_HOME_PHONE_TITLE_OPTIONAL
                                )
                            },
                            countryCodeTestTag = "homePhoneDropDown",
                        ) { phoneModifier ->
                            FormattedPhoneEditText(
                                phone = state.userHomePhoneNumber ?: "",
                                onChange = onHomePhoneChanged,
                                modifier = phoneModifier,
                            )
                        }
                        Text(
                                modifier = Modifier.padding(top = generalDimens.space_medium),
                                text = context.getString(
                                        R.string.EDIT_PROFILE_BUSINESS_PHONE_TITLE_OPTIONAL
                                ),
                                type = Text.Type.BODY, textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE
                        )
                        PhoneNumberRow(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = generalDimens.space_medium),
                            countryCode = state.businessCountryCodeSelectedText,
                            onCountryCodeClick = {
                                onBusinessPhoneCountryDropdownClicked(
                                    R.string.EDIT_PROFILE_BUSINESS_PHONE_TITLE_OPTIONAL
                                )
                            },
                            countryCodeTestTag = "businessPhoneDropDown",
                        ) { phoneModifier ->
                            FormattedPhoneEditText(
                                phone = state.userBusinessPhoneNumber ?: "",
                                onChange = onBusinessPhoneChanged,
                                modifier = phoneModifier,
                            )
                        }
                        Text(
                                modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
                                text = context.getString(R.string.EDIT_PROFILE_BIRTH_DATE_TITLE),
                                type = Text.Type.LABEL,
                                textSize = Text.Size.X_SMALL
                        )
                        Text(
                                modifier = Modifier
                                    .padding(top = generalDimens.space_demi_xlarge)
                                    .clickable(enabled = state.isBirthdayEditable) {
                                        onDateOfBirthClicked.invoke()
                                    }
                                    .testTag("dateOfBirthField"),
                                text = if (!state.dateOfBirth.isNullOrBlank()) {
                                    state.dateOfBirth
                                } else {
                                    context.getString(
                                            R.string.EDIT_PROFILE_BIRTH_DATE_PLACEHOLDER
                                    )
                                },
                                colorType = if (!state.dateOfBirth.isNullOrBlank()) {
                                    Text.ColorType.DEFAULT
                                } else {
                                    Text.ColorType.ALTERNATE
                                },
                                type = Text.Type.BODY,
                                textSize = Text.Size.MEDIUM
                        )
                        TextField(
                                modifier = Modifier
                                    .padding(top = generalDimens.space_demi_xlarge)
                                    .testTag("weddingDateDropDown"),
                                type = TextField.Type.DROPDOWN, text = state.weddingDate ?: "",
                                onValueChange = {},
                                hint = context.getString(
                                        R.string.EDIT_PROFILE_WEDDING_ANNIVERSARY_TITLE
                                ),
                                onDropdownIconSelected = onWeddingAnniversaryClicked
                        )
                        Text(
                                modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
                                text = context.getString(R.string.EDIT_PROFILE_GENDER_TITLE),
                                type = Text.Type.LABEL,
                                textSize = Text.Size.X_SMALL
                        )
                        TextField(
                                modifier = Modifier.testTag("genderDropDown"),
                                type = TextField.Type.DROPDOWN, text = genderArray.get(genderIndex),
                                onValueChange = { },
                                dropdownItems = genderArray,
                                onDropdownIconSelected = { },
                                onDropdownItemSelected = { index, value ->
                                    onGenderIndexSelected(index)
                                    genderIndex = index
                                }
                        )
                    }
                    Column(
                            Modifier.padding(
                                    start = generalDimens.space_xlarge,
                                    end = generalDimens.space_xlarge,
                                    top = generalDimens.space_demi_xlarge,
                                    bottom = generalDimens.space_xlarge
                            )
                    ) {
                        Text(
                                text = context.getString(R.string.ADDITIONAL_SUPPORT_TITLE)
                                        .uppercase(),
                                type = Text.Type.OVERLINE, textSize = Text.Size.MEDIUM
                        )
                        ListLink(
                                type = ListLink.Type.LARGE,
                                header1 = context.getString(
                                        state.helpCenterTitle ?: R.string.VISIT_HELP_CENTER_TEXT
                                ),
                                horizontalDivider = true,
                                endImage = {
                                    Image(
                                            painterResource(
                                                    state.helpCenterEndImageIcon
                                                            ?: R.drawable.ic_call_10
                                            ), null,
                                            colorFilter = ColorFilter.tint(
                                                    BonvoyTheme.colors.iconDefault
                                            )
                                    )
                                },
                                onClick = onHelpCenterClicked
                        )
                        ListLink(
                                modifier = Modifier.padding(top = generalDimens.space_large),
                                type = ListLink.Type.LARGE,
                                header1 = context.getString(
                                        state.cancelAndDeleteTitle
                                                ?: R.string.CANCEL_DELETE_ACCOUNT_TITLE
                                ),
                                horizontalDivider = true,
                                onClick = onCancelDeleteClicked
                        )
                    }
                }
            }
        }
        Column(
                modifier = Modifier
                    .background(colors.contentBackground)
                    .constrainAs(ctaRef) {
                        start.linkTo(parent.start)
                        top.linkTo(infoRef.bottom)
                        bottom.linkTo(parent.bottom)
                    }
                    .semantics { testTagsAsResourceId = true }
        ) {
            HorizontalDivider(thickness = generalDimens.border_width_thin, color = colors.divider)
            PrimaryButton(
                    modifier = Modifier
                        .padding(
                            horizontal = generalDimens.space_xlarge,
                            vertical = generalDimens.space_large
                        )
                        .testTag("saveButton"),
                    label = stringResource(R.string.EDIT_PROFILE_SAVE_BUTTON_TITLE),
                    isLoading = state.isSaveButtonLoading,
                    onClick = onSaveClicked
            )
        }
    }
}

@Composable
internal fun FormattedPhoneEditText(
    phone: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    error: String? = null,
) {
    val countryIso = remember {
        Locale.getDefault().country.ifEmpty { Locale.US.country }
    }
    PhoneNumberTextField(
        phone = phone,
        countryIso = countryIso,
        onPhoneChanged = onChange,
        modifier = modifier,
        error = error,
        testTag = "formattedPhoneField",
    )
}

@Preview(heightDp = 2000)
@Composable
fun EditPersonalInformationViewPreview() {
    BonvoyTheme {
        EditPersonalInformationViewContent(
                EditPersonalInformationViewState(
                        headerNoticeText = "To change your first or last name, please call us at xxx",
                        userName = "John Suarez",
                        cityErrorMsg = null,
                        stateList = listOf("California", "Alabama")
                ), {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {}, {},
                arrayListOf("Prefer not to disclose", "Male", "Female"), 0, {}, {}, {}, {}, {}, {})
    }
}