package com.marriott.mrt.v10.features.search.sub_features.flex.view

import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.SnackbarDelegate
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.core.util.StringConstants
import com.marriott.mrt.v10.features.booking.sub_features.calendar.search.view.CalendarPickerView
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarState
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexBookingCalendarViewModel
import com.marriott.mrt.v10.features.search.sub_features.flex.view_model.FlexCalendarPickerNestedViewModel
import com.marriott.mrt.v10.ui.common.mbop.MBOPReminderView
import kotlinx.coroutines.android.awaitFrame
import kotlinx.coroutines.delay

/**
 * Compose conversion of FlexBookingCalendarDialogFragment Layout
 */
@Composable
fun ComposeFlexCalendarDialogView(
    viewModel: FlexBookingCalendarViewModel,
    snackbarHostState: SnackbarHostState,
    delegate: SnackbarDelegate
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    ComposeFlexCalendarDialogViewContent(
            state = state,
            pickerVM = viewModel.flexCalendarPickerVM,
            onDismiss = viewModel::onBackClicked,
            onContinue = viewModel::continueSelected,
            snackbarHostState = snackbarHostState,
            delegate = delegate,
            onDownwardDraggableChanged = viewModel::onDialogCancellableChanged
    )
}

@Composable
fun ComposeFlexCalendarDialogViewContent(
        state: FlexBookingCalendarState,
        pickerVM: FlexCalendarPickerNestedViewModel,
        onDismiss: () -> Unit,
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
            Column(Modifier.weight(1f)) {
                Divider()
                Box {
                    CalendarPickerView(pickerVM, onDownwardDraggableChanged = onDownwardDraggableChanged)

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

            Row(
                Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .padding(
                        horizontal = generalDimens.space_demi_xlarge
                    )
                    .padding(
                        top = generalDimens.space_large,
                        bottom = generalDimens.space_demi_xlarge
                    ),
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    horizontalAlignment = Alignment.Start,
                    verticalArrangement = Arrangement.SpaceEvenly,
                    modifier = Modifier.height(60.dp).weight(.5f).padding(end = generalDimens.space_medium)
                ) {
                    if (state.rate.trim() == StringConstants.DASH_STRING) {
                        Column {
                            SkeletonLoaderText(
                                size = SkeletonSize.SMALL,
                                length = SkeletonLength.HALF
                            )
                            Spacer(Modifier.height(generalDimens.space_medium))
                            SkeletonLoaderText(
                                size = SkeletonSize.SMALL,
                                length = SkeletonLength.FULL
                            )
                        }
                    }
                    else {
                        Text(
                            text = state.formattedStartEndDate,
                            type = Text.Type.LABEL,
                            textSize = Text.Size.X_SMALL
                        )
                        Row(
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.Start
                        ) {
                            Text(
                                text = state.rate,
                                type = Text.Type.PRICE,
                                textSize = Text.Size.LARGE,
                                colorType = Text.ColorType.DEFAULT,
                                modifier = Modifier.padding(end = generalDimens.space_small)
                            )
                            Text(
                                text = state.formattedCurrency,
                                type = Text.Type.LABEL,
                                textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.DEFAULT
                            )
                        }
                        if (state.includeTaxesAndFees) {
                            Text(
                                text = stringResource(R.string.FULL_PRICE_DISPLAY_LABEL),
                                type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE,
                                textAlign = TextAlign.Start
                            )
                        }
                    }
                }
                PrimaryButton(
                    label = stringResource(R.string.RATE_SELECT_TITLE),
                    modifier = Modifier
                        .align(Alignment.CenterVertically)
                        .weight(.5f)
                        .focusRequester(focusRequestor)
                        .focusable()
                ) {
                    onContinue()
                }
            }
        }
    }
}