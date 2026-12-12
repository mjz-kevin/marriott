package com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.extension.negativeHorizontalPadding
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.hotel_details.view_model.adapter_model.HotelDetailsOfferTileItem

@Composable
fun HotelDetailsOfferView(
        items: List<HotelDetailsOfferTileItem>,
        onOfferClicked: (id: String, fallbackImageRes: Int?) -> Unit
) {
    Column(
            Modifier
                    .fillMaxWidth()
                    .negativeHorizontalPadding(BonvoyTheme.generalDimens.space_xlarge)
    ) {
        Row(
                Modifier
                        .fillMaxWidth()
                        .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge),
                verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    stringResource(R.string.HOTELS_DETAILS_OFFERS), Text.Type.SUB_TITLE,
                    Text.Size.LARGE, overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                            .weight(1f)
                            .padding(
                                    top = BonvoyTheme.generalDimens.space_demi_xlarge,
                                    bottom = BonvoyTheme.generalDimens.space_large,
                                    end = BonvoyTheme.generalDimens.space_small
                            )
            )
        }
        LazyRow(
                Modifier.aspectRatio(2f),
                contentPadding = PaddingValues(horizontal = BonvoyTheme.generalDimens.space_xlarge),
                horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
        ) {
            items(items, key = { it.offerId }) { offer ->
                Column {
                    Card(
                            Card.Type.TYPE_1, Modifier
                            .fillParentMaxWidth(0.8f),
                            onClick = { onOfferClicked(offer.offerId, offer.fallbackImageRes) }
                    ) {
                        DynamicImage(
                                offer.imageUrl ?: "",
                                modifier = Modifier
                                        .weight(1f)
                                        .fillParentMaxWidth(),
                                errorDrawable = offer.fallbackImageRes,
                                contentScale = ContentScale.Crop
                        )
                        Column(
                                Modifier
                                        .fillMaxWidth()
                                        .padding(
                                                horizontal = BonvoyTheme.generalDimens.space_demi_xlarge
                                        )
                                        .padding(
                                                top = BonvoyTheme.generalDimens.space_large,
                                                bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                                        )
                        ) {
                            offer.offerCategory?.let {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Image(
                                            painterResource(R.drawable.ic_tag_10), null,
                                            Modifier
                                                    .padding(
                                                            end = BonvoyTheme.generalDimens.space_small
                                                    )
                                                    .size(14.dp),
                                            colorFilter = ColorFilter.tint(
                                                    BonvoyTheme.colors.iconAlt
                                            )
                                    )
                                    Text(
                                            it, Text.Type.BODY, Text.Size.X_SMALL,
                                            colorType = Text.ColorType.ALTERNATE
                                    )
                                }
                            }
                            Text(
                                    offer.label, Text.Type.SUB_TITLE, Text.Size.LARGE,
                                    maxLines = 3,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(
                                            top = BonvoyTheme.generalDimens.space_medium
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun HotelDetailsOfferViewPreview() {
    BonvoyTheme {
        HotelDetailsOfferView(
                listOf(
                        HotelDetailsOfferTileItem(
                                "offer1",
                                "NYC: Get 5,000 bonus points per stay",
                                "MEMBER EXCLUSIVE",
                                null,
                                null,
                                null
                        ), HotelDetailsOfferTileItem(
                        "offer2",
                        "NYC: Get 5,001 bonus points per stay",
                        "MEMBER EXCLUSIVE",
                        null,
                        null,
                        null
                ), HotelDetailsOfferTileItem(
                        "offer2",
                        "NYC: Get 5,002 bonus points per stay",
                        "MEMBER EXCLUSIVE",
                        null,
                        null,
                        null
                )
                )
        ) { _, _ -> }
    }
}