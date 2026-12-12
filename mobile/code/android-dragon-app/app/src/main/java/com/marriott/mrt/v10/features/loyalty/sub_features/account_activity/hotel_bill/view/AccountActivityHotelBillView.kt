package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListInlineAddress
import com.marriott.mrt.bonvoy_components.composables.ListLink
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model.AccountActivityHotelBillViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.hotel_bill.view_model.AccountActivityHotelBillViewState

@Composable
fun AccountActivityHotelBillView(viewModel: AccountActivityHotelBillViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    AccountActivityHotelBillViewContent(
            state, viewModel::onShareClicked, viewModel::onLocationClicked, viewModel::onPhoneNumberClicked,
            viewModel::onChargesCreditSelected, viewModel::onPrivacyRowClicked,
            viewModel::navigateBack
    )
}

@Composable
private fun AccountActivityHotelBillViewContent(
        state: AccountActivityHotelBillViewState,
        onShareClicked: () -> Unit,
        onLocationClicked: () -> Unit,
        onPhoneNumberClicked: () -> Unit,
        onChargesCreditSelected: (isReferenceNumber: Boolean) -> Unit,
        onPrivacyMessageClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    CollapsibleHeaderLayout(
            title = stringResource(R.string.STAY_FOLIO_TEXT_HOTEL_BILL),
            overline = state.title,
            onLeftIconClicked = onUpClicked,
            rightActions = {
                Icon(
                        painterResource(R.drawable.ic_share_10),
                        stringResource(R.string.SHARE_SHEET_SHARE),
                        Modifier.clickable { onShareClicked() }
                                .testTag("shareButton")
                )
            }
    ) {
        LazyColumn(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
                        .testTag("hotelBillPageScroll")
        ) {
            item {
                Column(Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)) {
                    ListInlineAddress(
                            onDirectionClicked = onLocationClicked,
                            onAddressHeader2Clicked = onPhoneNumberClicked,
                            addressHeader1Text = state.address,
                            addressHeader2Text = state.phone,
                            overline = stringResource(R.string.ADDRESS),
                            header1BrandCode = state.brandCode,
                            header2BrandCode = state.brandCode,
                            modifier = Modifier.padding(BonvoyTheme.generalDimens.space_medium)
                    )
                    Text(
                            stringResource(R.string.GUEST_INFORMATION_LABEL),
                            Text.Type.OVERLINE,
                            Text.Size.MEDIUM,
                            Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_demi_xlarge,
                                    bottom = BonvoyTheme.generalDimens.space_large
                            ).testTag("guestInformationLabel")
                    )
                    Text(
                            state.guestAddress,
                            Text.Type.BODY,
                            Text.Size.SMALL,
                            Modifier.padding(end = BonvoyTheme.generalDimens.space_xxxlarge)
                                    .testTag("guestAddress")
                    )
                    Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge))
                    ContentRow(
                            title1 = stringResource(R.string.STAY_CHECK_IN_TITLE),
                            value1 = state.checkInDate,
                            title2 = stringResource(R.string.CHECK_OUT_LABEL),
                            value2 = state.checkOutDate
                    )
                    Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge))
                    ContentRow(
                            title1 = stringResource(
                                    R.string.STAY_FOLIO_TEXT_ROOM_NUMBER_ABBREVIATED
                            ),
                            value1 = state.roomNumber,
                            title2 = stringResource(
                                    R.string.STAY_FOLIO_TEXT_GUEST_NUMBER_ABBREVIATED
                            ),
                            value2 = state.guestNumber
                    )
                    Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge))
                    ContentRow(
                            title1 = stringResource(
                                    R.string.STAY_FOLIO_TEXT_MEMBER_NUMBER_ABBREVIATED
                            ),
                            value1 = state.memberNumber,
                            title2 = stringResource(
                                    R.string.STAY_FOLIO_TEXT_GROUP_NUMBER_ABBREVIATED
                            ),
                            value2 = state.groupNumber
                    )
                    Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge))
                    Row(
                            Modifier
                                    .fillMaxWidth()
                                    .padding(
                                            top = BonvoyTheme.generalDimens.space_xlarge,
                                            bottom = BonvoyTheme.generalDimens.space_large
                                    ), horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                                stringResource(R.string.STAY_FOLIO_CHARGES_CREDITS),
                                Text.Type.SUB_TITLE,
                                Text.Size.LARGE,
                                brandCode = state.brandCode
                        )
                        Box {
                            var dropdownExpanded by remember { mutableStateOf(false) }
                            val dropdownItems = listOf(
                                    stringResource(R.string.STAY_FOLIO_TEXT_DESCRIPTION),
                                    stringResource(R.string.STAY_FOLIO_TEXT_REFERENCE_NUMBER)
                            )

                            TextButton(
                                    label = if (state.showReferenceNumber) {
                                        stringResource(R.string.STAY_FOLIO_TEXT_REFERENCE_NUMBER)
                                    } else {
                                        stringResource(R.string.STAY_FOLIO_TEXT_DESCRIPTION)
                                    },
                                    rightIcon = R.drawable.ic_dropdown_down_10,
                                    brandCode = state.brandCode
                            ) {
                                dropdownExpanded = !dropdownExpanded
                            }

                            DropdownMenu(
                                    modifier = Modifier.background(
                                            color = BonvoyTheme.colors.contentBackground
                                    ),
                                    expanded = dropdownExpanded,
                                    onDismissRequest = { dropdownExpanded = false }
                            ) {
                                dropdownItems.forEachIndexed { index, item ->
                                    DropdownMenuItem(
                                            text = {
                                                Text(
                                                        item,
                                                        Text.Type.FORM_INPUT,
                                                        Text.Size.LARGE,
                                                        modifier = Modifier
                                                                .padding(
                                                                        horizontal = 16.dp,
                                                                        vertical = 8.dp
                                                                )
                                                )
                                            },
                                            onClick = {
                                                dropdownExpanded = false
                                                onChargesCreditSelected(index != 0)
                                            }
                                    )
                                }
                            }
                        }
                    }
                }
            }
            state.hotelBillList.forEachIndexed { index, section ->
                item {
                    section.date?.let {
                        Text(
                                it, Text.Type.OVERLINE, Text.Size.MEDIUM,
                                Modifier
                                        .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                                        .padding(
                                                horizontal = BonvoyTheme.generalDimens.space_xlarge
                                        )
                        )
                    }
                }
                items(section.lineItems) {
                    Row(
                            Modifier
                                    .padding(top = BonvoyTheme.generalDimens.space_medium)
                                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                                    .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val text = if (state.showReferenceNumber) {
                            it.referenceSummary
                        } else {
                            it.descriptionSummary
                        }
                        val formattedAmount = stringResource(
                                R.string.FLEXIBLE_DATES_RATE_FORMAT, state.currencySymbol, it.amount
                        )
                        val value = if (it.isCredit) {
                            stringResource(R.string.STAY_FOLIO_TEXT_CREDIT) + ": " + formattedAmount
                        } else {
                            formattedAmount
                        }
                        val type = if (it.isCredit) Text.Type.SUB_TITLE else Text.Type.BODY
                        Text(
                                text, type,
                                Text.Size.SMALL
                        )
                        Text(
                                value, type,
                                Text.Size.SMALL
                        )
                    }
                }
                if (index !=state.hotelBillList.lastIndex) {
                    item {
                        Divider(
                                Modifier
                                        .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                                        .padding(
                                                horizontal = BonvoyTheme.generalDimens.space_xlarge
                                        )
                        )
                    }
                }
            }
            item {
                Column(Modifier.padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)) {
                    Box(
                            Modifier
                                    .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                                    .fillMaxWidth()
                                    .height(1.dp)
                                    .background(BonvoyTheme.colors.iconDefault)
                    )
                    Row(
                            Modifier
                                    .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge)
                                    .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                                stringResource(R.string.STAY_FOLIO_TEXT_TOTAL_CHARGES),
                                Text.Type.SUB_TITLE, Text.Size.SMALL
                        )
                        val formattedTotalCharge = stringResource(
                                R.string.FLEXIBLE_DATES_RATE_FORMAT, state.currencySymbol,
                                state.totalCharges ?: ""
                        )
                        Text(formattedTotalCharge, Text.Type.SUB_TITLE, Text.Size.SMALL, modifier = Modifier.testTag("totalChargesValue"))
                    }
                    Row(
                            Modifier
                                    .padding(top = BonvoyTheme.generalDimens.space_large)
                                    .fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                                stringResource(R.string.STAY_FOLIO_TEXT_TOTAL_BALANCE),
                                Text.Type.SUB_TITLE, Text.Size.SMALL
                        )
                        Text(
                                state.currencySymbol + state.totalBalance, Text.Type.SUB_TITLE,
                                Text.Size.SMALL,
                                Modifier.padding(end = BonvoyTheme.generalDimens.space_large)
                                        .testTag("totalBalanceValue")
                        )
                    }
                }
            }
            item {
                Column(
                        Modifier
                                .padding(top = BonvoyTheme.generalDimens.space_xlarge)
                                .background(BonvoyTheme.colors.baseBackground)
                                .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                ) {
                    Text(
                            stringResource(R.string.STAY_FOLIO_AUTHENTICITY_TITLE),
                            Text.Type.SUB_TITLE, Text.Size.LARGE,
                            Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_xlarge,
                                    bottom = BonvoyTheme.generalDimens.space_small
                            )
                    )
                    Text(
                            stringResource(R.string.STAY_FOLIO_AUTHENTICITY_BODY), Text.Type.BODY,
                            Text.Size.SMALL
                    )
                    Divider(
                            Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_large,
                                    bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                            )
                    )
                    ListLink(
                            header1 = stringResource(R.string.STAY_FOLIO_PRIVACY_TITLE),
                            body = stringResource(
                                    R.string.STAY_FOLIO_PRIVACY_BODY, stringResource(
                                    R.string.STAY_FOLIO_TEXT_PRIVACY_STATEMENT
                            )
                            ),
                            onClick = { onPrivacyMessageClicked() },
                            horizontalDivider = true,
                            autosizeText = false
                    )
                    Text(
                            stringResource(R.string.STAY_FOLIO_CREDIT_OF_REWARDS_POINTS_TITLE),
                            Text.Type.SUB_TITLE, Text.Size.LARGE,
                            Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_xlarge,
                                    bottom = BonvoyTheme.generalDimens.space_small
                            )
                    )
                    Text(
                            stringResource(R.string.STAY_FOLIO_CREDIT_OF_REWARDS_POINTS_BODY),
                            Text.Type.BODY,
                            Text.Size.SMALL
                    )
                    Divider(
                            Modifier.padding(
                                    top = BonvoyTheme.generalDimens.space_large,
                                    bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                            )
                    )
                    ListLink(
                            header1 = stringResource(R.string.STAY_FOLIO_CONTACT_TITLE),
                            body = stringResource(
                                    R.string.STAY_FOLIO_CONTACT_BODY,
                                    state.phone ?: ""
                            ),
                            endImage = { Icon(painterResource(R.drawable.ic_call_10), null) },
                            onClick = { onPhoneNumberClicked() },
                            modifier = Modifier.padding(
                                    bottom = BonvoyTheme.generalDimens.space_xlarge
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun ContentRow(
        title1: String,
        value1: String,
        title2: String,
        value2: String
) {
    Row(
            Modifier
                    .fillMaxWidth()
                    .padding(
                            top = BonvoyTheme.generalDimens.space_demi_xlarge,
                            bottom = BonvoyTheme.generalDimens.space_large
                    ), horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(title1, Text.Type.OVERLINE, Text.Size.SMALL, modifier = Modifier.testTag("label1"))
        Text(title2, Text.Type.OVERLINE, Text.Size.SMALL, modifier = Modifier.testTag("label2"))
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(value1, Text.Type.BODY, Text.Size.SMALL, modifier = Modifier.testTag("value1"))
        Text(value2, Text.Type.BODY, Text.Size.SMALL, modifier = Modifier.testTag("value2"))
    }
}

@Preview
@Composable
private fun AccountActivityHotelBillViewContentPreview() {
    BonvoyTheme {
        AccountActivityHotelBillViewContent(
                AccountActivityHotelBillViewState(), {}, {}, {}, {}, {}, {}
        )
    }
}