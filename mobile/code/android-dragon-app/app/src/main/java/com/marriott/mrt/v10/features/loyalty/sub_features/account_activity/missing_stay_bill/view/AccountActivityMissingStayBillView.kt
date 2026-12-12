package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.missing_stay_bill.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.basic.Divider
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
internal fun AccountActivityMissingStayBillViewContent(
    onCloseClicked: () -> Unit,
    onMissingStayRequestFormClicked: () -> Unit,
    onContactUsClicked: () -> Unit
) {
    BottomSheet(
        title = stringResource(R.string.ACCOUNT_ACTIVITY_MISSING_STAY_OR_BILL_MESSAGE),
        onDismiss = onCloseClicked,
    ) {
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                .padding(bottom = BonvoyTheme.generalDimens.space_demi_xlarge)
        ) {
            MissingStaySection(onMissingStayRequestFormClicked = onMissingStayRequestFormClicked)
            Divider(
                modifier = Modifier.padding(
                    top = BonvoyTheme.generalDimens
                        .space_demi_xlarge
                ),
                isHorizontal = true
            )
            MissingHotelBillSection(onContactUsClicked = onContactUsClicked)
        }
    }
}

@Composable
private fun MissingStaySection(
    onMissingStayRequestFormClicked: () -> Unit
) {
    Text(
        text = stringResource(R.string.ACCOUNT_ACTIVITY_MISSING_A_STAY_TITLE),
        type = Text.Type.SUB_TITLE,
        textSize = Text.Size.SMALL,
        modifier = Modifier
            .padding(top = BonvoyTheme.generalDimens.space_xlarge)
            .testTag("missingStayTitle")
    )
    Text(
        text = stringResource(R.string.ACCOUNT_ACTIVITY_MISSING_A_STAY_BODY),
        type = Text.Type.BODY,
        textSize = Text.Size.SMALL,
        modifier = Modifier
            .padding(top = BonvoyTheme.generalDimens.space_medium)
            .testTag("missingStayBody")
    )
    Text(
        text = stringResource(R.string.ACCOUNT_ACTIVITY_MISSING_A_STAY_BODY_NOTE),
        type = Text.Type.BODY,
        textSize = Text.Size.SMALL,
        modifier = Modifier
            .padding(top = BonvoyTheme.generalDimens.space_medium)
            .testTag("missingStayBodyNote")
    )
    TextButton(
        label = stringResource(R.string.ACTIVITY_PAGE_MISSING_STAY_TITLE),
        modifier = Modifier
            .padding(top = BonvoyTheme.generalDimens.space_large)
            .testTag("missingStayRequestFormLink"),
        rightIcon = R.drawable.ic_forward_arrow_10
    ) {
        onMissingStayRequestFormClicked()
    }
}

@Composable
private fun MissingHotelBillSection(
    onContactUsClicked: () -> Unit
) {
    Text(
        text = stringResource(R.string.ACCOUNT_ACTIVITY_MISSING_A_HOTEL_BILL_TITLE),
        type = Text.Type.SUB_TITLE,
        textSize = Text.Size.SMALL,
        modifier = Modifier
            .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
            .testTag("missingHotelBillTitle")
    )
    Text(
        text = stringResource(R.string.ACCOUNT_ACTIVITY_MISSING_A_HOTEL_BILL_BODY),
        type = Text.Type.BODY,
        textSize = Text.Size.SMALL,
        modifier = Modifier
            .padding(top = BonvoyTheme.generalDimens.space_medium)
            .testTag("missingHotelBillBody")
    )
    TextButton(
        label = stringResource(R.string.CONTACT_US_LABEL),
        modifier = Modifier
            .padding(top = BonvoyTheme.generalDimens.space_large)
            .testTag("missingHotelBillContactUsLink"),
        rightIcon = R.drawable.ic_forward_arrow_10
    ) {
        onContactUsClicked()
    }
}

@MrtPreview
@Composable
private fun AccountActivityMissingStayBillViewPreview() {
    BonvoyTheme {
        AccountActivityMissingStayBillUi.BuildUI(
            state = Unit,
            processIntent = {},
        )
    }
}
