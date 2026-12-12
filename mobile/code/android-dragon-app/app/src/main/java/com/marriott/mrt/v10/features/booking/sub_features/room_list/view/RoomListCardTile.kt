package com.marriott.mrt.v10.features.booking.sub_features.room_list.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerLayoutInfo
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.LabelOverlay
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomTileItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items.RoomTileItemState
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListIntent
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

private const val ROOM_CARD_CAROUSEL_RATIO = 1.5f
private const val ROOM_CARD_RATE_DETAIL_RADIO = 0.55f
private const val ROOM_CARD_RATE_BUTTON_RADIO = 0.45f

@Composable
fun RoomListCardTile(
    item: RoomTileItem,
    processIntent: (RoomListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    val roomTileItemState = item.viewState

    Card(
        type = Card.Type.TYPE_1,
        modifier = modifier
            .fillMaxWidth()
            .padding(generalDimens.space_large)
    ) {
        RoomCardCarousel(
            roomTypeLowestRate = item.roomTypeLowestRate,
            galleryTileItems = roomTileItemState.galleryTileItems,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ROOM_CARD_CAROUSEL_RATIO)
                .heightIn(min = 218.dp),
            bannerTitle = roomTileItemState.bannerTitle,
            bannerIconResId = roomTileItemState.bannerIconResId,
            processIntent = processIntent,
        )
        RoomCardRateContent(
            item = item,
            modifier = Modifier
                .fillMaxWidth()
                .padding(generalDimens.space_large),
            processIntent = processIntent,
        )
    }
}

@Composable
private fun RoomCardRateContent(
    item: RoomTileItem,
    processIntent: (RoomListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        RoomCardContentHeader(
            item = item,
            processIntent = processIntent,
        )

        Divider(Modifier.padding(vertical = generalDimens.space_large))
        Row {
            RoomCardContentRateDetail(
                state = item.viewState,
                modifier = Modifier.weight(ROOM_CARD_RATE_DETAIL_RADIO),
                processIntent = processIntent,
            )
            RoomCardContentRateButton(
                roomTypeLowestRate = item.roomTypeLowestRate,
                modifier = Modifier.weight(ROOM_CARD_RATE_BUTTON_RADIO),
                processIntent = processIntent,
            )
        }

        val bottomBannerLabel = item.viewState.bottomBannerLabel
        if (bottomBannerLabel != null) {
            SpecialRatesBottomBanner(bottomBannerLabel)
        }
    }
}

@Composable
private fun SpecialRatesBottomBanner(label: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_large),
    ) {
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(percent = 50))
                .background(color = colors.bonvoyWhite)
                .border(
                    width = 1.dp,
                    color = Color.Black.copy(alpha = 0.1f),
                    shape = RoundedCornerShape(percent = 50)
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_tag_10),
                contentDescription = null,
                modifier = Modifier
                    .padding(start = generalDimens.space_small)
                    .padding(all = generalDimens.space_small)
                    .size(generalDimens.space_demi_large),
                tint = colors.alternateText
            )
            Text(
                text = label,
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.CUSTOM(colors.alternateText),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(
                    top = generalDimens.space_small,
                    bottom = generalDimens.space_small,
                    end = generalDimens.space_medium
                )
            )
        }
    }
}

@Composable
private fun RoomCardContentHeader(
    item: RoomTileItem,
    processIntent: (RoomListIntent) -> Unit,
) {
    item.roomTypeDescription?.let {
        Text(
            text = it,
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
        labelColor = colors.iconDefault
    ) {
        processIntent(RoomListIntent.OnRoomDetailsSelected(item.roomModel))
    }
}

@Composable
private fun RoomCardContentRateDetail(
    state: RoomTileItemState?,
    modifier: Modifier = Modifier,
    processIntent: (RoomListIntent) -> Unit,
) {
    Column(modifier = modifier) {
        RoomCardRatePrimaryPrice(state)
        RoomCardRateSecondaryPrice(state)
        RoomCardRateAlternatePrice(state)
        RoomCardContentTaxAndFees(
            state = state,
            processIntent = processIntent,
        )
        RoomCardRateTotalPrice(state)
    }
}

@Composable
private fun RoomCardRatePrimaryPrice(state: RoomTileItemState?) {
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
private fun RoomCardRateSecondaryPrice(state: RoomTileItemState?) {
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
private fun RoomCardRateAlternatePrice(state: RoomTileItemState?) {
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
    state: RoomTileItemState?,
    processIntent: (RoomListIntent) -> Unit,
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
                    processIntent(RoomListIntent.OnMandatoryFeesDetailsSelected)
                },
            textDecoration = if (mandatoryFeeClickable) TextDecoration.Underline else TextDecoration.None,
            colorType = Text.ColorType.ALTERNATE,
            maxLines = 2,
        )
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (state?.hasOffer == true) {
            Text(
                text = stringResource(R.string.RLM_MBOP_OFFER_PRICE_LABEL),
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                modifier = Modifier.padding(top = generalDimens.space_small, end = generalDimens.space_small),
                colorType = Text.ColorType.CUSTOM(colors.attentionText),
                maxLines = 1,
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
}

@Composable
private fun RoomCardRateTotalPrice(state: RoomTileItemState?) {
    if (state?.grandTotalLabelPart.nullIfEmpty() != null || state?.grandTotalPricePart.nullIfEmpty() != null) {
        Row(
            modifier = Modifier.padding(top = generalDimens.space_demi_large),
        ) {
            Text(
                text = state?.grandTotalLabelPart.orEmpty(),
                type = Text.Type.PRICE_CURRENCY_CN,
                textSize = Text.Size.SMALL,
                modifier = Modifier.alignByBaseline()
            )
            Text(
                text = state?.grandTotalPricePart.orEmpty(),
                type = Text.Type.PRICE_CURRENCY,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .padding(start = 4.dp)
                    .alignByBaseline()
            )
        }
    }
}

@Composable
private fun RoomCardContentRateButton(
    roomTypeLowestRate: RoomTypeLowestRate,
    modifier: Modifier = Modifier,
    processIntent: (RoomListIntent) -> Unit,
) {
    Box(modifier = modifier) {
        PrimaryButton(
            label = stringResource(R.string.ROOM_LIST_VIEW_RATES),
            type = PrimaryButton.Type.SMALL,
            modifier = Modifier.align(Alignment.TopEnd)
        ) {
            processIntent(RoomListIntent.OnRoomSelected(roomTypeLowestRate))
        }
    }
}

@Composable
private fun RoomCardCarousel(
    roomTypeLowestRate: RoomTypeLowestRate,
    galleryTileItems: List<RoomGalleryTileComposeItem>,
    processIntent: (RoomListIntent) -> Unit,
    modifier: Modifier = Modifier,
    bannerTitle: String? = null,
    bannerIconResId: Int? = null,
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
            beyondViewportPageCount = 1,
        ) { page ->
            DynamicImage(
                url = galleryTileItems[page].imageURL,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        processIntent(RoomListIntent.OnRoomPicClicked(roomTypeLowestRate))
                    },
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
        BannerText(bannerTitle, bannerIconResId)
    }
}

private fun findFirstCompletelyVisibleItem(layoutInfo: PagerLayoutInfo): Int? {
    val viewPortStart = layoutInfo.viewportStartOffset
    val viewPortEnd = layoutInfo.viewportEndOffset
    return layoutInfo.visiblePagesInfo.firstOrNull { pageInfo ->
        pageInfo.offset >= viewPortStart && pageInfo.offset + layoutInfo.pageSize <= viewPortEnd
    }?.index
}

@Composable
private fun BannerText(bannerTitle: String?, bannerIconResId: Int?) {
    bannerTitle?.let {
        LabelOverlay(
            text = it,
            modifier = Modifier.padding(
                start = generalDimens.space_large,
                top = generalDimens.space_large
            ),
            iconStart = bannerIconResId?.let { res -> painterResource(res) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RoomCardRateContentPreview() {
    BonvoyTheme {
        RoomCardRateContent(
            item = RoomTileItem(
                mandatoryFeeLabel = "",
                roomTypeLowestRate = RoomTypeLowestRate(
                    roomProducts = emptyList(),
                    offerCode = "",
                ),
                mandatoryFeeTooltipFFEnabled = true,
                isLuxuryHotel = true,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(generalDimens.space_large),
            processIntent = {},
        )
    }
}

@Preview
@Composable
private fun RoomCardCarouselPreview() {
    BonvoyTheme {
        RoomCardCarousel(
            roomTypeLowestRate = RoomTypeLowestRate(
                roomProducts = emptyList(),
                offerCode = "",
            ),
            galleryTileItems = listOf(
                RoomGalleryTileComposeItem(
                    imageURL = "imageUrl",
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(ROOM_CARD_CAROUSEL_RATIO)
                .heightIn(min = 218.dp),
            bannerTitle = "2 Rooms Left",
            bannerIconResId = R.drawable.icon_dining_10,
            processIntent = {},
        )
    }
}

@MrtPreview
@Composable
private fun RoomCardContentPreview() {
    BonvoyTheme {
        RoomCardContentRateDetail(
            state = RoomTileItemState(
                shouldDisplayFullPrice = true,
                primaryPrice = 1100.5,
                primaryCurrencySymbol = "$",
                primaryCurrency = "USD",
                secondaryPrice = 31500.0,
                secondaryCurrency = "积分/住宿",
                alternatePrice = 3001.0,
                alternateCurrencySymbol = "$",
                alternateCurrency = "USD/晚",
                mandatoryFeeDescription = "mandatory fee",
                roomTypeDescription = "大床房",
                roomContentDescription = "1张 大床房",
                roomDetailsButtonContentDescription = "",
                viewRatesButtonContentDescription = "",
                bannerTitle = null,
                bannerIconResId = null,
                mandatoryFeeTooltipFFEnabled = true,
                taxesAndFeesContentDescription = "包含税费",
                hideTaxesAndFeesAccessibilityRole = false,
                grandTotalLabelPart = "2间含税总价",
                grandTotalPricePart = "¥5,666",
                showMandatoryFeeClickableView = false,
                roomTypeIds = emptyList(),
                showMandatoryFeesLabel = true,
                mandatoryFeesLabelClickable = true,
                galleryTileItems = emptyList(),
                hasOffer = true
            ),
            modifier = Modifier.fillMaxWidth(),
            processIntent = {}
        )
    }
}

@MrtPreview
@Composable
private fun SpecialRatesBottomBannerPreview() {
    BonvoyTheme {
        Column {
            SpecialRatesBottomBanner("EXPLORE FRIENDS RATE 可用")
            SpecialRatesBottomBanner("2 个特别房价可用")
            Spacer(Modifier.height(generalDimens.space_large))
        }
    }
}
