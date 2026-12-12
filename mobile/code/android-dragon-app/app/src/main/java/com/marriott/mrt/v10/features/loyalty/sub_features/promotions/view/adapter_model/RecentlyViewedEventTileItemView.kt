package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.core.repositories.search.RecentViewedRepository
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItem
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RecentlyViewedTileItemActions

@Composable
fun RecentlyViewedEventTileItemView(tile: RecentlyViewedTileItem) {
    Card(
        type = Card.Type.TYPE_1,
        onClick = {
            tile.getItemActionCallback().onRecentlyViewedItemClicked(tile.type, tile.itemCode, tile.itemTypeCode)
        },
        modifier = Modifier.fillMaxSize()
    ) {
        Row(Modifier.background(colors.cardBackground)) {
            val defaultPainter = painterResource(R.drawable.group_reservation_event_image_default)

            DynamicImage(
                modifier = Modifier.aspectRatio(
                    ratio = 1f,
                    matchHeightConstraintsFirst = true,
                ),
                url = tile.imageUrl.orEmpty(),
                contentDescription = null,
                loadingPainter = defaultPainter,
                contentScale = ContentScale.Crop,
                errorPainter = defaultPainter,
            )

            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = generalDimens.space_large),
                verticalArrangement = Arrangement.spacedBy(
                    space = generalDimens.space_medium,
                    alignment = Alignment.CenterVertically,
                ),
            ) {
                Text(
                    text = stringResource(R.string.GROUP_EVENT_TITLE),
                    type = Text.Type.OVERLINE,
                    textSize = Text.Size.MEDIUM,
                )

                Text(
                    text = tile.title.orEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Preview
@Composable
private fun RecentlyViewedEventTileItemViewPreview() {
    BonvoyTheme {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp),
        ) {
            RecentlyViewedEventTileItemView(
                RecentlyViewedTileItem(
                    type = RecentViewedRepository.RecentlyViewedType.EVENT,
                    title = "Hi-Lo Hotel, Autograph Collection test test test",
                    subTitle = "June 24 - 26",
                    itemIndex = 0,
                    totalCards = 1,
                    tileDescription = null,
                    imageUrl = null,
                    itemCode = "code",
                    itemTypeCode = "type code",
                    offerCount = 1,
                    actions = object : RecentlyViewedTileItemActions {
                        override fun onRecentlyViewedItemClicked(
                            type: RecentViewedRepository.RecentlyViewedType,
                            itemCode: String,
                            itemTypeCode: String?
                        ) = Unit
                    }
                )
            )
        }
    }
}
