package com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerColors
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.TextFieldColors
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.composables.TextField
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.LocaleUtils
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FindReservationDialogState
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FindReservationDialogViewModel
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FocusRequestElement.CONFIRMATION_NUMBER_INPUT
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FocusRequestElement.FIRST_NAME_INPUT
import com.marriott.mrt.v10.features.trips.sub_features.find_reservation.view_model.FocusRequestElement.LAST_NAME_INPUT
import java.util.Calendar
import java.util.Date
import java.util.TimeZone

@Composable
fun FindReservationView(viewModel: FindReservationDialogViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    FindReservationViewContent(
            state, viewModel::onBackClicked, viewModel::onFirstNameChanged,
            viewModel::onLastNameChanged, viewModel::onConfirmationNumberChanged,
            viewModel::onConfirmationNumberInfoClicked, viewModel::setReservationDateSelection,
            viewModel::onContinueClicked, viewModel::clearFocusRequest
    )
}

@Composable
fun FindReservationViewContent(
        state: FindReservationDialogState, onUpClicked: () -> Unit,
        onFirstNameChanged: (String) -> Unit,
        onLastNameChanged: (String) -> Unit,
        onConfirmationNumberChanged: (String) -> Unit,
        onConfirmationNumberInfoClicked: () -> Unit,
        onCheckInDateSelected: (Long) -> Unit,
        onContinueClicked: () -> Unit,
        clearFocusRequest: () -> Unit
) {
    val context = LocalContext.current
    val firstNameFocusRequester = remember { FocusRequester() }
    val lastNameFocusRequester = remember { FocusRequester() }
    val confirmationNumberFocusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current
    var showDatePicker by remember { mutableStateOf(false) }
    var selectedDate by remember {
        mutableLongStateOf(
                DateUtils.getTodayCalendar().let {
                    it.timeZone = TimeZone.getTimeZone("UTC")
                    it.timeInMillis
                })
    }

    LaunchedEffect(state.focusRequestedFor) {
        when (state.focusRequestedFor) {
            FIRST_NAME_INPUT -> firstNameFocusRequester.requestFocus()
            LAST_NAME_INPUT -> lastNameFocusRequester.requestFocus()
            CONFIRMATION_NUMBER_INPUT -> confirmationNumberFocusRequester.requestFocus()
            null -> Unit
        }
        state.focusRequestedFor?.let {
            clearFocusRequest()
            keyboard?.show()
        }
    }

    CollapsibleHeaderLayout(
            stringResource(R.string.RESERVATION_SEARCH_VIEW_CONTROLLER_TITLE),
            onLeftIconClicked = onUpClicked
    ) {
        Column(
                Modifier
                        .fillMaxSize()
        ) {
            Column(
                    Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
            ) {
                Text(
                        R.string.RESERVATION_SEARCH_EXPLANATION, Text.Type.BODY, Text.Size.X_SMALL,
                        Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_small)
                                .testTag("pageDescription")
                )
                Row(
                        Modifier
                                .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                                .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(
                                BonvoyTheme.generalDimens.space_medium
                        )
                ) {
                    if (LocaleUtils.isMainlandChinaLocale()) {
                        NameTextField(
                                state.lastName, state.lastNameErrorMsg,
                                R.string.EDIT_GUEST_INFO_LAST_NAME_TITLE, onLastNameChanged,
                                Modifier.focusRequester(lastNameFocusRequester)
                                        .testTag("lastNameField")
                        )
                        NameTextField(
                                state.firstName, state.firstNameErrorMsg,
                                R.string.EDIT_GUEST_INFO_FIRST_NAME_TITLE, onFirstNameChanged,
                                Modifier.focusRequester(firstNameFocusRequester)
                                        .testTag("firstNameField")
                        )
                    } else {
                        NameTextField(
                                state.firstName, state.firstNameErrorMsg,
                                R.string.EDIT_GUEST_INFO_FIRST_NAME_TITLE, onFirstNameChanged,
                                Modifier.focusRequester(firstNameFocusRequester)
                                        .testTag("firstNameField")
                        )
                        NameTextField(
                                state.lastName, state.lastNameErrorMsg,
                                R.string.EDIT_GUEST_INFO_LAST_NAME_TITLE, onLastNameChanged,
                                Modifier.focusRequester(lastNameFocusRequester)
                                        .testTag("lastNameField")
                        )
                    }
                }
                TextField(
                        state.confirmationNumber ?: "", {
                    onConfirmationNumberChanged(
                            it.filter { it.isDigit() || !state.confirmationNumberDigitsOnly }.take(
                                    context.resources.getInteger(
                                            R.integer.confirmation_number_max_length
                                    )
                            )
                    )
                },
                        hint = stringResource(
                                R.string.RESERVATION_DETAILS_MARRIOTT_CONFIRMATION_NUMBER_LABEL
                        ),
                        error = state.confirmationNumberErrorMsg?.let { stringResource(it) },
                        hideErrorIcon = true,
                        modifier = Modifier
                                .focusRequester(confirmationNumberFocusRequester)
                                .padding(top = BonvoyTheme.generalDimens.space_xlarge)
                                .fillMaxWidth()
                                .testTag("confirmationNumberField"),
                        inputType = if (state.confirmationNumberDigitsOnly) {
                            TextField.InputType.NUMBER
                        } else {
                            TextField.InputType.TEXT_CAP_WORDS
                        },
                        trailingIcon = {
                            Image(
                                    painterResource(R.drawable.ic_info_10),
                                    stringResource(
                                            R.string.WHERES_MY_CONFIRMATION_NUMBER_TEXT_TOOL_TIP_BUTTON
                                    ),
                                    colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault),
                                    modifier = Modifier.clickable { onConfirmationNumberInfoClicked() }
                                            .testTag("infoIcon")
                            )
                        }
                )
                TextField(
                        state.checkInDisplayedDateText ?: "", {},
                        hint = stringResource(R.string.CHECK_IN_DATE_TITLE),
                        trailingIcon = {
                            Image(
                                    painterResource(R.drawable.ic_arrow_right_10),
                                    stringResource(R.string.CHECK_IN_DATE_TITLE),
                                    colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAction)
                            )
                        },
                        enabled = false,
                        modifier = Modifier
                                .padding(top = BonvoyTheme.generalDimens.space_xlarge)
                                .fillMaxWidth()
                                .clickable { showDatePicker = true }
                                .testTag("checkInDateField")
                )
            }
            Column(Modifier.fillMaxWidth()) {
                Divider()
                PrimaryButton(
                        Modifier.padding(
                                vertical = BonvoyTheme.generalDimens.space_large,
                                horizontal = BonvoyTheme.generalDimens.space_xlarge
                        ).testTag("continueButton"),
                        label = stringResource(R.string.CONTINUE_BUTTON_TITLE),
                        onClick = onContinueClicked
                )
            }

        }
    }
    if (showDatePicker) {
        DatePicker(selectedDate, { showDatePicker = false }, {
            selectedDate = it
            onCheckInDateSelected(it)
        })
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DatePicker(startingDate: Long, onDismiss: () -> Unit, onDateSelected: (Long) -> Unit) {
    val today = remember {
        DateUtils.getTodayCalendar().apply {
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }
    val maxDate = remember {
        DateUtils.getTodayCalendar().apply {
            roll(Calendar.YEAR, 1)
        }
    }
    val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = startingDate, selectableDates = object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
            return utcTimeMillis <= maxDate.timeInMillis && utcTimeMillis >= today.timeInMillis
        }

        override fun isSelectableYear(year: Int): Boolean {
            return year <= maxDate.weekYear && year >= today.weekYear
        }
    })
    val colors = DatePickerColors(
            BonvoyTheme.colors.contentBackground,
            BonvoyTheme.colors.alternateText,
            BonvoyTheme.colors.actionBackground,
            StaticBonvoyColors.neutral_40,
            BonvoyTheme.colors.actionBackground,
            BonvoyTheme.colors.alternateText,
            BonvoyTheme.colors.defaultText,
            BonvoyTheme.colors.alternateText,
            BonvoyTheme.colors.defaultText,
            BonvoyTheme.colors.defaultTextInverse,
            BonvoyTheme.colors.defaultTextInverse,
            BonvoyTheme.colors.actionBackground,
            BonvoyTheme.colors.actionBackground,
            BonvoyTheme.colors.defaultText,
            BonvoyTheme.colors.alternateText,
            BonvoyTheme.colors.contentBackground,
            BonvoyTheme.colors.defaultTextInverse,
            BonvoyTheme.colors.actionBackground,
            BonvoyTheme.colors.actionBackground,
            BonvoyTheme.colors.defaultText,
            BonvoyTheme.colors.actionBorder,
            BonvoyTheme.colors.actionBackground,
            BonvoyTheme.colors.defaultTextInverse,
            BonvoyTheme.colors.divider,
            TextFieldColors(
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.errorText,
                    BonvoyTheme.colors.contentBackground,
                    BonvoyTheme.colors.contentBackground,
                    BonvoyTheme.colors.contentBackground,
                    BonvoyTheme.colors.contentBackground,
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.iconAction,
                    TextSelectionColors(
                            BonvoyTheme.colors.iconAction, BonvoyTheme.colors.iconAlt
                    ),
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.errorText,
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.iconAction,
                    BonvoyTheme.colors.errorText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.errorText,
                    BonvoyTheme.colors.alternateText,
                    BonvoyTheme.colors.alternateText,
                    BonvoyTheme.colors.alternateText,
                    BonvoyTheme.colors.errorText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.errorText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.errorText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.defaultText,
                    BonvoyTheme.colors.errorText
            )
    )

    DatePickerDialog(
            onDismissRequest = { onDismiss() },
            confirmButton = {
                TextButton(
                        label = stringResource(R.string.OKAY_BUTTON_TITLE),
                        padding = PaddingValues(bottom = 12.dp)
                ) {
                    datePickerState.selectedDateMillis?.let {
                        onDateSelected(it)
                    }
                    onDismiss()
                }
            },
            dismissButton = {
                TextButton(label = stringResource(R.string.CANCEL_BUTTON_TITLE),
                           padding = PaddingValues(bottom = 12.dp)) {
                    onDismiss()
                }
            },
            colors = colors,
            shape = RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_m)
    ) {
        DatePicker(
                datePickerState, Modifier.verticalScroll(rememberScrollState()),
                colors = colors
        )
    }
}

@Composable
private fun RowScope.NameTextField(
        name: String?, @StringRes nameErrorMsg: Int?, @StringRes hint: Int,
        onNameChanged: (String) -> Unit, modifier: Modifier
) {
    TextField(
            name ?: "", onNameChanged,
            hint = stringResource(hint),
            error = nameErrorMsg?.let { stringResource(it) },
            modifier = modifier.weight(1f),
            inputType = TextField.InputType.TEXT_PERSON_NAME
    )
}

@Preview
@Composable
private fun DatePickerPreview() {
    BonvoyTheme {
        DatePicker(Date().time, {}) {}
    }
}

@Preview
@Composable
private fun FindReservationViewContentPreview() {
    BonvoyTheme {
        FindReservationViewContent(FindReservationDialogState(), {}, {}, {}, {}, {}, {}, {}, {})
    }
}