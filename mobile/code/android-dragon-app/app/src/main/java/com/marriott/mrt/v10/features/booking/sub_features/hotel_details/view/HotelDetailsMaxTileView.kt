package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsMaxMboxTileItem

@Composable
fun HotelDetailsMaxTileView(item: HotelDetailsMaxMboxTileItem, modifier: Modifier = Modifier) {
    Column {
        Card(
                Card.Type.TYPE_1, modifier.padding(
                top = BonvoyTheme.generalDimens.space_large
        )
        ) {
            Column(
                    Modifier.padding(
                            horizontal = BonvoyTheme.generalDimens.space_xlarge,
                            vertical = BonvoyTheme.generalDimens.space_demi_xlarge
                    ),
                    horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                        item.headlineText, Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                        textAlign = TextAlign.Center
                )
                Text(
                        item.bodyText, Text.Type.LABEL, Text.Size.SMALL,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_medium,
                                bottom = BonvoyTheme.generalDimens.space_large
                        )
                )
                TextButton(item.callToActionText, rightIcon = R.drawable.ic_arrow_forward_10) {
                    item.onItemClicked()
                }
            }
        }
        Divider()
    }
}

@MrtPreview
@Composable
private fun HotelDetailsMaxTileViewPreview() {
    BonvoyTheme {
        HotelDetailsMaxTileView(
                HotelDetailsMaxMboxTileItem(
                        "adobeKey",
                        headlineText = "Two Extraordinary Brands. One Visionary Alliance.",
                        analyticsName = null,
                        metaTags = "",
                        category = "",
                        bodyText = "Marriott Bonvoy and MGM Rewards are thrilled to announce a visionary alliance. With more extraordinary brands to choose from, you can find your ultimate stay in Las Vegas and beyond.",
                        imageUrl = "",
                        callToActionText = "Explore the Possibilities",
                        destinationUrl = "",
                        analytics = null,
                        isLuxury = true,
                        event = {},
                )
        )
    }
}