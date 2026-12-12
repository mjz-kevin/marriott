package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.HotelDetailsFooterState

@OptIn(ExperimentalLayoutApi::class)
@SuppressWarnings("LongComposableMethod")
@Composable
fun HotelDetailsFooterView(
        state: HotelDetailsFooterState, onContinueClicked: () -> Unit,
        onSelectRoomClicked: () -> Unit
) {
    Column(
            Modifier
                .fillMaxWidth()
                .heightIn(min = 85.dp)
    ) {
        Divider()
        state.permutationMessageText?.let {
            Text(
                    it, Text.Type.BODY, Text.Size.SMALL, modifier = Modifier
                .fillMaxWidth()
                .padding(top = BonvoyTheme.generalDimens.space_large, bottom = 2.dp)
                .padding(horizontal = BonvoyTheme.generalDimens.space_medium), maxLines = 1,
                    overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center
            )
        }
        if (state.showSkeletonLoader) {
            SkeletonLoaderText(
                    Modifier
                        .padding(
                            start = BonvoyTheme.generalDimens.space_xlarge,
                            top = BonvoyTheme.generalDimens.space_demi_xlarge,
                        )
                        .width(40.dp)
            )
            SkeletonLoaderText(
                    Modifier
                        .padding(
                            start = BonvoyTheme.generalDimens.space_xlarge,
                            top = BonvoyTheme.generalDimens.space_demi_large,
                            bottom = BonvoyTheme.generalDimens.space_xlarge
                        )
                        .width(78.dp)
            )
        } else {
            if (state.showBigButton) {
                PrimaryButton(
                        Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(
                                top = BonvoyTheme.generalDimens.space_large,
                                bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                            ), label = stringResource(state.buttonText)
                ) {
                    onContinueClicked()
                }
            } else if (state.showCurrencySection) {
                Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(
                                top = BonvoyTheme.generalDimens.space_large,
                                bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                            ), verticalAlignment = Alignment.Top
                ) {
                    Column {
                        if (state.showFromSubtitle) {
                            Text(
                                    R.string.FROM, Text.Type.OVERLINE, Text.Size.MEDIUM,
                                    Modifier.padding(top = BonvoyTheme.generalDimens.space_medium)
                            )
                        }
                        state.rateLabel?.let {
                            FlowRow(
                                    Modifier
                                            .padding(
                                                    bottom = BonvoyTheme.generalDimens.space_medium
                                            ),
                                    horizontalArrangement = Arrangement.spacedBy(
                                            BonvoyTheme.generalDimens.space_medium
                                    )
                            ) {
                                // Get currency symbol with safe exception handling
                                val currencySymbol = state.getCurrencySymbol()
                                Text(
                                    text = "${currencySymbol}$it",
                                    type = Text.Type.PRICE,
                                    textSize = Text.Size.MEDIUM,
                                    modifier = Modifier.testTag("roomRate")
                                )
                                Text(
                                    text = state.currency ?: "",
                                    type = Text.Type.PRICE_CURRENCY,
                                    textSize = Text.Size.SMALL,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                        .align(Alignment.Bottom)
                                        .padding(bottom = 2.dp)
                                        .testTag("currency")
                                )
                            }
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    PrimaryButton(
                            label = stringResource(state.buttonText),
                            type = PrimaryButton.Type.LARGE_NO_FILL,
                            modifier = Modifier.testTag("HotelDetailFooterCTA")
                    ) {
                        onSelectRoomClicked()
                    }
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun HotelDetailsFooterViewPreview_continue() {
    BonvoyTheme {
        HotelDetailsFooterView(
                HotelDetailsFooterState(
                        "",
                        null,
                        false,
                        R.string.PROPERTY_RESULTS_CHECK_AVAILABILITY,
                        true,
                        "Guest limit per room is 4."
                ), {}, {}
        )
    }
}

@MrtPreview
@Composable
private fun HotelDetailsFooterViewPreview_rate() {
    BonvoyTheme {
        HotelDetailsFooterView(
                HotelDetailsFooterState(
                        "549",
                        "USD/Night",
                        false,
                        R.string.VIEW_RATES,
                        false,
                        "Guest limit per room is 4."
                ), {}, {}
        )
    }
}

@MrtPreview
@Composable
private fun HotelDetailsFooterViewPreview_skeleton() {
    BonvoyTheme {
        HotelDetailsFooterView(
                HotelDetailsFooterState(
                        "549",
                        "USD/Night",
                        true,
                        R.string.VIEW_RATES,
                        false,
                        "Guest limit per room is 4."
                ), {}, {}
        )
    }
}