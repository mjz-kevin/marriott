package com.marriott.mrt.v10.features.booking.sub_features.guest_info.view

import android.text.InputType
import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.isImeVisible
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.MenuTextField
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model.GuestInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model.GuestInfoIntentLambda
import com.marriott.mrt.v10.features.booking.sub_features.guest_info.view_model.GuestInfoState
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view.PhoneNumberRow
import com.marriott.mrt.v10.features.loyalty.sub_features.edit_personal_info.view.PhoneNumberTextField
import java.util.Locale
import com.marriott.mrt.bonvoy_components.R as BonvoyR

internal class GuestInfoUi : BaseComposeUI<GuestInfoState, GuestInfoIntent>() {

    @Composable
    override fun BuildUI(
        state: GuestInfoState,
        processIntent: (GuestInfoIntent) -> Unit,
    ) {
        GuestInfoScreen(state = state, processIntent = processIntent)
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
private fun GuestInfoScreen(
    state: GuestInfoState,
    processIntent: GuestInfoIntentLambda,
) {
    val scrollState = rememberScrollState()
    val isImeVisible = WindowInsets.isImeVisible
    val focusRequesters = rememberGuestInfoFocusRequesters()

    LaunchedEffect(state.requestAccessibilityErrorFocus) {
        if (state.requestAccessibilityErrorFocus == 0L) return@LaunchedEffect
        focusRequesters.firstErrorRequester(state)?.requestFocus()
    }

    val guestInfoColors = colors.copy(
        textFieldUnderline = colors.textField,
        textFieldUnderlineFocused = colors.actionBackground,
    )

    CompositionLocalProvider(LocalBonvoyColors provides guestInfoColors) {
        GuestInfoScreenContent(
            state = state,
            processIntent = processIntent,
            scrollState = scrollState,
            isImeVisible = isImeVisible,
            focusRequesters = focusRequesters,
        )
    }
}

@OptIn(ExperimentalComposeUiApi::class, ExperimentalLayoutApi::class)
@Composable
private fun GuestInfoScreenContent(
    state: GuestInfoState,
    processIntent: GuestInfoIntentLambda,
    scrollState: ScrollState,
    isImeVisible: Boolean,
    focusRequesters: GuestInfoFocusRequesters,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.contentBackground)
            .imePadding(),
    ) {
        Box(modifier = Modifier.weight(1f)) {
            val title = stringResource(R.string.EDIT_GUEST_INFO_TITLE)
            CollapsibleHeaderLayout(
                expandedContent = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 32.dp, end = 32.dp),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Text(
                            text = title,
                            type = Text.Type.TITLE,
                            textSize = Text.Size.SMALL,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("pageTitle"),
                        )
                    }
                },
                collapsedContent = {
                    Text(
                        text = title,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.MEDIUM,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(vertical = 24.dp),
                    )
                },
                leftAction = {
                    Icon(
                        painter = painterResource(BonvoyR.drawable.ic_arrow_back),
                        contentDescription = stringResource(BonvoyR.string.BACK_ADA),
                        tint = colors.iconAction,
                        modifier = Modifier
                            .clickable { processIntent(GuestInfoIntent.OnBackClicked) }
                            .testTag("backButton"),
                    )
                },
            ) {
                GuestInfoScrollContent(
                    state = state,
                    processIntent = processIntent,
                    scrollState = scrollState,
                    isImeVisible = isImeVisible,
                    focusRequesters = focusRequesters,
                )
            }
        }
        if (!isImeVisible) {
            HorizontalDivider(modifier = Modifier.padding(bottom = generalDimens.space_large))
            GuestInfoSaveButton(
                state = state,
                processIntent = processIntent,
                modifier = Modifier
                    .padding(horizontal = generalDimens.space_xlarge)
                    .padding(bottom = generalDimens.space_demi_xlarge)
                    .testTag("guest_info_page_done_button"),
            )
        }
    }
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun GuestInfoScrollContent(
    state: GuestInfoState,
    processIntent: GuestInfoIntentLambda,
    scrollState: ScrollState,
    isImeVisible: Boolean,
    focusRequesters: GuestInfoFocusRequesters,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .semantics { testTagsAsResourceId = true }
            .testTag("anchor_view")
            .background(colors.contentBackground)
            .padding(horizontal = generalDimens.space_xlarge),
    ) {
        GuestInfoMemberHeaderSection(state = state)
        GuestInfoEmailField(
            state = state,
            processIntent = processIntent,
            emailFocusRequester = focusRequesters.email,
        )
        GuestInfoNameFields(
            state = state,
            processIntent = processIntent,
            firstNameFocusRequester = focusRequesters.firstName,
            lastNameFocusRequester = focusRequesters.lastName,
        )
        GuestInfoContactSection(
            state = state,
            processIntent = processIntent,
            focusRequesters = focusRequesters,
        )
        GuestInfoAddressSection(
            state = state,
            processIntent = processIntent,
            focusRequesters = focusRequesters,
        )
        GuestInfoMemberFooterSection(
            state = state,
            processIntent = processIntent,
            addressTypeFocusRequester = focusRequesters.addressType,
        )
        when {
            isImeVisible -> {
                GuestInfoSaveButton(
                    state = state,
                    processIntent = processIntent,
                    modifier = Modifier
                        .padding(vertical = generalDimens.space_large)
                        .testTag("guest_info_page_done_button_scroll"),
                )
                Spacer(modifier = Modifier.height(generalDimens.space_large))
            }

            state.isGuest -> {
                Spacer(modifier = Modifier.height(generalDimens.space_large))
            }
        }
    }
}

@Composable
private fun GuestInfoMemberHeaderSection(state: GuestInfoState) {
    if (!state.isGuest) {
        Text(
            text = stringResource(R.string.EDIT_GUEST_INFO_UNSAVEABLE_DISCLAIMER_TITLE),
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            modifier = Modifier.padding(top = generalDimens.space_medium),
        )

        state.bonvoyNumber?.let { bonvoyNumber ->
            GuestInfoReadOnlyField(
                label = stringResource(R.string.EDIT_GUEST_INFO_REWARDS_NUMBER_TITLE),
                value = bonvoyNumber,
                modifier = Modifier.testTag("guest_info_page_reservation_number_text_view"),
            )
        }
    }
}

@Composable
private fun GuestInfoReadOnlyField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = label,
        type = Text.Type.BODY,
        textSize = Text.Size.X_SMALL,
        colorType = Text.ColorType.ALTERNATE,
        modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
    )
    Text(
        text = value,
        type = Text.Type.BODY,
        textSize = Text.Size.LARGE,
        modifier = modifier.padding(top = generalDimens.space_medium),
    )
}

@Composable
private fun GuestInfoContactSection(
    state: GuestInfoState,
    processIntent: GuestInfoIntentLambda,
    focusRequesters: GuestInfoFocusRequesters,
) {
    if (!state.isGuest && !state.isEmailRequired) {
        TextField(
            modifier = Modifier
                .padding(top = generalDimens.space_demi_xlarge)
                .focusRequester(focusRequesters.alternateEmail)
                .testTag("guest_info_page_alternate_email_edit_text"),
            type = TextField.Type.CLEAR,
            text = state.alternateEmail.orEmpty(),
            error = state.alternateEmailAddressErrorMsg?.let { stringResource(it) },
            onValueChange = { processIntent(GuestInfoIntent.OnAlternateEmailChanged(it)) },
            hint = stringResource(R.string.EDIT_GUEST_INFO_ALTERNATE_EMAIL),
            inputType = TextField.InputType.TEXT_EMAIL_ADDRESS,
            imeAction = ImeAction.Next,
        )
    }

    Column(
        modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
        verticalArrangement = Arrangement.spacedBy(-generalDimens.space_large),
    ) {
        Text(
            text = stringResource(R.string.EDIT_GUEST_INFO_PHONE_NUMBER_TITLE),
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.ALTERNATE,
        )
        PhoneNumberRow(
            countryCode = state.countryCodeSelected,
            onCountryCodeClick = {
                processIntent(GuestInfoIntent.OnCountryDropdownClicked(isRegionCodeSelect = true))
            },
            countryCodeTestTag = "guest_info_page_country_code_drop_down",
        ) { phoneModifier ->
            PhoneNumberTextField(
                phone = state.phoneNumber.orEmpty(),
                countryIso = Locale.getDefault().country.ifEmpty { Locale.US.country },
                error = state.phoneNumberErrorMsg?.let { stringResource(it) },
                onPhoneChanged = { processIntent(GuestInfoIntent.OnPhoneNumberChanged(it)) },
                modifier = phoneModifier
                    .focusRequester(focusRequesters.phone),
                testTag = "guest_info_page_mobile_edit_text",
            )
        }
    }

    Column(
        modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
        verticalArrangement = Arrangement.spacedBy(-generalDimens.space_large),
    ) {
        Text(
            text = stringResource(R.string.JOIN_NOW_COUNTRY_TITLE),
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.ALTERNATE,
        )
        TextField(
            modifier = Modifier
                .focusRequester(focusRequesters.country)
                .testTag("guest_info_page_country_drop_down"),
            type = TextField.Type.DROPDOWN,
            text = state.country.orEmpty(),
            error = state.countryNameSelectionErrorMsg?.let { stringResource(it) },
            onValueChange = {},
            onDropdownIconSelected = {
                processIntent(GuestInfoIntent.OnCountryDropdownClicked(isRegionCodeSelect = false))
            },
        )
    }
}

@Composable
private fun GuestInfoAddressSection(
    state: GuestInfoState,
    processIntent: GuestInfoIntentLambda,
    focusRequesters: GuestInfoFocusRequesters,
) {
    TextField(
        modifier = Modifier
            .padding(top = generalDimens.space_demi_xlarge)
            .focusRequester(focusRequesters.addressLine1)
            .testTag("guest_info_page_street_address_edit_text"),
        type = TextField.Type.CLEAR,
        text = state.addressLine1.orEmpty(),
        error = state.addressLine1ErrorMsg?.let { stringResource(it) },
        onValueChange = { processIntent(GuestInfoIntent.OnAddressLine1Changed(it)) },
        hint = stringResource(state.addressLine1HintLabel),
        imeAction = ImeAction.Next,
    )
    TextField(
        modifier = Modifier
            .padding(top = generalDimens.space_demi_xlarge)
            .focusRequester(focusRequesters.addressLine2)
            .testTag("guest_info_page_street_address2_edit_text"),
        type = TextField.Type.CLEAR,
        text = state.addressLine2.orEmpty(),
        onValueChange = { processIntent(GuestInfoIntent.OnAddressLine2Changed(it)) },
        hint = stringResource(R.string.EDIT_GUEST_INFO_STREET_ADDRESS_LINE_TWO_OPTIONAL_TITLE),
        imeAction = ImeAction.Next,
    )
    TextField(
        modifier = Modifier
            .padding(top = generalDimens.space_demi_xlarge)
            .focusRequester(focusRequesters.city)
            .testTag("guest_info_page_city_edit_text"),
        type = TextField.Type.CLEAR,
        text = state.city.orEmpty(),
        error = state.cityErrorMsg?.let { stringResource(it) },
        onValueChange = { processIntent(GuestInfoIntent.OnCityChanged(it)) },
        hint = stringResource(state.cityHintLabel),
        imeAction = ImeAction.Next,
    )

    if (state.stateListNotEmpty) {
        Text(
            text = stringResource(R.string.EDIT_PROFILE_STATE_TITLE),
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.ALTERNATE,
            modifier = Modifier.padding(top = 20.dp, bottom = generalDimens.space_medium),
        )
        TextField(
            modifier = Modifier
                .focusRequester(focusRequesters.state)
                .testTag("guest_info_page_state_drop_down_edit_text"),
            type = TextField.Type.DROPDOWN,
            text = state.stateOrProvince.orEmpty(),
            error = state.stateOrProvinceSelectorErrorMsg?.let { stringResource(it) },
            onValueChange = {},
            dropdownItems = null,
            onDropdownIconSelected = { processIntent(GuestInfoIntent.OnStateDropdownClicked) },
        )
    } else {
        TextField(
            modifier = Modifier
                .padding(top = generalDimens.space_demi_xlarge)
                .focusRequester(focusRequesters.state)
                .testTag("guest_info_page_state_edit_text"),
            type = TextField.Type.CLEAR,
            text = state.stateOrProvince.orEmpty(),
            onValueChange = { processIntent(GuestInfoIntent.OnStateChanged(it)) },
            hint = stringResource(R.string.EDIT_PROFILE_STATE_TITLE_OPTIONAL),
            imeAction = ImeAction.Next,
        )
    }

    TextField(
        modifier = Modifier
            .padding(
                top = generalDimens.space_demi_xlarge,
                bottom = generalDimens.space_demi_xlarge,
            )
            .focusRequester(focusRequesters.zipCode)
            .testTag("guest_info_zip_code_edit_text"),
        type = TextField.Type.CLEAR,
        text = state.zipCode.orEmpty(),
        error = state.zipCodeErrorMsg?.let { stringResource(it) },
        onValueChange = { processIntent(GuestInfoIntent.OnZipCodeChanged(it)) },
        hint = stringResource(state.zipCodeHintLabel),
        inputType = state.zipCodeInputType.toTextFieldInputType(),
        imeAction = ImeAction.Done,
    )
}

@Composable
private fun GuestInfoMemberFooterSection(
    state: GuestInfoState,
    processIntent: GuestInfoIntentLambda,
    addressTypeFocusRequester: FocusRequester,
) {
    if (!state.isGuest) {
        MenuTextField(
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(addressTypeFocusRequester)
                .testTag("guest_info_page_address_type_edit_text"),
            type = MenuTextField.Type.DROPDOWN,
            text = state.addressTypes.getOrNull(state.addressTypeSelectedIndex).orEmpty(),
            onValueChange = {},
            hint = stringResource(R.string.EDIT_GUEST_INFO_ADDRESS_TYPE_TITLE),
            dropdownItems = state.addressTypes,
            onDropdownItemSelected = { index, _ ->
                processIntent(GuestInfoIntent.OnAddressTypeSelected(index))
            },
        )

        HorizontalDivider(modifier = Modifier.padding(top = generalDimens.space_demi_xlarge))

        Text(
            text = stringResource(R.string.EDIT_GUEST_INFO_PLEASE_NOTE_TITLE),
            type = Text.Type.BUTTON,
            textSize = Text.Size.LARGE,
            modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
        )
        Text(
            text = stringResource(R.string.EDIT_GUEST_INFO_NOTE_TITLE),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            modifier = Modifier.padding(
                top = generalDimens.space_medium,
                bottom = generalDimens.space_demi_xlarge,
            ),
        )
    }
}

private class GuestInfoFocusRequesters(
    val email: FocusRequester,
    val alternateEmail: FocusRequester,
    val firstName: FocusRequester,
    val lastName: FocusRequester,
    val phone: FocusRequester,
    val country: FocusRequester,
    val addressLine1: FocusRequester,
    val addressLine2: FocusRequester,
    val city: FocusRequester,
    val state: FocusRequester,
    val zipCode: FocusRequester,
    val addressType: FocusRequester,
) {
    fun firstErrorRequester(state: GuestInfoState): FocusRequester? = when {
        state.emailAddressErrorMsg != null && state.isEmailRequired -> email
        state.alternateEmailAddressErrorMsg != null -> alternateEmail
        state.firstNameErrorMsg != null && state.isFirstNameRequired -> firstName
        state.lastNameErrorMsg != null && state.isLastNameRequired -> lastName
        state.phoneNumberErrorMsg != null -> phone
        state.countryNameSelectionErrorMsg != null -> country
        state.addressLine1ErrorMsg != null -> addressLine1
        state.cityErrorMsg != null -> city
        state.stateOrProvinceSelectorErrorMsg != null -> this.state
        state.zipCodeErrorMsg != null -> zipCode
        else -> null
    }
}

@Composable
private fun rememberGuestInfoFocusRequesters(): GuestInfoFocusRequesters {
    val email = remember(::FocusRequester)
    val alternateEmail = remember(::FocusRequester)
    val firstName = remember(::FocusRequester)
    val lastName = remember(::FocusRequester)
    val phone = remember(::FocusRequester)
    val country = remember(::FocusRequester)
    val addressLine1 = remember(::FocusRequester)
    val addressLine2 = remember(::FocusRequester)
    val city = remember(::FocusRequester)
    val state = remember(::FocusRequester)
    val zipCode = remember(::FocusRequester)
    val addressType = remember(::FocusRequester)
    return remember {
        GuestInfoFocusRequesters(
            email = email,
            alternateEmail = alternateEmail,
            firstName = firstName,
            lastName = lastName,
            phone = phone,
            country = country,
            addressLine1 = addressLine1,
            addressLine2 = addressLine2,
            city = city,
            state = state,
            zipCode = zipCode,
            addressType = addressType,
        )
    }
}

@Composable
private fun GuestInfoEmailField(
    state: GuestInfoState,
    processIntent: GuestInfoIntentLambda,
    emailFocusRequester: FocusRequester,
) {
    if (state.isEmailRequired) {
        TextField(
            modifier = Modifier
                .padding(top = generalDimens.space_demi_xlarge)
                .focusRequester(emailFocusRequester)
                .testTag("guest_info_page_email_edit_text"),
            type = TextField.Type.CLEAR,
            text = state.emailAddress.orEmpty(),
            error = state.emailAddressErrorMsg?.let { stringResource(it) },
            onValueChange = { processIntent(GuestInfoIntent.OnEmailChanged(it)) },
            hint = stringResource(R.string.EDIT_GUEST_INFO_EMAIL_ADDRESS_TITLE),
            inputType = TextField.InputType.TEXT_EMAIL_ADDRESS,
            imeAction = ImeAction.Next,
        )
    } else {
        GuestInfoReadOnlyField(
            label = stringResource(R.string.EDIT_GUEST_INFO_EMAIL_ADDRESS_TITLE),
            value = state.emailAddress.orEmpty(),
            modifier = Modifier.testTag("guest_info_page_email_text_view"),
        )
    }
}

@Composable
private fun GuestInfoNameFields(
    state: GuestInfoState,
    processIntent: GuestInfoIntentLambda,
    firstNameFocusRequester: FocusRequester,
    lastNameFocusRequester: FocusRequester,
) {
    if (state.isFirstNameRequired) {
        TextField(
            modifier = Modifier
                .padding(top = generalDimens.space_demi_xlarge)
                .focusRequester(firstNameFocusRequester)
                .testTag("guest_info_page_first_name_edit_text"),
            type = TextField.Type.CLEAR,
            text = state.firstName.orEmpty(),
            error = state.firstNameErrorMsg?.let { stringResource(it) },
            onValueChange = { processIntent(GuestInfoIntent.OnFirstNameChanged(it)) },
            hint = stringResource(R.string.EDIT_GUEST_INFO_FIRST_NAME_TITLE),
            inputType = TextField.InputType.TEXT_PERSON_NAME,
            imeAction = ImeAction.Next,
        )
    } else {
        GuestInfoReadOnlyField(
            label = stringResource(R.string.EDIT_GUEST_INFO_FIRST_NAME_TITLE),
            value = state.firstName.orEmpty(),
            modifier = Modifier.testTag("guest_info_page_first_name_text_view"),
        )
    }

    if (state.isLastNameRequired) {
        TextField(
            modifier = Modifier
                .padding(top = generalDimens.space_demi_xlarge)
                .focusRequester(lastNameFocusRequester)
                .testTag("guest_info_page_last_name_edit_text"),
            type = TextField.Type.CLEAR,
            text = state.lastName.orEmpty(),
            error = state.lastNameErrorMsg?.let { stringResource(it) },
            onValueChange = { processIntent(GuestInfoIntent.OnLastNameChanged(it)) },
            hint = stringResource(R.string.EDIT_GUEST_INFO_LAST_NAME_TITLE),
            inputType = TextField.InputType.TEXT_PERSON_NAME,
            imeAction = ImeAction.Next,
        )
    } else {
        GuestInfoReadOnlyField(
            label = stringResource(R.string.EDIT_GUEST_INFO_LAST_NAME_TITLE),
            value = state.lastName.orEmpty(),
            modifier = Modifier.testTag("guest_info_page_last_name_text_view"),
        )
    }
}

@Composable
private fun GuestInfoSaveButton(
    state: GuestInfoState,
    processIntent: GuestInfoIntentLambda,
    modifier: Modifier = Modifier,
) {
    PrimaryButton(
        modifier = modifier.fillMaxWidth(),
        label = stringResource(R.string.GENERAL_SAVE_BUTTON),
        loadingText = stringResource(R.string.GENERAL_SAVING_BUTTON),
        enabled = state.areInputsValid,
        isLoading = state.isDoneButtonLoading,
        onClick = { processIntent(GuestInfoIntent.OnSaveClicked) },
    )
}

private fun Int.toTextFieldInputType(): TextField.InputType =
    if (this == InputType.TYPE_CLASS_NUMBER) {
        TextField.InputType.NUMBER
    } else {
        TextField.InputType.TEXT
    }

@MrtPreview
@Composable
private fun GuestInfoGuestPreview() {
    BonvoyTheme {
        GuestInfoScreen(
            state = GuestInfoState(
                isGuest = true,
                emailAddress = "",
                firstName = "",
                lastName = "",
            ),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun GuestInfoPhoneErrorPreview() {
    BonvoyTheme {
        GuestInfoScreen(
            state = GuestInfoState(
                isGuest = true,
                emailAddress = "guest@example.com",
                firstName = "Jane",
                lastName = "Doe",
                phoneNumber = "123",
                countryCodeSelected = "+852",
                dialingCountryCodeSelected = "CN",
                phoneNumberErrorMsg = R.string.EDIT_GUEST_INFO_PHONE_ERROR_TITLE,
                country = "Hong Kong SAR, China",
            ),
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun GuestInfoMemberPreview() {
    BonvoyTheme {
        GuestInfoScreen(
            state = GuestInfoState(
                isGuest = false,
                bonvoyNumber = "123456789",
                emailAddress = "member@example.com",
                isEmailRequired = false,
                firstName = "John",
                isFirstNameRequired = false,
                lastName = "Smith",
                isLastNameRequired = false,
                phoneNumber = "5551234567",
                countryCodeSelected = "+1",
                country = "United States",
                addressLine1 = "123 Main St",
                city = "New York",
                zipCode = "10001",
                addressTypes = listOf("Home", "Business"),
                addressTypeSelectedIndex = 0,
            ),
            processIntent = {},
        )
    }
}
