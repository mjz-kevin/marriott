@file:OptIn(ExperimentalFoundationApi::class)

package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.resolver.MRTContentResolverImpl
import com.marriott.mrt.v10.core.persistence.models.booking.SelectedPropertyModel
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePrice
import com.marriott.mrt.v10.core.persistence.models.reservation.formatToDecimalPlaces
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl
import com.marriott.mrt.v10.features.booking.common.SearchResultsUtils
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsErrorEmptyActions
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsErrorEmptyItem
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileActions
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.adapter_model.SearchResultsHotelTileItem
import com.marriott.mrt.v10.features.wishlist.common.WishListActionResult
import com.marriott.mrt.v10.features.wishlist.common.WishListInfoActions
import com.marriott.mrt.v10.model.property.ImageModel
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

typealias OnGalleryImageClicked = (
        item: RoomGalleryTileComposeItem,
        ratePair: Pair<Int, String>?,
        propertyLARModel: SelectedPropertyModel.PropertyLARModel
) -> Unit

@Composable
fun SearchResultsBottomSheet(
    isLoading: Boolean,
    isUsePoints: Boolean,
    fullHeight: Float,
    halfHeight: Dp,
    peekHeight: Dp,
    bottomSheetOffset: Animatable<Float, AnimationVector1D>,
    searchResultNumber: Int,
    groupedResultsListItems: Map<String?, List<SearchResultsHotelTileItem>>,
    pointMessage: String?,
    rewardMessage: String?,
    errorEmptyItem: SearchResultsErrorEmptyItem?,
    shouldListViewScrollToTop: Boolean,
    updateScrollTopState: (Boolean) -> Unit,
    onHotelInfoTileClick: (SearchResultsHotelTileItem) -> Unit,
    onGalleryImageClick: OnGalleryImageClicked,
    onFavoriteClick: (SearchResultsHotelTileItem) -> Unit,
    onViewRateButtonClick: (SearchResultsHotelTileItem) -> Unit,
    onErrorActionSelect: (Boolean) -> Unit,
    onRewardItemClick: () -> Unit,
    addMapAnalytics: () -> Unit,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val peekHeightPx = remember { with(density) { peekHeight.toPx()} }
    val halfHeightPx = remember(halfHeight) { with(density) { halfHeight.toPx()} }
    val isFullyExpanded by remember(bottomSheetOffset) { derivedStateOf { bottomSheetOffset.value == fullHeight }}
    val scope = rememberCoroutineScope()
    var position by remember { mutableIntStateOf(0) }
    val lazyListState = rememberLazyListState(initialFirstVisibleItemIndex = position)
    val isCollapsed by remember(fullHeight) { derivedStateOf { bottomSheetOffset.value == fullHeight - peekHeightPx } }

    fun animateToNearestAnchor() {
        val newOffset = when {
            bottomSheetOffset.value > fullHeight - halfHeightPx / 2 -> fullHeight - peekHeightPx
            bottomSheetOffset.value > fullHeight - (halfHeightPx + fullHeight) / 2 -> fullHeight - halfHeightPx
            else -> 0f
        }
        scope.launch {
            bottomSheetOffset.animateTo(
                    newOffset, animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessVeryLow
            )
            )
        }
    }

    val nestedScrollConnection = rememberNestedScrollConnection(
            lazyListState, bottomSheetOffset, fullHeight, peekHeightPx, scope
    ) { animateToNearestAnchor() }

    LaunchedEffect(isCollapsed) {
        if (isCollapsed){
            addMapAnalytics()
        }
    }

    LaunchedEffect(lazyListState.isScrollInProgress) {
        if (!lazyListState.isScrollInProgress && !isFullyExpanded) {
            animateToNearestAnchor()
        }
    }

    LaunchedEffect(lazyListState.firstVisibleItemIndex) {
        position = lazyListState.firstVisibleItemIndex
    }

    LaunchedEffect(shouldListViewScrollToTop) {
        if (shouldListViewScrollToTop) {
            lazyListState.scrollToItem(0)
            updateScrollTopState(false)
        }
    }

    Column(
            modifier
                .nestedScroll(nestedScrollConnection)
                .offset {
                    IntOffset(0, bottomSheetOffset.value.roundToInt())
                }
                .background(
                    color = colors.baseBackground,
                    shape = RoundedCornerShape(
                        generalDimens.border_radius_demi_xlarge,
                        generalDimens.border_radius_demi_xlarge
                    )
                ),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        SheetHeaderView(
                isLoading = isLoading,
                searchResultNumber = searchResultNumber,
                bottomSheetOffset = bottomSheetOffset,
                fullHeight = fullHeight,
                peekHeight = peekHeightPx,
                scope = scope
        ) { animateToNearestAnchor() }

        LazyColumn(
                state = lazyListState,
                modifier = Modifier.fillMaxSize()
        ) {
            when {
                isLoading -> {
                    items(3) {
                        SearchResultsTileSkeletonView()
                        Spacer(
                                modifier = Modifier
                                        .fillMaxWidth()
                                        .height(generalDimens.space_large)
                                        .background(color = colors.baseBackground)
                        )
                    }
                }

                errorEmptyItem != null -> {
                    item {
                        SearchResultsErrorEmptyView(
                                errorItem = errorEmptyItem,
                                onErrorActionSelect = onErrorActionSelect
                        )
                    }
                }

                else -> {
                    if (isUsePoints && (pointMessage != null || rewardMessage != null)) {
                        item {
                            PointsRewardView(
                                    pointMessage = pointMessage,
                                    rewardMessage = rewardMessage,
                                    onRewardItemClick = onRewardItemClick,
                            )
                        }
                    }

                    groupedResultsListItems.forEach { (subheading, searchResultsHotelTileItems) ->
                        subheading?.let {
                            stickyHeader {
                                Column(
                                        modifier = Modifier
                                                .fillMaxWidth()
                                                .background(colors.baseBackground)
                                                .padding(
                                                        horizontal = generalDimens.space_demi_large,
                                                        vertical = generalDimens.space_large
                                                )
                                ) {
                                    Text(
                                            text = subheading,
                                            type = Text.Type.OVERLINE,
                                            textSize = Text.Size.X_SMALL,
                                    )
                                }

                            }
                        }
                        itemsIndexed(
                                items = searchResultsHotelTileItems,
                                key = { _, item -> item.getItemId() }
                        ) { index, item ->
                            SearchResultsHotelTileView(
                                    tileItem = item,
                                    onHotelInfoTileClick = { onHotelInfoTileClick(it) },
                                    onGalleryImageClick = {
                                        onGalleryImageClick(
                                                it, item.ratePair, item.propertyLARModel
                                        )
                                    },
                                    onFavoriteClick = { onFavoriteClick(it) },
                                    onViewRateButtonClick = { onViewRateButtonClick(it) }
                            )
                            Spacer(
                                    modifier = Modifier
                                            .fillMaxWidth()
                                            .height(generalDimens.space_large)
                                            .background(color = colors.baseBackground)
                            )
                        }
                        item {
                            Spacer(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .navigationBarsPadding()
                                    .background(color = colors.baseBackground)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SheetHeaderView(
        isLoading: Boolean,
        searchResultNumber: Int,
        bottomSheetOffset: Animatable<Float, AnimationVector1D>,
        fullHeight: Float,
        peekHeight: Float,
        scope: CoroutineScope,
        animateToNearestAnchor: () -> Unit
) {
    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .background(
                            color = colors.contentBackground,
                            shape = RoundedCornerShape(
                                    generalDimens.border_radius_demi_xlarge,
                                    generalDimens.border_radius_demi_xlarge
                            )
                    )
                    .draggable(
                            orientation = Orientation.Vertical,
                            state = rememberDraggableState { delta ->
                                val newOffset = (bottomSheetOffset.value + delta).coerceIn(
                                        0f,
                                        fullHeight - peekHeight
                                )
                                val consumed = newOffset - bottomSheetOffset.value

                                if (consumed < -0.001f || consumed > 0.001f) {
                                    scope.launch { bottomSheetOffset.snapTo(newOffset) }
                                }
                            },
                            onDragStopped = {
                                animateToNearestAnchor()
                            }),
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
                Modifier
                        .padding(
                                top = generalDimens.space_medium,
                                bottom = generalDimens.space_demi_large
                        )
                        .size(42.dp, 4.dp)
                        .background(
                                colors.iconAlt,
                                RoundedCornerShape(50)
                        ).testTag("grabBar")
        )
        if (isLoading) {
            SkeletonLoaderText(
                    size = SkeletonSize.SMALL,
                    length = SkeletonLength.QUARTER
            )
        } else {
            Text(
                    text = pluralStringResource(
                            R.plurals.RESULTS_COUNT,
                            searchResultNumber,
                            searchResultNumber
                    ),
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier.testTag("resultCount")
            )
        }
    }
    Spacer(
            modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(colors.baseBackground)
    )
}

@Composable
private fun PointsRewardView(
        pointMessage: String?,
        rewardMessage: String?,
        onRewardItemClick: () -> Unit,
) {
    Column(
            modifier = Modifier
                    .fillMaxWidth()
                    .background(colors.contentBackground)
                    .padding(
                            vertical = generalDimens.space_demi_xlarge,
                            horizontal = generalDimens.space_large
                    )
    ) {
        pointMessage?.let {
            PointRewardItemView(
                    messageText = it,
                    iconResId = R.drawable.ic_star_10,
            )
        }
        if (pointMessage != null && rewardMessage != null) {
            Spacer(
                    modifier = Modifier
                            .fillMaxWidth()
                            .height(generalDimens.space_medium)
            )
        }
        rewardMessage?.let {
            PointRewardItemView(
                    messageText = it,
                    iconResId = R.drawable.ic_free_night_certificates_10,
                    inlineIconResId = R.drawable.ic_info_10,
                    onClick = {
                        onRewardItemClick()
                    },
            )
        }
    }
}

@Composable
private fun PointRewardItemView(
        messageText: String,
        iconResId: Int,
        inlineIconResId: Int? = null,
        onClick: (() -> Unit)? = null,
) {
    Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                    .fillMaxWidth()
                    .clip(
                            RoundedCornerShape(
                                    generalDimens.border_radius_lg
                            )
                    )
                    .border(
                            BorderStroke(
                                    width = generalDimens.border_width_thin,
                                    color = colors.borderDefault
                            ),
                            shape = RoundedCornerShape(
                                    generalDimens.border_radius_lg
                            )
                    )
                    .clickable(onClick != null) {
                        onClick?.invoke()
                    }
                    .padding(generalDimens.space_large)
    ) {
        Icon(
                painterResource(id = iconResId),
                null,
                tint = colors.iconBasic,
                modifier = Modifier
                        .padding(
                                end = generalDimens.space_large
                        )
                        .size(16.dp)
        )
        Text(
                text = messageText,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                inlineEndIcon = {
                    inlineIconResId?.let {
                        Icon(
                                painterResource(id = it),
                                null,
                                tint = colors.iconDefault,
                                modifier = Modifier.size(16.dp)
                        )
                    }
                }
        )
    }
}

@Composable
private fun rememberNestedScrollConnection(
        lazyListState: LazyListState,
        bottomSheetOffset: Animatable<Float, AnimationVector1D>,
        fullHeight: Float,
        peekHeight: Float,
        scope: CoroutineScope,
        animateToNearestAnchor: () -> Unit
) = remember(fullHeight) {
    object : NestedScrollConnection {
        override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
            val isListAtTop =
                    lazyListState.firstVisibleItemIndex == 0 && lazyListState.firstVisibleItemScrollOffset == 0
            val isSheetFullyExpanded = bottomSheetOffset.value <= 0.001f

            if ((available.y < 0.001f && !isSheetFullyExpanded) || (available.y > 0.001f && isListAtTop)) {
                val newOffset = (bottomSheetOffset.value + available.y).coerceIn(
                        0f,
                        fullHeight - peekHeight
                )
                val consumed = newOffset - bottomSheetOffset.value

                if (consumed < -0.001f || consumed > 0.001f) {
                    scope.launch { bottomSheetOffset.snapTo(newOffset) }
                    return Offset(0f, consumed)
                }
            }

            return Offset.Zero
        }

        override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
        ): Offset {
            if (available.y < -0.001f || available.y > 0.001f) {
                val newOffset = (bottomSheetOffset.value + available.y).coerceIn(
                        0f,
                        fullHeight - peekHeight
                )
                val consumedBySheet = newOffset - bottomSheetOffset.value

                if (consumedBySheet > 0.001f) {
                    scope.launch { bottomSheetOffset.snapTo(newOffset) }
                    return Offset(0f, consumedBySheet)
                }
            }

            return Offset.Zero
        }

        override suspend fun onPostFling(consumed: Velocity, available: Velocity): Velocity {
            if (available.y < -0.001f || available.y > 0.001f) {
                animateToNearestAnchor()
            }
            return super.onPostFling(consumed, available)
        }
    }
}


@Preview
@Composable
private fun SearchResultsBottomSheetPreview() {
    val density = LocalDensity.current
    var fullHeight by remember { mutableIntStateOf(0) }
    val bottomSheetOffset = remember { Animatable(with(density) { fullHeight - 413.dp.toPx() }) }
    BonvoyTheme {
        Box(Modifier.onSizeChanged {
            fullHeight = it.height
        }) {
            SearchResultsBottomSheet(
                    isLoading = false,
                    isUsePoints = true,
                    fullHeight = fullHeight.toFloat(),
                    halfHeight = 413.dp,
                    peekHeight = 24.dp,
                    bottomSheetOffset = bottomSheetOffset,
                    searchResultNumber = 0,
                    groupedResultsListItems = mapOf(
                            "北京" to listOf(generateFakeSearchResultsHotelTileItem())
                    ),
                    pointMessage = "pointsMessage",
                    rewardMessage = "rewardMessage",
                    errorEmptyItem = SearchResultsErrorEmptyItem(
                            isError = true,
                            actions = object : SearchResultsErrorEmptyActions {
                                override fun onActionSelect(isError: Boolean) {}
                            }),
                    shouldListViewScrollToTop = false,
                    updateScrollTopState = {},
                    onHotelInfoTileClick = {},
                    onGalleryImageClick = { _, _, _ -> },
                    onFavoriteClick = {},
                    onViewRateButtonClick = {},
                    onErrorActionSelect = {},
                    onRewardItemClick = {},
                    addMapAnalytics = {}
            )
        }
    }
}

@Composable
fun generateFakeSearchResultsHotelTileItem() = SearchResultsHotelTileItem(
        propertyCode = "propertyCode",
        hotelName = "Le Meridian Piccadilly",
        brandCode = "brandCode",
        brandTierResId = R.string.BRANDS_LUXURY_LABEL,
        subheading = "subheading",
        rateLabel = "Lowest Regular Rate",
        rateLabelColor = R.color.ba_30,
        offerName = "offerName",
        rating = 4.4f,
        reviewCount = 288,
        locationDescription = "0.4 Miles",
        isPermutation = false,
        currencyLabel = "USD / Night",
        initialPrice = RatePrice(
                localCurrency = "USD",
                originCurrency = "USD",
                originValue = formatToDecimalPlaces(599 as? Int, 2),
                localValue = formatToDecimalPlaces(699 as? Int, 2),
                code = "USD",
                description = "USD"
        ),
        basePrice = 799.8,
        fullPrice = 899.9,
        initialBadgeTitle = "Recently Viewed",
        hotelLogoImageRes = R.drawable.ic_brand_cy_10,
        defaultImageURL = "imageUrl",
        latitude = 120.42,
        longitude = 156.23,
        countryCode = "countryCode",
        imageContentDescription = "imageContentDescription",
        action = object : SearchResultsHotelTileActions {
            override fun onGalleryImageClick(
                item: RoomGalleryTileComposeItem,
                ratePair: Pair<Int, String>?,
                propertyLARModel: SelectedPropertyModel.PropertyLARModel
            ) = Unit

            override fun onViewRateButtonClick(
                    item: SearchResultsHotelTileItem
            ) =
                    Unit

            override fun onHotelInfoTileClick(
                    item: SearchResultsHotelTileItem
            ) =
                    Unit

            override suspend fun onLoadGalleryItems(
                    propertyCode: String
            ): List<ImageModel> = emptyList()

            override fun onFavoriteClick(
                    item: SearchResultsHotelTileItem
            ) = Unit

            override fun onMandatoryFeesDetailsSelect(
                    propertyCode: String
            ) = Unit
        },
        contentResolver = MRTContentResolverImpl(LocalContext.current),
        dateResolver = MRTDateResolverImpl(LocalContext.current),
        isFullPrice = true,
        mandatoryFee = "Includes 55 USD Resort Fee",
        isOfferAvailable = true,
        bookable = true,
        searchResultsUtils = SearchResultsUtils(
                MRTDateResolverImpl(LocalContext.current)
        ),
        searchModel = SearchModel(),
        propertyLARModel = SelectedPropertyModel.PropertyLARModel(
                points = 1200, openDate = "2023/10/01", true, false, false,
                6,
                "maxOccupancyMessage", hasNoRates = false,
                allAvailableFullPriceRates = null, didLarFail = false
        ),
        phoneNumber = "+86 18098392819",
        isReviewVisible = true,
        isWishListFFEnabled = true,
        wishlistInfoActions = object : WishListInfoActions {
            override suspend fun isPropertyWishListed(
                    propertyId: String
            ): Boolean =
                    false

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
            ): WishListActionResult =
                    WishListActionResult.Complete("complete")

            override suspend fun getContextMenuText(
                    propertyId: String
            ): String = ""
        },
        isMaxHotel = false,
        isPointSaversRate = true,
        isMandatoryFeeTooltipFFEnabled = true
)

