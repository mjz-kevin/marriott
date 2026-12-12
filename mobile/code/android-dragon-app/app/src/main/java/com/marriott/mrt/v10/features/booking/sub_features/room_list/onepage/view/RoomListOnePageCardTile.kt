package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.TweenSpec
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerLayoutInfo
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInWindow
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.extension.noRippleClickable
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.LowestRateDisplayType
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomTileItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomTileItemState
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomTileDisplayMode
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import java.text.DecimalFormat

private val ROOM_LIST_ONE_PAGE_CAROUSEL_HEIGHT = 160.dp
private const val ROOM_LIST_ONE_PAGE_EXPAND_TOGGLE_COLLAPSED_ROTATION = 0f
private const val ROOM_LIST_ONE_PAGE_EXPAND_TOGGLE_EXPANDED_ROTATION = 180f
private val ROOM_LIST_ONE_PAGE_EXPAND_TOGGLE_SIZE = 32.dp
private val ROOM_LIST_ONE_PAGE_EXPAND_TOGGLE_ICON_SIZE = 16.dp
private val ROOM_CARD_OFFER_AND_SPECIAL_RATES_TOP_PADDING = 12.dp
private val ROOM_LIST_ONE_PAGE_MULTI_RATE_RATE_LIST_TOP_OFFSET = 48.dp
private const val ROOM_CARD_EXPAND_ANIMATION_DURATION_MS = 300
private val previewRoomListProcessIntent: (RoomListIntent) -> Unit = {}

internal fun <T> roomCardExpandAnimationSpec(): TweenSpec<T> = tween(
    durationMillis = ROOM_CARD_EXPAND_ANIMATION_DURATION_MS,
    easing = LinearOutSlowInEasing,
)

private fun roomCardRatesFadeExpandEnter(): EnterTransition =
    fadeIn(animationSpec = roomCardExpandAnimationSpec()) +
        expandVertically(
            animationSpec = roomCardExpandAnimationSpec(),
            expandFrom = Alignment.Top,
        )

private fun roomCardRatesFadeShrinkExit(): ExitTransition =
    fadeOut(animationSpec = roomCardExpandAnimationSpec()) +
        shrinkVertically(
            animationSpec = roomCardExpandAnimationSpec(),
            shrinkTowards = Alignment.Top,
        )

@Composable
fun RoomListOnePageRoomCardTile(
    item: RoomTileItem,
    processIntent: (RoomListIntent) -> Unit,
    onToggleRatesExpanded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val roomTileItemState = item.viewState
    val roomTypeId = item.roomTypeLowestRate.roomTypeId.orEmpty()
    val roomType = item.roomTypeDescription

    Card(
        type = Card.Type.TYPE_1,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_large)
            .padding(horizontal = generalDimens.space_large)
            .trackRoomExposureWhenResumed(
                roomTypeId = roomTypeId,
                roomType = roomType,
                processIntent = processIntent,
            ),
    ) {
        Column {
            RoomListOnePageRoomCardCarousel(
                roomTypeLowestRate = item.roomTypeLowestRate,
                galleryTileItems = roomTileItemState.galleryTileItems,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ROOM_LIST_ONE_PAGE_CAROUSEL_HEIGHT),
                processIntent = processIntent,
            )
            RoomListOnePageRoomCardRateContent(
                item = item,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = generalDimens.space_large),
                processIntent = processIntent,
                onToggleRatesExpanded = onToggleRatesExpanded,
            )
        }
    }
}

@Composable
private fun RoomListOnePageRoomCardRateContent(
    item: RoomTileItem,
    processIntent: (RoomListIntent) -> Unit,
    onToggleRatesExpanded: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state = item.viewState

    Column(modifier = modifier) {
        RoomListOnePageRoomCardHeader(
            item = item,
            processIntent = processIntent,
        )

        if (!state.isSingleRateRoom) {
            RoomListOnePageMultiRateExpandableSection(
                item = item,
                state = state,
                processIntent = processIntent,
                onToggleRatesExpanded = onToggleRatesExpanded,
            )
        } else {
            RoomListOnePageSingleRateCardContent(
                item = item,
                processIntent = processIntent,
            )
        }
    }
}

@Composable
private fun RoomListOnePageMultiRateExpandableSection(
    item: RoomTileItem,
    state: RoomTileItemState,
    processIntent: (RoomListIntent) -> Unit,
    onToggleRatesExpanded: () -> Unit,
) {
    val isExpanded = state.isRatesExpanded
    val expandTransition = updateTransition(targetState = isExpanded, label = "roomCardRatesExpand")

    val rateDetailAlpha by expandTransition.animateFloat(
        transitionSpec = { roomCardExpandAnimationSpec() },
        label = "rateDetailAlpha",
    ) { expanded ->
        if (expanded) 0f else 1f
    }

    Box(modifier = Modifier.fillMaxWidth()) {
        RoomListOnePageMultiRateExpandableHeaderSection(
            expandTransition = expandTransition,
            item = item,
            state = state,
            rateDetailAlpha = rateDetailAlpha,
            onToggleRatesExpanded = onToggleRatesExpanded,
        )
        Box(modifier = Modifier.padding(top = ROOM_LIST_ONE_PAGE_MULTI_RATE_RATE_LIST_TOP_OFFSET)) {
            RoomListOnePageMultiRateExpandableRateListSection(
                expandTransition = expandTransition,
                item = item,
                processIntent = processIntent,
            )
        }
    }
}

@Composable
private fun RoomListOnePageMultiRateExpandableHeaderSection(
    expandTransition: Transition<Boolean>,
    item: RoomTileItem,
    state: RoomTileItemState,
    rateDetailAlpha: Float,
    onToggleRatesExpanded: () -> Unit,
) {
    val isRateDetailVisible = rateDetailAlpha > 0f || !state.isRatesExpanded

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_large)
    ) {
        expandTransition.AnimatedVisibility(
            visible = { expanded -> !expanded },
            enter = roomCardRatesFadeExpandEnter(),
            exit = roomCardRatesFadeShrinkExit(),
        ) {
            RoomListOnePageRoomCardOfferAndSpecialRatesRow(
                state = state,
                label = state.bottomBannerLabel,
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_large)
                .noRippleClickable(onClick = onToggleRatesExpanded),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.Top,
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                if (isRateDetailVisible) {
                    RoomListOnePageRoomCardContentRateDetail(
                        state = state,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .fillMaxWidth()
                            .graphicsLayer { alpha = rateDetailAlpha },
                    )
                }
            }
            RoomListOnePageExpandToggle(
                modifier = Modifier
                    .onGloballyPositioned { coordinates ->
                        item.updateExpandToggleTopInWindow(coordinates.positionInWindow().y)
                    },
                isExpanded = state.isRatesExpanded,
            )
        }
    }
}

@Composable
private fun RoomListOnePageMultiRateExpandableRateListSection(
    expandTransition: Transition<Boolean>,
    item: RoomTileItem,
    processIntent: (RoomListIntent) -> Unit,
) {
    expandTransition.AnimatedVisibility(
        visible = { expanded -> expanded },
        enter = roomCardRatesFadeExpandEnter(),
        exit = roomCardRatesFadeShrinkExit(),
    ) {
        if (item.viewState.areInlineRatesLoaded) {
            OnePageRateListContent(
                items = item.viewState.inlineRateItems,
                processIntent = processIntent,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun RoomListOnePageRoomCardCarousel(
    roomTypeLowestRate: RoomTypeLowestRate,
    galleryTileItems: List<RoomGalleryTileComposeItem>,
    processIntent: (RoomListIntent) -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier) {
        val previewGalleryItem = galleryTileItems.firstOrNull() ?: RoomGalleryTileComposeItem("")
        if (LocalInspectionMode.current) {
            DynamicImage(
                url = previewGalleryItem.imageURL,
                modifier = Modifier
                    .fillMaxSize()
                    .clickable {
                        processIntent(
                            RoomListIntent.OnRoomPicClicked(
                                roomType = roomTypeLowestRate.roomTypeId,
                                roomDescription = roomTypeLowestRate.roomDescription,
                                imageUrl = previewGalleryItem.imageURL,
                            )
                        )
                    },
                contentDescription = previewGalleryItem.contentDescription(),
                loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                errorDrawable = R.drawable.default_image_blank_10,
                contentScale = ContentScale.Crop,
            )
        } else {
            var startPosition by rememberSaveable { mutableIntStateOf(0) }
            val pagerState = rememberPagerState(startPosition, pageCount = { galleryTileItems.size.coerceAtLeast(1) })
            LaunchedEffect(pagerState) {
                snapshotFlow { pagerState.layoutInfo }.collect { layoutInfo ->
                    startPosition = findRoomListOnePageFirstCompletelyVisibleItem(layoutInfo) ?: startPosition
                }
            }
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize(),
                beyondViewportPageCount = 1
            ) { page ->
                val galleryItem = galleryTileItems.getOrElse(page) { RoomGalleryTileComposeItem("") }
                DynamicImage(
                    url = galleryItem.imageURL,
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            processIntent(
                                RoomListIntent.OnRoomPicClicked(
                                    roomType = roomTypeLowestRate.roomTypeId,
                                    roomDescription = roomTypeLowestRate.roomDescription,
                                    imageUrl = galleryItem.imageURL,
                                )
                            )
                        },
                    contentDescription = galleryItem.contentDescription(),
                    loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                    errorDrawable = R.drawable.default_image_blank_10,
                    contentScale = ContentScale.Crop,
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
}

@Composable
private fun RoomListOnePageRoomCardHeader(
    item: RoomTileItem,
    processIntent: (RoomListIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_large)
            .noRippleClickable {
                processIntent(RoomListIntent.OnRoomDetailsSelected(item.roomModel))
            },
    ) {
        item.roomTypeDescription?.let {
            Text(
                text = it,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier.padding(end = generalDimens.space_small),
            )
        }
        TextButton(
            label = stringResource(R.string.ROOM_DETAILS_HEADER),
            padding = PaddingValues(0.dp),
            modifier = Modifier.padding(top = generalDimens.space_medium),
            rightIcon = R.drawable.ic_right_arrow_10,
            labelColor = colors.iconDefault,
            action = null,
        )
    }
}

@Composable
private fun RoomListOnePageRoomCardOfferAndSpecialRatesRow(
    state: RoomTileItemState?,
    label: String?,
    modifier: Modifier = Modifier,
) {
    val showOfferChip = state?.hasOffer == true
    val showSpecialRatesLabel = label != null
    val showLeadingContent = showOfferChip || showSpecialRatesLabel

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = ROOM_CARD_OFFER_AND_SPECIAL_RATES_TOP_PADDING),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (showOfferChip) {
            OnePageOfferTag()
        }
        if (showOfferChip && showSpecialRatesLabel) {
            Spacer(modifier = Modifier.width(generalDimens.space_small))
        }
        if (showSpecialRatesLabel) {
            RoomListOnePageRoomCardSpecialRatesLabel(label = label.orEmpty())
        }
        if (showLeadingContent) {
            Spacer(modifier = Modifier.width(generalDimens.space_medium))
        }
        HorizontalDivider(
            modifier = Modifier.fillMaxWidth(),
            color = colors.divider,
        )
    }
}

@Composable
private fun RoomListOnePageRoomCardSpecialRatesLabel(label: String) {
    Text(
        text = label,
        type = Text.Type.LABEL,
        textSize = Text.Size.X_SMALL,
        colorType = Text.ColorType.CUSTOM(colors.alternateText),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .clip(RoundedCornerShape(generalDimens.border_radius_xs))
            .background(colors.iconAlt.copy(alpha = 0.1f))
            .padding(generalDimens.space_small),
    )
}

@Composable
private fun RoomListOnePageRoomCardContentRateDetail(
    state: RoomTileItemState?,
    modifier: Modifier = Modifier,
) {
    if (state == null) return

    val decimalFormat = stringResource(R.string.DECIMAL_FORMAT_BIG_NUMBERS)
    val startingFromSuffix = stringResource(R.string.RLM_LOWEST_RATE_STARTING_FROM_SUFFIX)
    val showStartingFrom = state.shouldShowStartingFrom

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(end = 8.dp),
        horizontalAlignment = Alignment.End,
    ) {
        when (state.lowestRateDisplayType) {
            LowestRateDisplayType.CASH -> {
                RoomListOnePageLowestCashRateLine(
                    state = state,
                    decimalFormat = decimalFormat,
                    startingFromSuffix = startingFromSuffix,
                    showStartingFrom = showStartingFrom,
                )
            }

            LowestRateDisplayType.POINTS -> {
                RoomListOnePageLowestPointsRateLine(
                    state = state,
                    decimalFormat = decimalFormat,
                    startingFromSuffix = startingFromSuffix,
                    showStartingFrom = showStartingFrom,
                )
                RoomListOnePageRoomCardRateAlternatePrice(
                    state = state,
                    startingFromSuffix = startingFromSuffix,
                    showStartingFrom = state.shouldShowAlternateStartingFrom,
                )
            }

            LowestRateDisplayType.COMBINED -> {
                RoomListOnePageLowestCombinedRateBlock(
                    state = state,
                    decimalFormat = decimalFormat,
                    startingFromSuffix = startingFromSuffix,
                    showStartingFrom = showStartingFrom,
                )
            }
        }
        RoomListOnePageRoomCardContentTaxAndFees(
            state = state,
        )
    }
}

@Composable
private fun RoomListOnePageLowestCashRateLine(
    state: RoomTileItemState,
    decimalFormat: String,
    startingFromSuffix: String,
    showStartingFrom: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        state.getFormattedRate(
            decimalFormat,
            state.primaryPrice,
            state.primaryCurrencySymbol,
        ).nullIfEmpty()?.let {
            Text(
                text = it,
                type = Text.Type.PRICE,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier.alignByBaseline(),
            )
        }
        RoomListOnePageRateCurrencyLabel(
            label = buildString {
                state.primaryCurrency?.let { append(it) }
                if (showStartingFrom) append(startingFromSuffix)
            },
        )
    }
}

@Composable
private fun RoomListOnePageLowestPointsRateLine(
    state: RoomTileItemState,
    decimalFormat: String,
    startingFromSuffix: String,
    showStartingFrom: Boolean,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        state.getFormattedRate(
            decimalFormat,
            state.primaryPrice,
            currencySymbol = null,
        ).nullIfEmpty()?.let {
            Text(
                text = it,
                type = Text.Type.PRICE,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier.alignByBaseline(),
            )
        }
        RoomListOnePageRateCurrencyLabel(
            label = buildString {
                state.primaryCurrency?.let { append(it) }
                if (showStartingFrom) append(startingFromSuffix)
            },
        )
    }
}

@Composable
private fun RoomListOnePageLowestCombinedRateBlock(
    state: RoomTileItemState,
    decimalFormat: String,
    startingFromSuffix: String,
    showStartingFrom: Boolean,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.End,
    ) {
        buildCombinedRatePrimaryText(
            decimalFormat = decimalFormat,
            state = state,
        ).nullIfEmpty()?.let {
            Text(
                text = it,
                type = Text.Type.PRICE,
                textSize = Text.Size.MEDIUM,
                textAlign = TextAlign.End,
                modifier = Modifier.fillMaxWidth(),
            )
        }
        RoomListOnePageCombinedRateLabel(
            label = buildString {
                state.primaryCurrency?.let { append(it) }
                state.secondaryCurrency?.let { currency ->
                    if (isNotEmpty()) append("+")
                    append(currency)
                }
                if (showStartingFrom) append(startingFromSuffix)
            },
        )
    }
}

private fun buildCombinedRatePrimaryText(
    decimalFormat: String,
    state: RoomTileItemState,
): String? {
    val cashPart = state.getFormattedRate(
        decimalFormat,
        state.primaryPrice,
        state.primaryCurrencySymbol,
    )
    val pointsPart = state.secondaryPrice?.let {
        DecimalFormat(decimalFormat).format(it.toInt())
    }.orEmpty()
    return when {
        cashPart.isNotEmpty() && pointsPart.isNotEmpty() -> "$cashPart+$pointsPart"
        cashPart.isNotEmpty() -> cashPart
        pointsPart.isNotEmpty() -> pointsPart
        else -> null
    }
}

@Composable
private fun RowScope.RoomListOnePageRateCurrencyLabel(
    label: String,
) {
    if (label.isEmpty()) return
    Text(
        text = label,
        type = Text.Type.LABEL,
        textSize = Text.Size.X_SMALL,
        colorType = Text.ColorType.ALTERNATE,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = Modifier
            .padding(start = generalDimens.space_small)
            .alignByBaseline(),
    )
}

@Composable
private fun RoomListOnePageCombinedRateLabel(
    label: String,
) {
    if (label.isEmpty()) return
    Text(
        text = label,
        type = Text.Type.LABEL,
        textSize = Text.Size.X_SMALL,
        colorType = Text.ColorType.ALTERNATE,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        textAlign = TextAlign.End,
        modifier = Modifier.fillMaxWidth(),
    )
}

@Composable
private fun RoomListOnePageRoomCardRateAlternatePrice(
    state: RoomTileItemState?,
    startingFromSuffix: String = "",
    showStartingFrom: Boolean = false,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.End,
        verticalAlignment = Alignment.Top,
    ) {
        state?.getFormattedRate(
            stringResource(R.string.DECIMAL_FORMAT_BIG_NUMBERS),
            state.alternatePrice,
            state.alternateCurrencySymbol,
        ).nullIfEmpty()?.let {
            Text(
                text = it,
                type = Text.Type.PRICE,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .padding(top = generalDimens.space_medium)
                    .alignByBaseline(),
            )
        }
        state?.alternateCurrency?.let { currency ->
            RoomListOnePageRateCurrencyLabel(
                label = buildString {
                    append(currency)
                    if (showStartingFrom) append(startingFromSuffix)
                },
            )
        }
    }
}

@Composable
private fun RoomListOnePageRoomCardContentTaxAndFees(
    state: RoomTileItemState?,
) {
    when {
        state?.shouldDisplayFullPrice.getOrFalse() -> {
            Text(
                text = stringResource(R.string.FULL_PRICE_DISPLAY_LABEL),
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 1.dp),
                textAlign = TextAlign.End,
                colorType = Text.ColorType.ALTERNATE,
                maxLines = 2,
            )
        }

        state?.grandTotalLabelPart.nullIfEmpty() != null -> {
            RoomListOnePageGrandTotalLabel(
                labelPart = state?.grandTotalLabelPart.orEmpty(),
                pricePart = state?.grandTotalPricePart.orEmpty(),
            )
        }
    }
}

@Composable
private fun RoomListOnePageGrandTotalLabel(
    labelPart: String,
    pricePart: String,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 1.dp),
        horizontalArrangement = Arrangement.End,
    ) {
        if (labelPart.isNotEmpty()) {
            Text(
                text = labelPart,
                type = Text.Type.PRICE_CURRENCY_CN,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE,
                textAlign = TextAlign.End,
                modifier = Modifier.alignByBaseline()
            )
        }
        Text(
            modifier = Modifier
                .padding(start = 4.dp)
                .alignByBaseline(),
            text = pricePart,
            type = Text.Type.PRICE_CURRENCY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
private fun RoomListOnePageSingleRateCardContent(
    item: RoomTileItem,
    processIntent: (RoomListIntent) -> Unit,
) {
    if (item.viewState.areInlineRatesLoaded) {
        OnePageRateListContent(
            items = item.viewState.inlineRateItems,
            processIntent = processIntent,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
internal fun RoomListOnePageExpandToggle(
    isExpanded: Boolean,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val rotation = if (isExpanded) {
        ROOM_LIST_ONE_PAGE_EXPAND_TOGGLE_EXPANDED_ROTATION
    } else {
        ROOM_LIST_ONE_PAGE_EXPAND_TOGGLE_COLLAPSED_ROTATION
    }
    Box(
        modifier = modifier
            .size(ROOM_LIST_ONE_PAGE_EXPAND_TOGGLE_SIZE)
            .border(
                width = 1.dp,
                color = colors.actionBorder,
                shape = CircleShape,
            )
            .applyIf(onClick != null) {
                noRippleClickable(onClick = onClick!!)
            },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.arrow_down),
            contentDescription = null,
            tint = colors.iconDefault,
            modifier = Modifier
                .size(ROOM_LIST_ONE_PAGE_EXPAND_TOGGLE_ICON_SIZE)
                .graphicsLayer { rotationZ = rotation },
        )
    }
}

private fun findRoomListOnePageFirstCompletelyVisibleItem(layoutInfo: PagerLayoutInfo): Int? {
    val viewPortStart = layoutInfo.viewportStartOffset
    val viewPortEnd = layoutInfo.viewportEndOffset
    return layoutInfo.visiblePagesInfo.firstOrNull { pageInfo ->
        pageInfo.offset >= viewPortStart && pageInfo.offset + layoutInfo.pageSize <= viewPortEnd
    }?.index
}

private fun previewRoomProduct(roomTypeId: String = "preview-room-type"): RoomProductModel = RoomProductModel(
    roomTypeId = roomTypeId,
    name = "Room",
    description = null,
    inventoryTypeNames = emptyMap(),
    actualRoomsAvailable = null,
    isERSReservation = false,
    isRepresentativeRoom = false,
    productRates = emptyList(),
    attributes = emptyList(),
    numberAvailable = 0,
    primaryAttributeMetadata = null,
    sourceOfRate = null,
    startDate = "",
    endDate = "",
)

private fun previewRoomTileItemState(
    isRatesExpanded: Boolean = false,
    shouldDisplayFullPrice: Boolean = true,
    primaryPrice: Double? = 888.0,
    primaryCurrencySymbol: String? = "¥",
    primaryCurrency: String? = "CNY/晚",
    secondaryPrice: Double? = null,
    secondaryCurrency: String? = null,
    alternatePrice: Double? = null,
    alternateCurrencySymbol: String? = null,
    alternateCurrency: String? = null,
    mandatoryFeeDescription: String? = null,
    mandatoryFeesLabelClickable: Boolean = false,
    grandTotalLabelPart: String? = null,
    grandTotalPricePart: String? = null,
    nightlyPriceLabel: String? = null,
    lowestRateDisplayType: LowestRateDisplayType = LowestRateDisplayType.CASH,
    shouldShowStartingFrom: Boolean = false,
    hasOffer: Boolean = false,
    bottomBannerLabel: String? = "2 个特别房价可用",
    galleryTileItems: List<RoomGalleryTileComposeItem> = emptyList(),
    roomTypeDescription: String? = "豪华大床房",
): RoomTileItemState = RoomTileItemState(
    shouldDisplayFullPrice = shouldDisplayFullPrice,
    primaryPrice = primaryPrice,
    primaryCurrencySymbol = primaryCurrencySymbol,
    primaryCurrency = primaryCurrency,
    secondaryPrice = secondaryPrice,
    secondaryCurrency = secondaryCurrency,
    alternatePrice = alternatePrice,
    alternateCurrencySymbol = alternateCurrencySymbol,
    alternateCurrency = alternateCurrency,
    mandatoryFeeDescription = mandatoryFeeDescription,
    mandatoryFeesLabelClickable = mandatoryFeesLabelClickable,
    roomTypeDescription = roomTypeDescription,
    bottomBannerLabel = bottomBannerLabel,
    roomTypeIds = listOf("preview-room-type"),
    isRatesExpanded = isRatesExpanded,
    grandTotalLabelPart = grandTotalLabelPart,
    grandTotalPricePart = grandTotalPricePart,
    nightlyPriceLabel = nightlyPriceLabel,
    lowestRateDisplayType = lowestRateDisplayType,
    shouldShowStartingFrom = shouldShowStartingFrom,
    hasOffer = hasOffer,
    galleryTileItems = galleryTileItems,
)

private fun previewRoomListOnePageRoomCardRateState(
    primaryPrice: Double? = null,
    primaryCurrencySymbol: String? = null,
    primaryCurrency: String? = null,
    secondaryPrice: Double? = null,
    secondaryCurrency: String? = null,
    alternatePrice: Double? = null,
    alternateCurrencySymbol: String? = null,
    alternateCurrency: String? = null,
    mandatoryFeeDescription: String? = null,
    mandatoryFeesLabelClickable: Boolean = false,
    shouldDisplayFullPrice: Boolean = false,
    grandTotalLabelPart: String? = null,
    grandTotalPricePart: String? = null,
    nightlyPriceLabel: String? = null,
    lowestRateDisplayType: LowestRateDisplayType = LowestRateDisplayType.CASH,
    shouldShowStartingFrom: Boolean = false,
): RoomTileItemState = RoomTileItemState(
    roomTypeIds = listOf("preview-room-type"),
    primaryPrice = primaryPrice,
    primaryCurrencySymbol = primaryCurrencySymbol,
    primaryCurrency = primaryCurrency,
    secondaryPrice = secondaryPrice,
    secondaryCurrency = secondaryCurrency,
    alternatePrice = alternatePrice,
    alternateCurrencySymbol = alternateCurrencySymbol,
    alternateCurrency = alternateCurrency,
    mandatoryFeeDescription = mandatoryFeeDescription,
    mandatoryFeesLabelClickable = mandatoryFeesLabelClickable,
    shouldDisplayFullPrice = shouldDisplayFullPrice,
    grandTotalLabelPart = grandTotalLabelPart,
    grandTotalPricePart = grandTotalPricePart,
    nightlyPriceLabel = nightlyPriceLabel,
    lowestRateDisplayType = lowestRateDisplayType,
    shouldShowStartingFrom = shouldShowStartingFrom,
)

private fun previewRoomTileItem(
    isRatesExpanded: Boolean = false,
    isMultiRate: Boolean = false,
    shouldDisplayFullPrice: Boolean = true,
    primaryPrice: Double? = 888.0,
    primaryCurrencySymbol: String? = "¥",
    primaryCurrency: String? = "CNY/晚",
    secondaryPrice: Double? = null,
    secondaryCurrency: String? = null,
    alternatePrice: Double? = null,
    alternateCurrencySymbol: String? = null,
    alternateCurrency: String? = null,
    mandatoryFeeDescription: String? = null,
    mandatoryFeesLabelClickable: Boolean = false,
    grandTotalLabelPart: String? = null,
    grandTotalPricePart: String? = null,
    nightlyPriceLabel: String? = null,
    lowestRateDisplayType: LowestRateDisplayType = LowestRateDisplayType.CASH,
    shouldShowStartingFrom: Boolean = false,
    hasOffer: Boolean = false,
    bottomBannerLabel: String? = "2 个特别房价可用",
    galleryTileItems: List<RoomGalleryTileComposeItem> = emptyList(),
    roomTypeDescription: String? = "豪华大床房",
): RoomTileItem {
    val roomProducts = if (isMultiRate) {
        listOf(previewRoomProduct("preview-room-type-1"), previewRoomProduct("preview-room-type-2"))
    } else {
        listOf(previewRoomProduct())
    }
    val item = RoomTileItem(
        mandatoryFeeLabel = null,
        roomTypeLowestRate = RoomTypeLowestRate(
            roomProducts = roomProducts,
            offerCode = "",
        ),
        mandatoryFeeTooltipFFEnabled = false,
        isLuxuryHotel = false,
        displayMode = RoomTileDisplayMode.ALL_ROOMS,
    )
    item.viewState = previewRoomTileItemState(
        isRatesExpanded = isRatesExpanded,
        shouldDisplayFullPrice = shouldDisplayFullPrice,
        primaryPrice = primaryPrice,
        primaryCurrencySymbol = primaryCurrencySymbol,
        primaryCurrency = primaryCurrency,
        secondaryPrice = secondaryPrice,
        secondaryCurrency = secondaryCurrency,
        alternatePrice = alternatePrice,
        alternateCurrencySymbol = alternateCurrencySymbol,
        alternateCurrency = alternateCurrency,
        mandatoryFeeDescription = mandatoryFeeDescription,
        mandatoryFeesLabelClickable = mandatoryFeesLabelClickable,
        grandTotalLabelPart = grandTotalLabelPart,
        grandTotalPricePart = grandTotalPricePart,
        nightlyPriceLabel = nightlyPriceLabel,
        lowestRateDisplayType = lowestRateDisplayType,
        shouldShowStartingFrom = shouldShowStartingFrom,
        hasOffer = hasOffer,
        bottomBannerLabel = bottomBannerLabel,
        galleryTileItems = galleryTileItems,
        roomTypeDescription = roomTypeDescription,
    )
    return item
}

private enum class PreviewPricingBranch {
    POINTS, CASH_PRICING, COMBINED_ONLY,
}

private enum class PreviewStayPattern(
    val numberOfRooms: Int,
    val numberOfNights: Int,
) {
    ONE_ROOM_ONE_NIGHT(
        numberOfRooms = 1,
        numberOfNights = 1,
    ),
    THREE_ROOMS_ONE_NIGHT(
        numberOfRooms = 3,
        numberOfNights = 1,
    ),
    ONE_ROOM_THREE_NIGHTS(
        numberOfRooms = 1,
        numberOfNights = 3,
    ),
    THREE_ROOMS_THREE_NIGHTS(
        numberOfRooms = 3,
        numberOfNights = 3,
    ),
}

private fun previewStayGrandTotalLabel(stay: PreviewStayPattern): Pair<String, String>? = when (stay) {
    PreviewStayPattern.ONE_ROOM_ONE_NIGHT -> null
    PreviewStayPattern.THREE_ROOMS_ONE_NIGHT -> "3间含税总价" to "¥2,664"
    PreviewStayPattern.ONE_ROOM_THREE_NIGHTS -> "3 晚总价" to "¥2,664"
    PreviewStayPattern.THREE_ROOMS_THREE_NIGHTS -> "3间3晚含税总价" to "¥7,992"
}

private fun previewCurrencyUnit(stay: PreviewStayPattern): String =
    if (stay.numberOfRooms > 1) "CNY/间/晚" else "CNY/晚"

private fun previewNightlyPriceLabel(stay: PreviewStayPattern): String =
    if (stay.numberOfRooms > 1) "USD/间/晚" else "USD/晚"

private fun previewPricingBranchPreviewTitle(
    branch: PreviewPricingBranch,
    stay: PreviewStayPattern,
    showStartingFrom: Boolean = true,
    showAlternateStartingFrom: Boolean = showStartingFrom,
): String = when (branch) {
    PreviewPricingBranch.POINTS -> {
        val primary = if (showStartingFrom) "积分主价带「起」" else "积分主价无「起」"
        val alternate = if (showAlternateStartingFrom) "现金替代价带「起」" else "现金替代价无「起」"
        "① 纯积分价 · $primary · $alternate"
    }
    PreviewPricingBranch.CASH_PRICING -> "②/④ 纯现金（setCashPricing）"
    PreviewPricingBranch.COMBINED_ONLY -> "③ 仅组合价"
} + " · ${stay.numberOfRooms}间${stay.numberOfNights}晚" + if (showStartingFrom && branch != PreviewPricingBranch.POINTS) {
    " · 多起"
} else if (!showStartingFrom && branch != PreviewPricingBranch.POINTS) {
    " · 单率"
} else {
    ""
}

private fun previewPricingBranchScenarioNote(branch: PreviewPricingBranch): String? = when (branch) {
    PreviewPricingBranch.POINTS ->
        "积分主价看纯积分 rate 数量；现金替代价看 cash-only rate 数量（shouldShowAlternateStartingFrom）。"
    PreviewPricingBranch.CASH_PRICING ->
        "② 有组合价时优先纯现金；④ 仅纯现金。卡片 UI 相同，组合价不进列表卡。"
    else -> null
}

private fun previewPricingBranchState(
    branch: PreviewPricingBranch,
    stay: PreviewStayPattern,
    showStartingFrom: Boolean = true,
    showAlternateStartingFrom: Boolean = showStartingFrom,
): RoomTileItemState {
    val grandTotalParts = previewStayGrandTotalLabel(stay)
    val base = RoomTileItemState(
        roomTypeIds = listOf("preview-room-type"),
        shouldDisplayFullPrice = grandTotalParts == null,
        grandTotalLabelPart = grandTotalParts?.first,
        grandTotalPricePart = grandTotalParts?.second,
    )
    return when (branch) {
        PreviewPricingBranch.POINTS -> base.copy(
            lowestRateDisplayType = LowestRateDisplayType.POINTS,
            shouldShowStartingFrom = showStartingFrom,
            shouldShowAlternateStartingFrom = showAlternateStartingFrom,
            primaryPrice = 35_000.0,
            primaryCurrency = "积分/住宿",
            alternatePrice = 888.0,
            alternateCurrencySymbol = "¥",
            alternateCurrency = previewCurrencyUnit(stay),
        )

        PreviewPricingBranch.CASH_PRICING -> base.copy(
            lowestRateDisplayType = LowestRateDisplayType.CASH,
            shouldShowStartingFrom = showStartingFrom,
            primaryPrice = 888.0,
            primaryCurrencySymbol = "¥",
            primaryCurrency = previewCurrencyUnit(stay),
        )

        PreviewPricingBranch.COMBINED_ONLY -> base.copy(
            lowestRateDisplayType = LowestRateDisplayType.COMBINED,
            shouldShowStartingFrom = showStartingFrom,
            primaryPrice = 55.0,
            primaryCurrencySymbol = "$",
            primaryCurrency = "USD",
            secondaryPrice = 3_500.0,
            secondaryCurrency = "积分/住宿",
            nightlyPriceLabel = previewNightlyPriceLabel(stay),
        )
    }
}

@Composable
private fun PreviewPricingBranchRateDetail(
    branch: PreviewPricingBranch,
    stay: PreviewStayPattern,
    showStartingFrom: Boolean = true,
    showAlternateStartingFrom: Boolean = showStartingFrom,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(generalDimens.space_large),
    ) {
        Text(
            text = previewPricingBranchPreviewTitle(
                branch = branch,
                stay = stay,
                showStartingFrom = showStartingFrom,
                showAlternateStartingFrom = showAlternateStartingFrom,
            ),
            type = Text.Type.LABEL,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.ALTERNATE,
        )
        previewPricingBranchScenarioNote(branch)?.let { note ->
            Text(
                text = note,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.padding(top = generalDimens.space_small),
                maxLines = 3,
            )
        }
        RoomListOnePageRoomCardContentRateDetail(
            state = previewPricingBranchState(
                branch = branch,
                stay = stay,
                showStartingFrom = showStartingFrom,
                showAlternateStartingFrom = showAlternateStartingFrom,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_medium),
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailPointsStartingFromComparisonPreview() {
    BonvoyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(generalDimens.space_large),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_xlarge),
        ) {
            PreviewPricingBranchRateDetail(
                branch = PreviewPricingBranch.POINTS,
                stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
                showStartingFrom = true,
                showAlternateStartingFrom = true,
            )
            PreviewPricingBranchRateDetail(
                branch = PreviewPricingBranch.POINTS,
                stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
                showStartingFrom = true,
                showAlternateStartingFrom = false,
            )
            PreviewPricingBranchRateDetail(
                branch = PreviewPricingBranch.POINTS,
                stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
                showStartingFrom = false,
                showAlternateStartingFrom = false,
            )
        }
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardRateAlternatePriceStartingFromPreview() {
    val startingFromSuffix = stringResource(R.string.RLM_LOWEST_RATE_STARTING_FROM_SUFFIX)
    BonvoyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(generalDimens.space_large),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_large),
        ) {
            Text(
                text = "现金替代价 · 多起（cash-only rate > 1）",
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.fillMaxWidth(),
            )
            RoomListOnePageRoomCardRateAlternatePrice(
                state = previewPricingBranchState(
                    branch = PreviewPricingBranch.POINTS,
                    stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
                    showStartingFrom = false,
                    showAlternateStartingFrom = true,
                ),
                startingFromSuffix = startingFromSuffix,
                showStartingFrom = true,
            )
            Text(
                text = "现金替代价 · 单率（cash-only rate = 1）",
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.fillMaxWidth(),
            )
            RoomListOnePageRoomCardRateAlternatePrice(
                state = previewPricingBranchState(
                    branch = PreviewPricingBranch.POINTS,
                    stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
                    showStartingFrom = false,
                    showAlternateStartingFrom = false,
                ),
                startingFromSuffix = startingFromSuffix,
                showStartingFrom = false,
            )
        }
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailPoints1Room1NightPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.POINTS,
            stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailPoints3Rooms1NightPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.POINTS,
            stay = PreviewStayPattern.THREE_ROOMS_ONE_NIGHT,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailPoints1Room3NightsPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.POINTS,
            stay = PreviewStayPattern.ONE_ROOM_THREE_NIGHTS,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailPoints3Rooms3NightsPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.POINTS,
            stay = PreviewStayPattern.THREE_ROOMS_THREE_NIGHTS,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailCashPricing1Room1NightPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.CASH_PRICING,
            stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailCashPricing3Rooms1NightPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.CASH_PRICING,
            stay = PreviewStayPattern.THREE_ROOMS_ONE_NIGHT,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailCashPricing1Room3NightsPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.CASH_PRICING,
            stay = PreviewStayPattern.ONE_ROOM_THREE_NIGHTS,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailCashPricing3Rooms3NightsPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.CASH_PRICING,
            stay = PreviewStayPattern.THREE_ROOMS_THREE_NIGHTS,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailCombinedOnly1Room1NightPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.COMBINED_ONLY,
            stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailCombinedOnly3Rooms1NightPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.COMBINED_ONLY,
            stay = PreviewStayPattern.THREE_ROOMS_ONE_NIGHT,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailCombinedOnly1Room3NightsPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.COMBINED_ONLY,
            stay = PreviewStayPattern.ONE_ROOM_THREE_NIGHTS,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailCombinedOnly3Rooms3NightsPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.COMBINED_ONLY,
            stay = PreviewStayPattern.THREE_ROOMS_THREE_NIGHTS,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailCashOverCombinedSingleCashPreview() {
    BonvoyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(generalDimens.space_large),
        ) {
            Text(
                text = "② 现金+组合共存 · 1个纯现金 · 无「起」",
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
            )
            Text(
                text = "后端另有组合价；列表卡仅展示纯现金，组合价不计入「起」判定",
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
                modifier = Modifier.padding(top = generalDimens.space_small),
                maxLines = 3,
            )
            RoomListOnePageRoomCardContentRateDetail(
                state = previewRoomListOnePageRoomCardRateState(
                    lowestRateDisplayType = LowestRateDisplayType.CASH,
                    shouldShowStartingFrom = false,
                    primaryPrice = 888.0,
                    primaryCurrencySymbol = "¥",
                    primaryCurrency = "CNY/晚",
                    shouldDisplayFullPrice = true,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_medium),
            )
        }
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailCashOverCombinedMultiCashPreview() {
    BonvoyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(generalDimens.space_large),
        ) {
            Text(
                text = "② 现金+组合共存 · 2个纯现金 · 有「起」",
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE,
            )
            RoomListOnePageRoomCardContentRateDetail(
                state = previewRoomListOnePageRoomCardRateState(
                    lowestRateDisplayType = LowestRateDisplayType.CASH,
                    shouldShowStartingFrom = true,
                    primaryPrice = 888.0,
                    primaryCurrencySymbol = "¥",
                    primaryCurrency = "CNY/晚",
                    shouldDisplayFullPrice = true,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_medium),
            )
        }
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailSingleRateCash1Room1NightPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.CASH_PRICING,
            stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
            showStartingFrom = false,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailSingleRatePoints1Room1NightPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.POINTS,
            stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
            showStartingFrom = false,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardContentRateDetailSingleRateCombined1Room1NightPreview() {
    BonvoyTheme {
        PreviewPricingBranchRateDetail(
            branch = PreviewPricingBranch.COMBINED_ONLY,
            stay = PreviewStayPattern.ONE_ROOM_ONE_NIGHT,
            showStartingFrom = false,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardCarouselPreview() {
    BonvoyTheme {
        RoomListOnePageRoomCardCarousel(
            roomTypeLowestRate = RoomTypeLowestRate(
                roomProducts = emptyList(),
                offerCode = "",
            ),
            galleryTileItems = listOf(
                RoomGalleryTileComposeItem(imageURL = "https://example.com/room.jpg"),
                RoomGalleryTileComposeItem(imageURL = "https://example.com/room-2.jpg"),
            ),
            modifier = Modifier
                .fillMaxWidth()
                .height(ROOM_LIST_ONE_PAGE_CAROUSEL_HEIGHT),
            processIntent = previewRoomListProcessIntent,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardHeaderPreview() {
    BonvoyTheme {
        RoomListOnePageRoomCardHeader(
            item = previewRoomTileItem(),
            processIntent = previewRoomListProcessIntent,
        )
    }
}

@MrtPreview
@Composable
private fun RoomListOnePageRoomCardOfferAndSpecialRatesRowPreview() {
    BonvoyTheme {
        Column(
            modifier = Modifier.padding(generalDimens.space_large),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_large),
        ) {
            RoomListOnePageRoomCardOfferAndSpecialRatesRow(
                state = previewRoomListOnePageRoomCardOfferAndSpecialRatesState(hasOffer = true),
                label = "EXPLORE FRIENDS RATE 可用",
            )
            RoomListOnePageRoomCardOfferAndSpecialRatesRow(
                state = previewRoomListOnePageRoomCardOfferAndSpecialRatesState(hasOffer = true),
                label = "2 个特别房价可用",
            )
            RoomListOnePageRoomCardOfferAndSpecialRatesRow(
                state = previewRoomListOnePageRoomCardOfferAndSpecialRatesState(hasOffer = true),
                label = null,
            )
            RoomListOnePageRoomCardOfferAndSpecialRatesRow(
                state = previewRoomListOnePageRoomCardOfferAndSpecialRatesState(),
                label = "2 个特别房价可用",
            )
            RoomListOnePageRoomCardOfferAndSpecialRatesRow(
                state = previewRoomListOnePageRoomCardOfferAndSpecialRatesState(),
                label = null,
            )
        }
    }
}

private fun previewRoomListOnePageRoomCardOfferAndSpecialRatesState(
    hasOffer: Boolean = false,
): RoomTileItemState = RoomTileItemState(
    roomTypeIds = listOf("preview-room-type"),
    hasOffer = hasOffer,
)

private fun Modifier.trackRoomExposureWhenResumed(
    roomTypeId: String,
    roomType: String?,
    processIntent: (RoomListIntent) -> Unit,
): Modifier = composed {
    if (roomTypeId.isEmpty()) return@composed this

    var isInViewport by remember { mutableStateOf(false) }
    var isResumed by remember { mutableStateOf(false) }

    LifecycleResumeEffect(roomTypeId) {
        isResumed = true
        onPauseOrDispose {
            isResumed = false
            processIntent(
                RoomListIntent.OnRoomExposureChanged(
                    roomTypeId = roomTypeId,
                    roomType = roomType,
                    isVisible = false,
                ),
            )
        }
    }

    LaunchedEffect(isInViewport, isResumed) {
        processIntent(
            RoomListIntent.OnRoomExposureChanged(
                roomTypeId = roomTypeId,
                roomType = roomType,
                isVisible = isInViewport && isResumed,
            ),
        )
    }

    onGloballyPositioned { layoutCoordinates ->
        isInViewport = layoutCoordinates.parentLayoutCoordinates?.boundsInWindow()?.overlaps(
            layoutCoordinates.boundsInWindow()
        ) ?: false
    }
}
