package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerLayoutInfo
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateTileItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateTileItemState
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

private const val ROOM_CARD_CAROUSEL_RATIO = 1.5f
private const val ROOM_CARD_RATE_DETAIL_RADIO = 0.55f
private const val ROOM_CARD_RATE_BUTTON_RADIO = 0.45f

@Composable
fun RoomRateListCardTile(
    item: RoomRateTileItem,
    modifier: Modifier = Modifier,
    onRoomDetailsSelected: (RoomProductModel?) -> Unit = {},
    onRoomSelected: (RoomTypeLowestRate) -> Unit = {},
    onRateDetailsSelected: (RoomTypeLowestRate) -> Unit = {},
    onMandatoryFeesDetailsSelected: () -> Unit = {},
    onGalleryImageClick: (RoomTypeLowestRate?, RoomGalleryTileComposeItem) -> Unit
) {
    val roomTileItemState = item.viewState.observeAsState()

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        item.onItemCreated(lifecycleOwner)
    }
    Card(
        type = Card.Type.TYPE_1,
        modifier = modifier
            .fillMaxWidth()
            .padding(generalDimens.space_large)
    ) {
        RoomRateCardCarousel(
            galleryTileItems = roomTileItemState.value?.galleryTileItems ?: emptyList(),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ROOM_CARD_CAROUSEL_RATIO)
                .heightIn(min = 218.dp),
            roomTypeLowestRate = item.roomTypeLowestRate,
            onGalleryImageClick = onGalleryImageClick
        )
        RoomRateCardRateContent(
            state = roomTileItemState.value,
            roomTypeDescription = item.roomTypeDescription,
            modifier = Modifier.fillMaxWidth(),
            onRoomDetailsSelected = {
                onRoomDetailsSelected(item.roomModel)
            },
            onRoomSelected = {
                onRoomSelected(item.roomTypeLowestRate)
            },
            onRateDetailsSelected = {
                onRateDetailsSelected(item.roomTypeLowestRate)
            },
            onMandatoryFeesDetailsSelected = onMandatoryFeesDetailsSelected
        )
    }
}

@Composable
private fun RoomRateCardRateContent(
    state: RoomRateTileItemState?,
    roomTypeDescription: String?,
    modifier: Modifier = Modifier,
    onRoomDetailsSelected: () -> Unit = {},
    onRoomSelected: () -> Unit = {},
    onRateDetailsSelected: () -> Unit = {},
    onMandatoryFeesDetailsSelected: () -> Unit = {}
) {
    Column(modifier = modifier) {
        RoomRateCardContentHeader(roomTypeDescription, onRoomDetailsSelected)

        Divider(Modifier.padding(horizontal = generalDimens.space_large))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(onClick = onRoomSelected)
                .padding(generalDimens.space_large)
        ) {
            Row(
                modifier = Modifier
                    .padding(bottom = generalDimens.space_large)
                    .clickable(onClick = onRateDetailsSelected),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.GROUP_RESERVATION_ROOM_PRICE),
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.DEFAULT,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Icon(
                    painter = painterResource(id = R.drawable.ic_icp_tooltip_10),
                    contentDescription = stringResource(R.string.BUTTON_ADA),
                    tint = colors.defaultText,
                    modifier = Modifier
                        .padding(start = generalDimens.space_small)
                        .size(generalDimens.space_demi_large)
                )
            }

            Row {
                RoomRateCardContentRateDetail(
                    state,
                    Modifier.weight(ROOM_CARD_RATE_DETAIL_RADIO),
                    onMandatoryFeesDetailsSelected
                )
                RoomRateCardContentRateButton(
                    Modifier.weight(ROOM_CARD_RATE_BUTTON_RADIO),
                    onRoomSelected
                )
            }
        }

    }
}

@Composable
private fun RoomRateCardContentHeader(roomTypeDescription: String?, onRoomDetailsSelected: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onRoomDetailsSelected)
            .padding(generalDimens.space_large)
    ) {
        roomTypeDescription?.let {
            Text(
                text = roomTypeDescription,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(end = 8.dp)
            )
        }
        TextButton(
            label = stringResource(R.string.ROOM_DETAILS_HEADER),
            modifier = Modifier.padding(top = generalDimens.space_medium),
            rightIcon = R.drawable.ic_right_arrow_10,
            labelColor = colors.iconDefault,
            padding = PaddingValues(0.dp)
        ) {
            onRoomDetailsSelected()
        }
    }
}

@Composable
private fun RoomRateCardContentRateDetail(
    state: RoomRateTileItemState?,
    modifier: Modifier = Modifier,
    onMandatoryFeesDetailsSelected: () -> Unit = {}
) {
    Column(modifier = modifier) {
        RoomCardRatePrimaryPrice(state)
        RoomCardRateSecondaryPrice(state)
        RoomCardRateAlternatePrice(state)
        RoomCardContentTaxAndFees(state, onMandatoryFeesDetailsSelected)
    }
}

@Composable
private fun RoomCardRatePrimaryPrice(state: RoomRateTileItemState?) {
    Row {
        state?.getFormattedRate(
            stringResource(R.string.DECIMAL_FORMAT_BIG_NUMBERS),
            state.primaryPrice,
            state.primaryCurrencySymbol
        ).nullIfEmpty()?.let {
            Text(
                text = it,
                type = Text.Type.PRICE,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier.alignByBaseline()
            )
        }
        state?.primaryCurrency?.let {
            Text(
                text = it,
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(start = generalDimens.space_small)
                    .alignByBaseline()
            )
        }
    }
}

@Composable
private fun RoomCardRateSecondaryPrice(state: RoomRateTileItemState?) {
    Row {
        state?.getFormattedSecondaryRate(
            stringResource(R.string.DECIMAL_FORMAT_BIG_NUMBERS),
            state.secondaryPrice
        ).nullIfEmpty()?.let {
            Text(
                text = it,
                type = Text.Type.PRICE,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier.alignByBaseline()
            )
        }
        state?.secondaryCurrency?.let {
            Text(
                text = it,
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(start = generalDimens.space_small)
                    .alignByBaseline()
            )
        }
    }
}

@Composable
private fun RoomCardRateAlternatePrice(state: RoomRateTileItemState?) {
    Row {
        state?.getFormattedRate(
            stringResource(R.string.DECIMAL_FORMAT_BIG_NUMBERS),
            state.alternatePrice,
            state.alternateCurrencySymbol
        ).nullIfEmpty()?.let {
            Text(
                text = it,
                type = Text.Type.PRICE,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .padding(top = generalDimens.space_large)
                    .alignByBaseline()
            )
        }
        state?.alternateCurrency?.let {
            Text(
                text = it,
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .padding(start = generalDimens.space_small)
                    .alignByBaseline()
            )
        }
    }
}

@Composable
private fun RoomCardContentTaxAndFees(
    state: RoomRateTileItemState?,
    onMandatoryFeesDetailsSelected: () -> Unit
) {
    state?.mandatoryFeeDescription.nullIfEmpty()?.let {
        val mandatoryFeeClickable = state?.mandatoryFeesLabelClickable.getOrFalse()
        Text(
            text = it,
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            modifier = Modifier
                .padding(top = generalDimens.space_small)
                .clickable(enabled = mandatoryFeeClickable) {
                    onMandatoryFeesDetailsSelected()
                },
            textDecoration = if (mandatoryFeeClickable) TextDecoration.Underline else TextDecoration.None,
            colorType = Text.ColorType.ALTERNATE,
            maxLines = 2,
        )
    }
    if (state?.shouldDisplayFullPrice.getOrFalse()) {
        Text(
            text = stringResource(R.string.FULL_PRICE_DISPLAY_LABEL),
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            modifier = Modifier.padding(top = generalDimens.space_small),
            colorType = Text.ColorType.ALTERNATE,
            maxLines = 2,
        )
    }
}

@Composable
private fun RoomRateCardContentRateButton(modifier: Modifier = Modifier, onRoomSelected: () -> Unit = {}) {
    Box(modifier = modifier) {
        PrimaryButton(
            label = stringResource(R.string.GROUP_RESERVATION_BOOK_CTA),
            type = PrimaryButton.Type.SMALL,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            onRoomSelected()
        }
    }
}

@Composable
private fun RoomRateCardCarousel(
    galleryTileItems: List<RoomGalleryTileComposeItem>,
    modifier: Modifier = Modifier,
    roomTypeLowestRate: RoomTypeLowestRate?,
    onGalleryImageClick: (RoomTypeLowestRate?, RoomGalleryTileComposeItem) -> Unit
) {
    Box(modifier = modifier) {
        var startPosition by rememberSaveable { mutableIntStateOf(0) }
        val pagerState = rememberPagerState(startPosition, pageCount = { galleryTileItems.size })
        LaunchedEffect(pagerState) {
            snapshotFlow { pagerState.layoutInfo }
                .collect { layoutInfo ->
                    startPosition = findFirstCompletelyVisibleItem(layoutInfo) ?: startPosition
                }
        }
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            beyondViewportPageCount = 2
        ) { page ->
            DynamicImage(
                url = galleryTileItems[page].imageURL,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { onGalleryImageClick(roomTypeLowestRate, galleryTileItems[page]) },
                contentDescription = galleryTileItems[page].contentDescription(),
                loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                errorDrawable = R.drawable.default_image_blank_10,
                contentScale = ContentScale.Crop
            )
        }

        if (galleryTileItems.size > 1) {
            CarouselIndicator(
                itemCount = galleryTileItems.size,
                maximumIndicatorCount = 5,
                startPosition = startPosition,
                pagerState = pagerState,
                modifier = Modifier
                    .padding(bottom = generalDimens.space_large)
                    .align(Alignment.BottomCenter),
            )
        }
    }
}

private fun findFirstCompletelyVisibleItem(layoutInfo: PagerLayoutInfo): Int? {
    val viewPortStart = layoutInfo.viewportStartOffset
    val viewPortEnd = layoutInfo.viewportEndOffset
    return layoutInfo.visiblePagesInfo.firstOrNull { pageInfo ->
        pageInfo.offset >= viewPortStart && pageInfo.offset + layoutInfo.pageSize <= viewPortEnd
    }?.index
}

@Preview(showBackground = true)
@Composable
private fun RoomRateCardRateContentPreview() {
    BonvoyTheme {
        RoomRateCardRateContent(
            state = RoomRateTileItemState(
                galleryTileItems = listOf(
                    RoomGalleryTileComposeItem(
                        imageURL = "imageUrl",
                    )
                ),
                primaryPrice = 256.89,
                primaryCurrencySymbol = "$",
                primaryCurrency = "USD / Night",
                secondaryPrice = 8500.30,
                secondaryCurrency = "Points / Stay",
                alternatePrice = 212.5,
                alternateCurrencySymbol = "$",
                alternateCurrency = "USD / Night",
                mandatoryFeeDescription = "Includes 55 USD Resort Fee",
                shouldDisplayFullPrice = true,
                bannerTitle = "2 Rooms Left",
                bannerIconResId = R.drawable.icon_dining_10,
                roomTypeIds = emptyList()
            ),
            roomTypeDescription = "Oceanview Suite, 1 King Bed, Terrace Level",
            modifier = Modifier
                .fillMaxWidth()
                .padding(generalDimens.space_large),
        )
    }
}

@Preview
@Composable
private fun RoomRateCardCarouselPreview() {
    BonvoyTheme {
        RoomRateCardCarousel(
            galleryTileItems = listOf(
                RoomGalleryTileComposeItem(
                    imageURL = "imageUrl",
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ROOM_CARD_CAROUSEL_RATIO)
                .heightIn(min = 218.dp),
            roomTypeLowestRate = null,
            onGalleryImageClick = { _, _ -> }
        )
    }
}
