package com.marriott.mrt.v10.features.trips.sub_features.hotel_bill_unavailable.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.trips.sub_features.hotel_bill_unavailable.view_model.HotelBillUnavailableState
import com.marriott.mrt.v10.features.trips.sub_features.hotel_bill_unavailable.view_model.HotelBillUnavailableViewModel

@Composable
fun HotelBillUnavailableView(viewModel: HotelBillUnavailableViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    HotelBillUnavailableViewContent(
            state, viewModel::onPhoneNumberClicked, viewModel::onBackClicked
    )
}

@Composable
private fun HotelBillUnavailableViewContent(
        state: HotelBillUnavailableState,
        onPhoneNumberClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    CollapsibleHeaderLayout(
            stringResource(R.string.STAY_FOLIO_TEXT_HOTEL_BILL), onLeftIconClicked = onUpClicked
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
                        .verticalScroll(rememberScrollState())
                        .padding(vertical = BonvoyTheme.generalDimens.space_demi_xlarge)
                        .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
        ) {
            Text(state.subtitleRes?.let { stringResource(it) } ?: "", Text.Type.BODY,
                 Text.Size.MEDIUM)
            Text(
                    state.propertyName, Text.Type.SUB_TITLE, Text.Size.SMALL,
                    Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
            )
            Text(
                    state.phoneNumber, Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                    Modifier
                            .padding(top = BonvoyTheme.generalDimens.space_medium)
                            .clickable { onPhoneNumberClicked() },
                    brandCode = state.brandCode
            )
            Divider(
                    Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_demi_xlarge,
                            bottom = BonvoyTheme.generalDimens.space_large
                    )
            )
            Text(R.string.HOTEL_BILL_OTA_TEXT, Text.Type.BODY, Text.Size.X_SMALL)
        }
    }
}

@Preview
@Composable
private fun HotelBillUnavailableViewContentPreview() {
    BonvoyTheme {
        HotelBillUnavailableViewContent(HotelBillUnavailableState(), {}, {})
    }
}