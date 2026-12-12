package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.LabelOverlay
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.WishlistPropertyTileAction
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.WishlistPropertyTileItem

@Composable
fun WishlistPropertyTileItemView(tile: WishlistPropertyTileItem, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        Card(
                type = Card.Type.TYPE_1,
                modifier = Modifier.fillMaxSize(),
                onClick = {
                    tile.getItemActionCallback().onWishlistPropertyClicked(tile.propertyCode)
                }
        ) {
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize()) {
                    tile.imageUrl?.let {
                        DynamicImage(
                                url = it, contentDescription = null,
                                errorDrawable = R.drawable.default_image_blank_10,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                        .fillMaxHeight(.615f)
                                        .fillMaxWidth()
                        )
                    }
                    if (tile.title.isNullOrEmpty().not()) {
                        Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                    text = tile.title, type = Text.Type.LABEL,
                                    textSize = Text.Size.SMALL,
                                    colorType = Text.ColorType.ALTERNATE,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = generalDimens.space_large)
                            )
                        }
                    }
                }
                if ((tile.offerBannerValue ?: 0) > 0) {
                    LabelOverlay(
                            text = pluralStringResource(
                                    R.plurals.HOTEL_OFFER_BANNER_TEXT, tile.offerBannerValue!!
                            ),
                            modifier = Modifier.padding(top = generalDimens.space_large)
                    )
                }

            }
        }
    }
}

@MrtPreview
@Composable
fun WishlistPropertyTileItemViewPreview() {
    BonvoyTheme {
        Column(Modifier.padding(20.dp)) {
            WishlistPropertyTileItemView(
                    tile = WishlistPropertyTileItem(
                            title = "Title",
                            itemIndex = 0,
                            totalCards = 1,
                            tileDescription = null,
                            imageUrl = null,
                            propertyCode = "DCASLS",
                            offerCount = 1,
                            action = object : WishlistPropertyTileAction {
                                override fun onWishlistPropertyClicked(propertyCode: String) {
                                    //
                                }
                            }
                    )
            )
        }
    }
}