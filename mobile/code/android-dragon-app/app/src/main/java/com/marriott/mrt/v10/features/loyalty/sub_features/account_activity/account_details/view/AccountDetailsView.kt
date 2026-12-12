package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.ListInlineAddress
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountActivityAddressItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountActivityHotelBillItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountDetailsState
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.account_details.view_model.AccountDetailsViewModel

@Composable
fun AccountDetailsView(viewModel: AccountDetailsViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    AccountDetailsViewContent(
            state, viewModel::onFavoriteClicked,
            viewModel::onHotelBillClicked,
            viewModel::onPhoneNumberClicked,
            viewModel::onLocationClicked,
            viewModel::onStayAgainClicked,
            viewModel::navigateBack
    )
}

@Composable
private fun AccountDetailsViewContent(
        state: AccountDetailsState,
        onFavouriteClicked: () -> Unit,
        onHotelBillClicked: (AccountActivityHotelBillItem) -> Unit,
        onAddressPhoneNumberClicked: (String) -> Unit,
        onAddressDirectionsClicked: (AccountActivityAddressItem) -> Unit,
        onStayAgainClicked: () -> Unit, onUpClicked: () -> Unit
) {
    CollapsibleHeaderLayout(
            state.title ?: "", overline = state.date,
            requestExpandedContentHeightSet = { state.title != null },
            rightActions = if (state.propertyIsFavourite != null) {
                {
                    Icon(
                            painterResource(
                                    if (state.propertyIsFavourite) {
                                        R.drawable.ic_heart_filled_10
                                    } else {
                                        R.drawable.ic_heart_outlined_10
                                    },
                            ),
                            stringResource(R.string.SAVE_TO_WISHLIST_TITLE),
                            modifier = Modifier.clickable { onFavouriteClicked() }.testTag("favoriteButton")
                    )
                }
            } else {
                {}
            },
            onLeftIconClicked = onUpClicked
    ) {
        Column(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.contentBackground)
        ) {
            Column(
                    Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(BonvoyTheme.generalDimens.space_xlarge)
                            .testTag("accountDetailsPageScroll"),
                    verticalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_demi_xlarge
                    )
            ) {
                Row(
                        Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(R.string.NIGHTS, Text.Type.SUB_TITLE, Text.Size.LARGE)
                    Text(state.numberOfNights?.let {
                        pluralStringResource(
                                R.plurals.NIGHTS_PLURAL, it, it
                        )
                    } ?: "", Text.Type.BODY, Text.Size.LARGE, modifier = Modifier.testTag("numberOfNights"))
                }
                Divider()
                Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                            R.string.POINTS_EARNED, Text.Type.SUB_TITLE,
                            Text.Size.LARGE
                    )
                    Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(
                                    BonvoyTheme.generalDimens.space_medium
                            )
                    ) {
                        Text(
                                pluralStringResource(R.plurals.POINTS, state.points, state.points),
                                Text.Type.BODY, Text.Size.LARGE, modifier = Modifier.testTag("points")
                        )
                        if (state.points > 0) {
                            Text(
                                    stringResource(R.string.POINTS_BASE, state.baseEarning ?: ""),
                                    Text.Type.LABEL, Text.Size.SMALL, modifier = Modifier.testTag("basicPoints")
                            )
                            Text(
                                    stringResource(R.string.POINTS_ELITE, state.eliteEarning ?: ""),
                                    Text.Type.LABEL, Text.Size.SMALL, modifier = Modifier.testTag("eliteMemberRewardsPoints")
                            )
                        }
                        if (state.isExtraEarningAvailable) {
                            Text(
                                    stringResource(R.string.POINTS_EXTRA, state.extraEarning ?: ""),
                                    Text.Type.LABEL, Text.Size.SMALL, modifier = Modifier.testTag("bonusPoints")
                            )
                        }
                    }
                }
                Divider()
                if (state.hotelBillList == null) {
                    HotelBillPreparingView()
                    Divider()
                } else {
                    state.hotelBillList.forEach {
                        HotelBillView(it, onHotelBillClicked)
                        Divider()
                    }
                    if (state.hotelBillList.isEmpty()) {
                        HotelBillView(null) {}
                        Divider()
                    }
                }
                ListInlineAddress(
                        onDirectionClicked = {
                            state.address?.let {
                                onAddressDirectionsClicked(it)
                            }
                        },
                        addressHeader1Text = state.address?.address,
                        addressHeader2Text = state.address?.phone,
                        header2BrandCode = state.address?.brandCode ?: "",
                        overline = stringResource(R.string.ADDRESS),
                        onAddressHeader2Clicked = {
                            state.address?.phone?.let {
                                onAddressPhoneNumberClicked(it)
                            }
                        },
                        showDivider = false
                )
            }
            PrimaryButton(
                    label = stringResource(R.string.STAY_AGAIN_BUTTON),
                    modifier = Modifier.padding(BonvoyTheme.generalDimens.space_xlarge).testTag("primaryButton")
            ) { onStayAgainClicked() }
        }
    }
}

@Composable
private fun HotelBillView(
        bill: AccountActivityHotelBillItem?, onClick: (AccountActivityHotelBillItem) -> Unit
) {
    Column(Modifier.clickable(bill != null) { bill?.let { onClick(it) } }) {
        Row(
                Modifier
                        .padding(top = BonvoyTheme.generalDimens.space_medium)
                        .fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(R.string.STAY_FOLIO_TEXT_HOTEL_BILL, Text.Type.SUB_TITLE, Text.Size.LARGE)
            Spacer(Modifier.weight(1f))
            Text(
                    bill?.amount ?: "0.0", Text.Type.BODY, Text.Size.LARGE, modifier = Modifier.testTag("billAmount")
            ) // the global app uses this hard-coded string
            Icon(
                    painterResource(R.drawable.ic_arrow_right_10), null,
                    tint = BonvoyTheme.colors.iconDefault
            )
        }
        bill?.let {
            Text(it.confirmationNumber, Text.Type.LABEL, Text.Size.SMALL, modifier = Modifier.testTag("confirmationNumber"))
        }
    }
}

@Composable
private fun HotelBillPreparingView() {
    Column {
        Text(
                R.string.PREPARING_HOTEL_BILL_TITLE, Text.Type.SUB_TITLE, Text.Size.LARGE,
                Modifier.padding(bottom = BonvoyTheme.generalDimens.space_medium)
        )
        Text(R.string.PREPARING_HOTEL_BILL_SUBTITLE, Text.Type.LABEL, Text.Size.SMALL)
    }
}

@Preview
@Composable
private fun HotelBillPreparingViewPreview() {
    BonvoyTheme {
        HotelBillPreparingView()
    }
}

@Preview
@Composable
private fun AccountDetailsViewContentPreview() {
    BonvoyTheme {
        AccountDetailsViewContent(AccountDetailsState(), {}, {}, {}, {}, {}, {})
    }
}