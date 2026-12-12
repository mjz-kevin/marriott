package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.LabelOverlay
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentPropertyTileAction
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentPropertyTileItem

@Composable
fun RecentPropertyTileItemView(tile: RecentPropertyTileItem, modifier: Modifier = Modifier) {
    Column(modifier.fillMaxSize()) {
        Card(
                type = Card.Type.TYPE_1,
                modifier = Modifier.fillMaxSize(),
                onClick = {
                    tile.getItemActionCallback().onRecentPropertyClicked(tile.propertyCode)
                }
        ) {
            Box(Modifier.fillMaxSize()) {
                Row(Modifier.fillMaxSize()) {
                    tile.imageUrl?.let {
                        DynamicImage(
                                url = it, contentDescription = null,
                                errorDrawable = R.drawable.default_image_blank_10,
                                loadingDrawable = R.drawable.bg_shimmer_gradient,
                                contentScale = ContentScale.FillBounds,
                                modifier = Modifier
                                        .fillMaxWidth(.34f)
                                        .fillMaxHeight()
                        )
                    }
                    Column(Modifier.fillMaxHeight(), verticalArrangement = Arrangement.Center) {
                        if (tile.title.isNullOrEmpty().not()) {
                            Text(
                                    text = tile.title,
                                    type = Text.Type.SUB_TITLE,
                                    textSize = Text.Size.MEDIUM,
                                    modifier = Modifier.padding(
                                            horizontal = generalDimens.space_large
                                    )
                            )
                        }
                        if (tile.subTitle.isNullOrEmpty().not()) {
                            Text(
                                    text = tile.subTitle,
                                    type = Text.Type.SUB_TITLE,
                                    textSize = Text.Size.SMALL,
                                    colorType = Text.ColorType.ALTERNATE,
                                    modifier = Modifier
                                            .padding(horizontal = generalDimens.space_large)
                                            .padding(top = generalDimens.space_small)
                                            .fillMaxHeight(.3f)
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
fun RecentPropertyTileItemViewPreview() {
    BonvoyTheme {
        Column(Modifier.padding(20.dp)) {
            RecentPropertyTileItemView(
                    tile = RecentPropertyTileItem(
                            title = "Title",
                            subTitle = "Subtitle",
                            itemIndex = 0,
                            totalCards = 1,
                            tileDescription = null,
                            imageUrl = null,
                            propertyCode = "DCASLS",
                            offerCount = 1,
                            action = object : RecentPropertyTileAction {
                                override fun onRecentPropertyClicked(propertyCode: String) {
                                    //
                                }
                            }
                    )
            )
        }
    }
}