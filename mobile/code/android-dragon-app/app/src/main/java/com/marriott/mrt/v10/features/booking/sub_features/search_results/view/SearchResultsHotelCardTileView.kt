package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Popup
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CarouselIndicator
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.formatToDecimalPlaces
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.features.booking.common.SearchResultsReason
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelCardTileActions
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelCardTileItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.ImageModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun SearchResultsHotelCardTileView(
    item: SearchResultsHotelCardTileItem,
    onHotelInfoCardClick: (SearchResultsHotelCardTileItem) -> Unit,
    onCardViewRateClick: (SearchResultsHotelCardTileItem) -> Unit,
    onCardFavoriteClick: (SearchResultsHotelCardTileItem) -> Unit,
    modifier: Modifier = Modifier
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(Unit) {
        item.onHotelCardTileCreated(lifecycleOwner)
    }

    LaunchedEffect(item) {
        item.loadImages()
    }

    val galleryImageItems by item.galleryCardItem.observeAsState(emptyList())

    Card(type = Card.Type.TYPE_4) {
        Box(
                modifier = modifier
                        .fillMaxWidth()
                        .height(156.dp)
                        .clickable(
                                onClickLabel = item.cardContentDescription, role = Role.Button
                        ) {
                            onHotelInfoCardClick(item)
                        }
        ) {
            val pagerState = rememberPagerState(item.startingPos) { galleryImageItems.size }
            HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    beyondViewportPageCount = 2
            ) { page ->
                DynamicImage(
                        url = galleryImageItems[page].imageUrl,
                        modifier = Modifier.fillMaxSize(),
                        contentDescription = galleryImageItems[page].caption,
                        loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                        errorDrawable = R.drawable.default_image_blank_10,
                        contentScale = ContentScale.Crop
                )
            }
            Box(
                    modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .fillMaxHeight(93f/156)
                            .background(
                                    Brush.verticalGradient(
                                            listOf(Color.Transparent, Color.Black.copy(alpha = 0.54f))
                                    )
                            )
            )
            CarouselIndicator(
                    itemCount = galleryImageItems.size,
                    maximumIndicatorCount = 5,
                    startPosition = item.startingPos,
                    pagerState = pagerState,
                    modifier = Modifier
                            .padding(bottom = generalDimens.space_large)
                            .align(Alignment.BottomCenter)
                            .testTag("carouselIndicator"),
            )
            item.hotelLogoImageRes?.let {
                Image(
                        painter = painterResource(item.hotelLogoImageRes),
                        contentDescription = null,
                        modifier = Modifier
                                .widthIn(
                                        max = generalDimens.brand_logo_overlay_max_width
                                )
                                .heightIn(max = generalDimens.brand_logo_overlay_max_height)
                                .padding(
                                        start = generalDimens.space_demi_xlarge,
                                        bottom = generalDimens.space_large
                                )
                                .align(Alignment.BottomStart),
                        colorFilter = ColorFilter.tint(
                                StaticBonvoyColors.action_background_inverse
                        ),
                        contentScale = ContentScale.Fit,
                )
            }
            val wishListDrawableRes by item.wishlistPropertyLiveData.observeAsState()
            val wishListContentDescriptionStringRes
                    by item.wishlistContentDescriptionResID.observeAsState()
            wishListDrawableRes?.let {
                PrimaryButton(
                        modifier = Modifier
                                .padding(horizontal = generalDimens.space_large)
                                .padding(top = generalDimens.space_large)
                                .size(generalDimens.space_xlarge)
                                .align(Alignment.TopEnd),
                        type = PrimaryButton.Type.SQUARE,
                        icon = wishListDrawableRes,
                        iconContentDescription = wishListContentDescriptionStringRes
                                ?.let {
                                    stringResource(it)
                                } ?: "",
                        onClick = { onCardFavoriteClick(item) }
                )
            }
        }
        val borderWidth = generalDimens.border_width_thin
        val cornerRadius = generalDimens.border_radius_card_default
        val borderColor = colors.cardBorderDefault
        Column(
                modifier = Modifier
                        .drawBehind {
                            val borderWidth = with(density) { borderWidth.toPx() }
                            val cornerRadius = with(density) { cornerRadius.toPx() }
                            val width = size.width
                            val height = size.height - borderWidth / 2
                            drawLine(
                                    color = borderColor,
                                    start = Offset(x = 0f, y = 0f),
                                    end = Offset(x = 0f, y = height - cornerRadius),
                                    strokeWidth = borderWidth
                            )
                            drawArc(
                                    color = borderColor,
                                    startAngle = 90f,
                                    sweepAngle = 90f,
                                    topLeft = Offset(x = 0f, y = height - cornerRadius * 2),
                                    useCenter = false,
                                    size = Size(cornerRadius * 2, cornerRadius * 2),
                                    style = Stroke(width = borderWidth)
                            )
                            drawLine(
                                    color = borderColor,
                                    start = Offset(x = 0f, y = height),
                                    end = Offset(x = width, y = height),
                                    strokeWidth = borderWidth
                            )
                            drawArc(
                                    color = borderColor,
                                    startAngle = 0f,
                                    sweepAngle = 90f,
                                    topLeft = Offset(x = width - cornerRadius * 2, y = height - cornerRadius * 2),
                                    useCenter = false,
                                    size = Size(cornerRadius * 2, cornerRadius * 2),
                                    style = Stroke(width = borderWidth)
                            )
                            drawLine(
                                    color = borderColor,
                                    start = Offset(x = width, y = height),
                                    end = Offset(x = width, y = 0f),
                                    strokeWidth = borderWidth
                            )
                        }
                        .padding(
                                horizontal = generalDimens.card_margin_default,
                                vertical = generalDimens.space_large
                        )
                        .fillMaxWidth()
                        .clickable(
                                onClickLabel = item.cardContentDescription, role = Role.Button
                        ) {
                            onCardViewRateClick.invoke(item)
                        }) {
            item.hotelName.nullIfEmpty()?.let {
                Text(
                        text = item.hotelName,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.MEDIUM,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                )
            }
            Row(
                    modifier = Modifier
                            .padding(top = 4.dp)
                            .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
            ) {
                when (item.permutation) {
                    SearchResultsReason.OPENING_SOON,
                    SearchResultsReason.CALL_TO_BOOK -> {
                        PermutationView(item = item)
                    }

                    SearchResultsReason.RATES_UNAVAILABLE,
                    SearchResultsReason.MAX_OCCUPANCY,
                    SearchResultsReason.SOLD_OUT -> {
                        RatingBrandView(item = item)
                        PermutationView(item = item)
                    }

                    SearchResultsReason.HAS_RATES,
                    SearchResultsReason.FLEX_DATES -> {
                        RatingBrandView(item = item)
                        PricePointView(item = item)
                    }

                    else -> {
                        RatingBrandView(item = item)
                        PermutationView(item = item)
                    }
                }
            }
        }
    }
}

@Composable
fun PermutationView(
        item: SearchResultsHotelCardTileItem,
) {
    item.markerPermutation?.let {
        Text(
                text = it,
                type = Text.Type.LABEL,
                textSize = Text.Size.X_SMALL,
                overflow = TextOverflow.Ellipsis,
                maxLines = 1
        )
    }
}

@Composable
private fun RatingBrandView(item: SearchResultsHotelCardTileItem) {
    var showTooltipPopup by remember { mutableStateOf(false) }
    var tooltipHeightPx by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val offset = with(density) { 4.dp.toPx().roundToInt() }

    Row(
            verticalAlignment = Alignment.CenterVertically
    ) {
        item.ratingText?.let {
            Box {
                Row(
                        modifier = Modifier.clickable { showTooltipPopup = true },
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                            painter = painterResource(R.drawable.ic_grey_star_10),
                            contentDescription = null, tint = colors.actionDisabledAlternate
                    )
                    Text(
                            text = it, type = Text.Type.LABEL, textSize = Text.Size.X_SMALL,
                            modifier = Modifier.padding(
                                    start = generalDimens.space_small,
                            )
                    )
                    Icon(
                            painter = painterResource(id = R.drawable.ic_icp_tooltip_10),
                            contentDescription = stringResource(R.string.BUTTON_ADA),
                            tint = colors.alternateTextInverse,
                            modifier = Modifier
                                    .padding(
                                            start = generalDimens.space_small,
                                            end = generalDimens.space_medium
                                    )
                                    .size(generalDimens.space_demi_large)
                    )
                    Icon(
                            painter = painterResource(
                                    R.drawable.ic_three_dot_vertical_10
                            ), contentDescription = null,
                            tint = StaticBonvoyColors.neutral_40
                    )
                }

                if (showTooltipPopup) {
                    Popup(
                            alignment = Alignment.TopStart,
                            offset = IntOffset(0, -(offset + tooltipHeightPx)),
                            onDismissRequest = { showTooltipPopup = false }
                    ) {
                        RateToolTipsMessageView(
                                modifier = Modifier.onSizeChanged {
                                    tooltipHeightPx = it.height
                                },
                                message = stringResource(
                                        R.string.PROPERTY_SEARCH_RATING_TOOLTIPS_SOURCE
                                )
                        )
                    }

                    LaunchedEffect(showTooltipPopup) {
                        delay(3000)
                        showTooltipPopup = false
                    }
                }
            }
            item.brandTierResId?.let {
                Text(
                        text = it,
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        modifier = Modifier.padding(
                                start = generalDimens.space_medium
                        )
                )
            }
        }
    }
}

@Composable
private fun PricePointView(
        item: SearchResultsHotelCardTileItem,
) {
    Row(
            modifier = Modifier
                    .padding(start = generalDimens.space_medium)
                    .fillMaxWidth(), horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
    ) {
        item.dynamicPriceLD.observeAsState().value.nullIfEmpty()?.let {
            Text(
                    text = if (item.pointsLabel != null) it else String.format(
                            "${item.currencySymbol}%s", it
                    ),
                    type = Text.Type.LABEL,
                    textSize = Text.Size.X_SMALL,
                    modifier = Modifier
                            .weight(1f)
                            .padding(end = generalDimens.space_small),
                    textAlign = TextAlign.End, maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
            )
        }
        if (item.points != null || item.currency.isEmpty().not()) {
            Text(
                    text = item.points?.let { stringResource(R.string.POINTS_STAY) }
                            ?: item.currency,
                    type = Text.Type.LABEL,
                    textSize = Text.Size.X_SMALL,
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun SearchResultsHotelCardTileViewPreview() {
    BonvoyTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            SearchResultsHotelCardTileView(
                item = mockSearchResultsHotelCardTileItem,
                onHotelInfoCardClick = {},
                onCardViewRateClick = {},
                onCardFavoriteClick = {},
            )
        }
    }
}

val mockSearchResultsHotelCardTileItem
    @Composable
    get() = SearchResultsHotelCardTileItem(
        propertyCode = "propertyCode",
        hotelName = "The London Edition",
        imageURL = "defaultImageURL",
        rating = 4.4f,
        reviewCount = 324,
        rate = 876,
        pointValue = 1003,
        points = null,
        baseRate = "baseRate",
        fullRate = "fullRate",
        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
        initialPrice = RatePrice(
            localCurrency = "USD",
            originCurrency = "USD",
            originValue = formatToDecimalPlaces(599, 2),
            localValue = formatToDecimalPlaces(699, 2),
            code = "USD",
            description = "USD"
        ),
        primaryRateContentDescription = "primaryRateContentDescription",
        markerPermutation = "Sold Out",
        isPermutation = false,
        currency = "USD / Night",
        brandCode = "brandCode",
        hotelLogoImageRes = R.drawable.ic_brand_cy_10,
        initialBadgeTitle = "badgeTitle",
        searchResultsUtils = SearchResultsUtils(
            MRTDateResolverImpl(LocalContext.current)
        ),
        action = object : SearchResultsHotelCardTileActions {
            override fun onViewRateClicked(
                item: SearchResultsHotelCardTileItem
            ) {
            }

            override fun onFavoriteClick(
                item: SearchResultsHotelCardTileItem
            ) {
            }

            override fun onHotelInfoCardClick(
                item: SearchResultsHotelCardTileItem
            ) {
            }

            override suspend fun onLoadGalleryItemsForCardTile(
                propertyCode: String
            ): List<ImageModel> {
                return emptyList()
            }
        },
        goToDialer = false,
        goToFlexCalendar = false,
        phoneNumber = "phoneNumber",
        searchModel = SearchModel(),
        propertyLARModel = SelectedPropertyModel.PropertyLARModel(
            1, "", true, false, false, 2, "", hasNoRates = false,
            allAvailableFullPriceRates = emptyList(), didLarFail = false
        ),
        notActionable = false,
        isMaxHotel = false,
        isReviewVisible = true,
        contentResolver = object : MRTContentResolver {
            override fun getString(id: Int): String {
                return ""
            }

            override fun getString(id: Int, locale: Locale): String {
                return ""
            }

            override fun getString(id: Int, vararg formatArgs: Any): String {
                return ""
            }

            override fun getQuantityString(id: Int, quantity: Int): String {
                return ""
            }

            override fun getQuantityString(
                id: Int, quantity: Int, vararg formatArgs: Any
            ): String {
                return ""
            }

            override fun getStringArray(resourceId: Int): Array<String> {
                return emptyArray()
            }
        },
        isWishListFFEnabled = true,
        wishlistInfoActions = object : WishListInfoActions {
            override suspend fun isPropertyWishListed(
                propertyId: String
            ): Boolean {
                return false
            }

            override fun CoroutineScope.collectWishListStatus(
                propertyId: String,
                wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
            ) {
            }

            override suspend fun collectWishListStatus(
                coroutineScope: CoroutineScope, propertyId: String,
                wishListChangeCallback: suspend (isInWishList: Boolean) -> Unit
            ) {
            }

            override suspend fun addPropertyToWishlist(
                propertyId: String
            ): WishListActionResult {
                return WishListActionResult.Complete("")
            }

            override suspend fun getContextMenuText(
                propertyId: String
            ): String {
                return ""
            }
        }
    )