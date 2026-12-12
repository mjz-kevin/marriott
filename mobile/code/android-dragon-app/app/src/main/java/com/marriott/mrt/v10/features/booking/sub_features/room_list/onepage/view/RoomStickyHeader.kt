package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.basic.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomListComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomTileItem

private val ROOM_SUMMARY_IMAGE_SIZE = 80.dp

@Composable
fun RoomStickyHeader(
    imageUrl: String,
    description: String,
    onCollapseClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .background(colors.cardBackground)
            .fillMaxWidth()
    ) {
        Row(
            modifier = modifier
                .padding(generalDimens.space_large),
            verticalAlignment = Alignment.Top,
        ) {
            DynamicImage(
                url = imageUrl,
                modifier = Modifier
                    .size(ROOM_SUMMARY_IMAGE_SIZE)
                    .clip(RoundedCornerShape(generalDimens.border_radius_card_sm)),
                loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                errorDrawable = R.drawable.default_image_blank_10,
                contentScale = ContentScale.Crop,
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(ROOM_SUMMARY_IMAGE_SIZE)
                    .padding(start = generalDimens.space_large),
            ) {
                Text(
                    text = description,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.align(Alignment.TopStart),
                )
                RoomListOnePageExpandToggle(
                    modifier = Modifier
                        .align(Alignment.BottomEnd),
                    isExpanded = true,
                    onClick = onCollapseClick,
                )
            }
        }
        Divider(isHorizontal = true)
    }
}

fun roomSummaryScrollTarget(
    context: StickyHeaderScrollContext,
    items: List<RoomListComposeItem>,
): RoomTileItem? {
    if (!context.listTopInWindow.isFinite()) return null

    return context.listState.firstVisibleItemInfo(
        items = items,
        predicate = { _, item -> item is RoomTileItem },
    )?.let { firstRoomTileInfo ->
        val roomTile = items[firstRoomTileInfo.index] as RoomTileItem
        roomTile.expandToggleTopInWindow?.let { toggleTopInWindow ->
            roomTile.takeIf {
                it.viewState.isRatesExpanded &&
                    shouldShowStickyHeaderAtAnchor(
                        listTopInWindow = context.listTopInWindow,
                        anchorTopInWindow = toggleTopInWindow,
                        contentBottomFromListTop = firstRoomTileInfo.offset + firstRoomTileInfo.size,
                        showThresholdPx = context.showThresholdPx,
                        hideThresholdPx = context.hideThresholdPx,
                    )
            }
        }
    }
}

@MrtPreview
@Composable
private fun RoomStickyHeaderPreview() {
    BonvoyTheme {
        RoomStickyHeader(
            imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
            description = "2 张单人床，江河景观，客房 2 张单人床，江河景观，客房 2 张单人床，江河景观，客房",
            onCollapseClick = {},
        )
    }
}
