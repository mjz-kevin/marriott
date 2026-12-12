package com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListSwitch
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoIntent
import com.marriott.mrt.v10.features.booking.sub_features.payment_info.add_edit.view_model.BookingAddEditPaymentInfoState

@Composable
internal fun PaymentInfoFormScrollContent(
    modifier: Modifier = Modifier,
    state: BookingAddEditPaymentInfoState,
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
    showScrollDoneButton: Boolean = false,
) {
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .testTag("pageScroll"),
    ) {
        if (state.isEditMode) {
            item(key = "editModeNotice") {
                PaymentInfoEditModeNotice()
            }
        }
        if (state.showScanCardButton) {
            item(key = "scanCard") {
                PaymentInfoScanCardCard(processIntent = processIntent)
            }
        }
        item(key = "coreCardFields") {
            PaymentInfoCoreCardFields(
                state = state,
                processIntent = processIntent,
            )
        }
        item(key = "extraFields") {
            PaymentInfoExtraFields(
                state = state,
                processIntent = processIntent,
            )
        }
        if (state.isEditMode || state.shouldSaveCard) {
            item(key = "purposeSection") {
                PaymentInfoPurposeSection(
                    state = state,
                    processIntent = processIntent,
                )
            }
        }
        if (state.isEditMode) {
            item(key = "editModeActions") {
                PaymentInfoEditModeActions(
                    state = state,
                    processIntent = processIntent,
                )
            }
        }
        item(key = "agreementSection") {
            PaymentInfoAgreementSection()
        }
        if (showScrollDoneButton) {
            item(key = "scrollDoneButton") {
                PaymentInfoScrollDoneButton(
                    state = state,
                    processIntent = processIntent,
                )
            }
        }
    }
}

@Composable
private fun PaymentInfoEditModeNotice() {
    Text(
        text = stringResource(id = R.string.EDIT_PROFILE_NOTICE_PART_ONE_LABEL_TEXT),
        type = Text.Type.BODY,
        textSize = Text.Size.X_SMALL,
        modifier = Modifier.padding(top = generalDimens.space_medium),
    )
    Divider(modifier = Modifier.padding(top = generalDimens.space_large))
}

@Composable
private fun PaymentInfoScanCardCard(
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
) {
    Card(
        type = Card.Type.TYPE_2,
        onClick = { processIntent(BookingAddEditPaymentInfoIntent.OnScanCardClicked) },
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 20.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_camera_10),
                contentDescription = "",
                colorFilter = ColorFilter.tint(colorResource(id = R.color.action_background)),
                modifier = Modifier
                    .padding(20.dp)
                    .testTag("scanCardIcon"),
            )
            Text(
                text = stringResource(id = R.string.SCAN_CARD_HEADER_LABEL),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
            )
        }
    }
}

@Composable
private fun PaymentInfoEditModeActions(
    state: BookingAddEditPaymentInfoState,
    processIntent: (BookingAddEditPaymentInfoIntent) -> Unit,
) {
    ListSwitch(
        checked = state.isPreferred,
        title = stringResource(id = R.string.MANAGE_PAYMENT_PREFERRED_CARD_TITLE),
        modifier = Modifier
            .padding(vertical = generalDimens.space_demi_xlarge)
            .testTag("primaryCardSwitch"),
    ) { _ ->
        processIntent(BookingAddEditPaymentInfoIntent.OnPrimaryCardChanged)
    }
    Divider()
    SecondaryButton(
        type = SecondaryButton.Type.SMALL,
        label = stringResource(id = R.string.CREDIT_CARD_REMOVE_ALERT_TITLE),
        modifier = Modifier
            .padding(top = generalDimens.space_demi_xlarge)
            .testTag("removeCardButton"),
    ) {
        processIntent(BookingAddEditPaymentInfoIntent.OnDeleteCardClicked)
    }
}

@Composable
private fun PaymentInfoAgreementSection() {
    Text(
        text = stringResource(id = R.string.CREDIT_CARD_INFORMATION_TITLE),
        type = Text.Type.SUB_TITLE,
        textSize = Text.Size.LARGE,
        modifier = Modifier.padding(top = generalDimens.space_xlarge),
    )
    Text(
        text = stringResource(id = R.string.CREDIT_CARD_INFORMATION_SUMMARY),
        type = Text.Type.BODY,
        textSize = Text.Size.SMALL,
        modifier = Modifier
            .padding(
                top = generalDimens.space_medium,
                bottom = generalDimens.space_xlarge,
            )
            .testTag("agreementNote"),
    )
}

@MrtPreview
@Composable
private fun PaymentInfoFormScrollContentAddModePreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            PaymentInfoFormScrollContent(
                state = previewAddModeState().copy(cardTypeIndex = 0, cardPurposeIndex = 0),
                processIntent = {},
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@MrtPreview
@Composable
private fun PaymentInfoFormScrollContentEditModePreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            PaymentInfoFormScrollContent(
                state = previewEditModeState().copy(cardTypeIndex = 0, cardPurposeIndex = 0),
                processIntent = {},
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@MrtPreview
@Composable
private fun PaymentInfoFormScrollContentImeOpenPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxSize()) {
            PaymentInfoFormScrollContent(
                state = previewAddModeState().copy(
                    areInputsValid = true,
                    cardTypeIndex = 0,
                    cardPurposeIndex = 0,
                ),
                processIntent = {},
                showScrollDoneButton = true,
                modifier = Modifier.weight(1f),
            )
        }
    }
}
