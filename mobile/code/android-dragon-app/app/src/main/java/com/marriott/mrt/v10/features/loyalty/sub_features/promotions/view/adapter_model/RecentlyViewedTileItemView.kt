package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.AutoSizeText
import com.marriott.mrt.bonvoy_components.composables.AutoSizeTextConstraint
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItemActions

// GenericItem base class has to stay until all places are converted to Jetpack Compose that use RecentlyViewedTileItem
@Composable
fun RecentlyViewedTileItemView(tile: RecentlyViewedTileItem) {
    Card(
            type = Card.Type.TYPE_1,
            onClick = {
                tile.getItemActionCallback().onRecentlyViewedItemClicked(tile.type, tile.itemCode, tile.itemTypeCode)
            },
            modifier = Modifier.fillMaxSize()
    ) {
        Row(Modifier.background(BonvoyTheme.colors.cardBackground)) {
            Box(Modifier.fillMaxWidth(0.34f).fillMaxHeight()) {
                tile.imageUrl?.let {
                    DynamicImage(
                            it, null, Modifier.fillMaxSize(), loadingPainter = ColorPainter(
                            BonvoyTheme.colors.cardBorderDefault
                    ),
                            contentScale = ContentScale.Crop
                    )
                } ?: run {
                    Image(painterResource(tile.defaultImageRes), null, Modifier.fillMaxSize())
                }
                if ((tile.offerBannerValue ?: 0) > 0) {
                    Text(
                            pluralStringResource(
                                    R.plurals.HOTEL_OFFER_BANNER_TEXT, tile.offerBannerValue!!,
                                    tile.offerBannerValue
                            ),
                            Text.Type.LABEL_OVERLAY,
                            Text.Size.MEDIUM,
                            Modifier.padding(top = BonvoyTheme.generalDimens.space_large)
                    )
                }
            }

            Column(
                    Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = BonvoyTheme.generalDimens.space_large),
                    verticalArrangement = Arrangement.SpaceAround
            ) {
                AutoSizeText(
                        tile.title ?: "", Modifier.fillMaxWidth(),
                        constraint = AutoSizeTextConstraint.Height(),
                        style = BonvoyStaticTextStyles.textSubTitleMedium(BonvoyTheme.colors.defaultText)
                )
                tile.subTitle?.let {
                    Text(
                            it, Text.Type.SUB_TITLE, Text.Size.SMALL,
                            colorType = Text.ColorType.ALTERNATE,
                            modifier = Modifier.fillMaxWidth().padding(top = BonvoyTheme.generalDimens.space_small)
                    )
                }

            }
        }
    }
}

@Preview
@Composable
private fun RecentlyViewedTileItemViewPreview() {
    BonvoyTheme {
        RecentlyViewedTileItemView(
                RecentlyViewedTileItem(
                        RecentViewedRepository.RecentlyViewedType.EVENT,
                        "Hi-Lo Hotel, Autograph Collection",
                        "June 24 - 26",
                        0,
                        1,
                        null,
                        null,
                        "code",
                        "type code",
                        1,
                        object : RecentlyViewedTileItemActions {
                            override fun onRecentlyViewedItemClicked(
                                    type: RecentViewedRepository.RecentlyViewedType,
                                    itemCode: String,
                                    itemTypeCode: String?
                            ) {
                            }
                        }
                )
        )
    }
}