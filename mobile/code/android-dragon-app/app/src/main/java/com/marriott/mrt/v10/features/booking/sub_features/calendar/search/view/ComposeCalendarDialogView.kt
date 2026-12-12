package com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Checkbox
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SnackbarDelegate
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.BookingCalendarState
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.BookingCalendarViewModel
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view_model.CalendarPickerNestedViewModel
import com.marriott.mrt.v10.ui.common.mbop.MBOPReminderView
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.delay

/**
 * Compose conversion of BookingCalendarDialogFragment Layout
 */
@Composable
fun ComposeCalendarDialogView(
    viewModel: BookingCalendarViewModel,
    snackbarHostState: SnackbarHostState,
    delegate: SnackbarDelegate
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    ComposeCalendarDialogViewContent(
            state = state,
            pickerVM = viewModel.calendarPickerVM,
            onDismiss = viewModel::cancel,
            onFlexDateClicked = viewModel::onFlexDateClicked,
            onContinue = viewModel::continueSelected,
            snackbarHostState = snackbarHostState,
            delegate = delegate,
            onDownwardDraggableChanged = viewModel::onDialogCancellableChanged
    )
}

@SuppressWarnings("LongParameterList", "LongMethod")
@Composable
fun ComposeCalendarDialogViewContent(
        state: BookingCalendarState,
        pickerVM: CalendarPickerNestedViewModel,
        onDismiss: () -> Unit,
        onFlexDateClicked: () -> Unit,
        onContinue: () -> Unit,
        snackbarHostState: SnackbarHostState,
        delegate: SnackbarDelegate,
        onDownwardDraggableChanged: (Boolean) -> Unit
) {
    val focusRequestor = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(state.focusCta) {
        if (state.focusCta) {
            awaitFrame()
            focusManager.clearFocus(force = true)
            delay(50)
            focusRequestor.requestFocus()
        }
    }

    BottomSheet(
        title = stringResource(R.string.SEARCH_DATES_LABEL),
        showTitleDivider = false,
        onDismiss = onDismiss,
        modifier = Modifier.fillMaxHeight(0.93f)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Card(
                type = Card.Type.TYPE_9,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        horizontal = generalDimens.space_xlarge,
                        vertical = generalDimens.space_medium
                    )
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = generalDimens.space_large,
                            vertical = generalDimens.space_demi_large
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = state.formattedStartDate,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.DEFAULT,
                        textAlign = TextAlign.Start,
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = generalDimens.space_large)
                            .testTag("checkInDate")
                    )
                    Icon(
                        painter = painterResource(R.drawable.ic_forward_arrow_10),
                        contentDescription = null,
                        tint = colors.iconDefault,
                        modifier = Modifier
                            .size(generalDimens.space_large)
                            .testTag("arrowIcon")
                    )
                    Text(
                        text = state.formattedEndDate ?: stringResource(R.string.CHECK_OUT_LABEL),
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        colorType = if (state.formattedEndDate != null) Text.ColorType.DEFAULT else Text.ColorType.ALTERNATE,
                        textAlign = TextAlign.End,
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = generalDimens.space_large)
                            .testTag("checkOutDate")
                    )
                }
            }

            Column(Modifier.weight(1f)) {
                Box {
                    CalendarPickerView(pickerVM, onDownwardDraggableChanged)

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                    ) {
                        SnackbarHost(
                            hostState = snackbarHostState,
                            snackbar = { _ -> delegate.ShowSnackbar() }
                        )
                        if (state.offerDetails != null) {
                            Divider()
                            MBOPReminderView(
                                title = state.offerDetails.title,
                                dateString = state.offerDetails.dateRangeString,
                                nights = state.offerDetails.nights,
                            )
                        }
                    }
                }
            }

            Divider()

            if (!state.isGroupEventBooking) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            horizontal = generalDimens.space_xlarge,
                            vertical = generalDimens.space_medium
                        )
                        .clickable(
                            indication = null,
                            interactionSource = remember { MutableInteractionSource() }) {
                            onFlexDateClicked()
                        },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.FLEXIBLE_DATES_SHOW_PRICE_CALENDAR),
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        textAlign = TextAlign.Start,
                        modifier = Modifier.weight(1f)
                    )
                    Checkbox(checked = state.flexibleDate) {
                        onFlexDateClicked()
                    }
                }
            } else {
                Spacer(Modifier.height(generalDimens.space_large))
            }

            PrimaryButton(
                label = state.buttonLabel,
                modifier = Modifier
                    .padding(horizontal = generalDimens.space_xlarge)
                    .padding(
                        bottom = generalDimens.space_demi_xlarge
                    )
                    .focusRequester(focusRequestor)
                    .focusable()
                    .testTag("calenderPrimaryButton")
            ) {
                onContinue()
            }
        }
    }
}