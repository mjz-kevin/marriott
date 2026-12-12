package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.BoxWithConstraintsScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.BottomSheetScaffoldState
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.layout.SubcomposeLayout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.basic.Divider
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.extension.shadow02
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.isZero
import com.marriott.mrt.v10.core.android_components.view.rememberNavigationBarBottomPadding
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrandHeaderInfo
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomListComposeItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items.RoomTileItem
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListChipsState
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListState
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private const val BOTTOM_SHEET_PEEK_HEIGHT_RATIO_HIGH = 0.67f
private const val BOTTOM_SHEET_PEEK_HEIGHT_RATIO_DEFAULT = 0.6f
private const val SHEET_PEEK_OFFSET_STALE_TOLERANCE = 1e-3f
private const val ROOM_LIST_HEADER_TOP_APP_BAR_SLOT = "roomListHeaderTopAppBar"
private const val ROOM_LIST_HEADER_DATE_CARD_SLOT = "roomListHeaderDateCard"
private const val ROOM_LIST_HEADER_BODY_SLOT = "roomListHeaderBody"

class RoomListUi : BaseComposeUI<RoomListState, RoomListIntent>() {

    @Composable
    override fun BuildUI(
        state: RoomListState,
        processIntent: (RoomListIntent) -> Unit,
    ) {
        RoomListViewContainer(
            state = state,
            processIntent = processIntent,
        )
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun RoomListViewContainer(
        state: RoomListState,
        processIntent: (RoomListIntent) -> Unit,
    ) {
        BoxWithConstraints {
            val density = LocalDensity.current
            var heroAnchorBottomPx by remember(
                state.isPropertyLoading,
                state.hotelName,
                state.customBrandHeaderInfo,
            ) { mutableFloatStateOf(0f) }
            val bottomGapToPeekTop = generalDimens.space_xlarge
            val peekHeight = remember(this.maxHeight, heroAnchorBottomPx, state.customBrandHeaderInfo) {
                val peekHeightRatio =
                    if (state.customBrandHeaderInfo != null) BOTTOM_SHEET_PEEK_HEIGHT_RATIO_DEFAULT else BOTTOM_SHEET_PEEK_HEIGHT_RATIO_HIGH
                val fallbackPeekHeight = maxHeight.value * peekHeightRatio
                if (heroAnchorBottomPx > 0f) {
                    with(density) {
                        (maxHeight.toPx() - heroAnchorBottomPx - bottomGapToPeekTop.toPx())
                            .coerceAtLeast(fallbackPeekHeight.dp.toPx())
                            .toDp()
                            .value
                    }
                } else {
                    fallbackPeekHeight
                }
            }

            RoomListViewContent(
                state = state,
                peekHeight = peekHeight,
                onHeroAnchorBottomMeasured = { heroAnchorBottomPx = it },
                processIntent = processIntent,
            )
        }
    }

    @Composable
    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
    private fun BoxWithConstraintsScope.RoomListViewContent(
        state: RoomListState,
        peekHeight: Float,
        onHeroAnchorBottomMeasured: (Float) -> Unit,
        processIntent: (RoomListIntent) -> Unit,
    ) {
        val sheetState = rememberBottomSheetScaffoldState()
        val listState = rememberLazyListState()
        val activeListItems = if (state.isShowingOfferOnlyRooms) {
            state.offerCardListItems
        } else {
            state.roomCardListItems
        }
        val isExpanded by remember {
            derivedStateOf {
                sheetState.bottomSheetState.currentValue == SheetValue.Expanded
            }
        }
        val sheetSwipeEnabled by remember {
            derivedStateOf {
                !isExpanded || !listState.canScrollBackward
            }
        }

        val peekOffsetPx = with(LocalDensity.current) { maxHeight.toPx() - peekHeight.dp.toPx() }
        val headerMorphState = rememberRoomListHeaderMorphState(
            sheetState = sheetState,
            peekOffsetPx = peekOffsetPx,
        )

        var listContentBottomPadding by remember { mutableStateOf(0.dp) }

        PullRefreshableContent(
            isRefreshing = state.isRefreshing,
            processIntent = processIntent,
        ) {
            BottomSheetScaffold(
                sheetSwipeEnabled = sheetSwipeEnabled,
                sheetPeekHeight = peekHeight.dp,
                sheetDragHandle = { },
                sheetContent = {
                    Column(
                        modifier = Modifier
                            .background(colors.contentBackground)
                            .wrapContentHeight()
                            .animateContentSize()
                    ) {
                        RoomListHeader(
                            modifier = Modifier.fillMaxSize(),
                            state = state,
                            isBottomSheetAtTop = headerMorphState.isBottomSheetAtTop,
                            headerProgress = headerMorphState.headerProgress,
                            processIntent = processIntent,
                        ) {
                            RoomListItemsWithSummary(
                                listState = listState,
                                listItems = activeListItems,
                                listContentBottomPadding = listContentBottomPadding,
                                processIntent = processIntent,
                            )
                        }
                    }
                },
                sheetContainerColor = colors.contentBackground,
                sheetShadowElevation = generalDimens.shadow_04,
                scaffoldState = sheetState
            ) { innerPaddings ->
                RoomListHeroView(
                    modifier = Modifier,
                    innerPadding = innerPaddings,
                    state = state,
                    onHeroAnchorBottomMeasured = onHeroAnchorBottomMeasured,
                    processIntent = processIntent,
                )
            }
        }

        BackToTopButton(
            listState = listState,
            sheetState = sheetState,
            onListContentPaddingChanged = { listContentBottomPadding = it },
            onBackToTopClick = {
                processIntent(RoomListIntent.OnBackToTop)
            }
        )
    }

    @Composable
    @OptIn(ExperimentalMaterial3Api::class)
    private fun rememberRoomListHeaderMorphState(
        sheetState: BottomSheetScaffoldState,
        peekOffsetPx: Float,
    ): RoomListHeaderMorphState {
        var sheetOffsetPx by remember { mutableFloatStateOf(peekOffsetPx) }
        val offsetProgress by remember {
            derivedStateOf {
                if (peekOffsetPx > 0f) {
                    1f - (sheetOffsetPx / peekOffsetPx).coerceIn(0f, 1f)
                } else {
                    1f
                }
            }
        }
        val isOffsetStaleAtExpanded by remember {
            derivedStateOf {
                val sheet = sheetState.bottomSheetState
                sheet.currentValue == SheetValue.Expanded &&
                    sheet.targetValue == SheetValue.Expanded &&
                    peekOffsetPx > 0f &&
                    sheetOffsetPx >= peekOffsetPx * (1f - SHEET_PEEK_OFFSET_STALE_TOLERANCE)
            }
        }
        val isBottomSheetAtTop by remember {
            derivedStateOf {
                when {
                    isOffsetStaleAtExpanded -> true
                    sheetOffsetPx.isZero() -> sheetState.bottomSheetState.targetValue == SheetValue.Expanded
                    else -> false
                }
            }
        }
        val headerProgress by remember {
            derivedStateOf {
                if (isOffsetStaleAtExpanded) 1f else offsetProgress
            }
        }

        LaunchedEffect(sheetState) {
            sheetOffsetPx = sheetState.bottomSheetState.requireOffset()
            snapshotFlow { sheetState.bottomSheetState.requireOffset() }
                .collect { offset ->
                    sheetOffsetPx = offset
                }
        }

        return RoomListHeaderMorphState(
            isBottomSheetAtTop = isBottomSheetAtTop,
            headerProgress = headerProgress,
        )
    }

    @Composable
    @OptIn(ExperimentalMaterialApi::class)
    private fun PullRefreshableContent(
        isRefreshing: Boolean,
        processIntent: (RoomListIntent) -> Unit,
        content: @Composable () -> Unit,
    ) {
        val refreshState = rememberPullRefreshState(
            refreshing = isRefreshing,
            onRefresh = {
                processIntent(RoomListIntent.OnRefresh)
            },
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .pullRefresh(refreshState),
            contentAlignment = Alignment.TopCenter,
        ) {
            content()

            PullRefreshIndicator(
                modifier = Modifier.statusBarsPadding(),
                refreshing = isRefreshing,
                state = refreshState,
            )
        }
    }

    @Composable
    private fun RoomListHeader(
        state: RoomListState,
        isBottomSheetAtTop: Boolean,
        headerProgress: Float,
        processIntent: (RoomListIntent) -> Unit,
        modifier: Modifier = Modifier,
        content: @Composable () -> Unit,
    ) {
        Column(modifier = modifier) {
            if (state.isPropertyLoading) {
                RoomListHeaderSkeleton()
                content()
            } else {
                StableRoomListHeaderLayout(
                    state = state,
                    isBottomSheetAtTop = isBottomSheetAtTop,
                    headerProgress = headerProgress,
                    processIntent = processIntent,
                    content = content,
                )
            }
        }
    }

    @Composable
    private fun RoomListHeaderBody(
        roomListChipsState: RoomListChipsState,
        processIntent: (RoomListIntent) -> Unit,
        modifier: Modifier = Modifier,
        content: @Composable () -> Unit,
    ) {
        Column(modifier = modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = generalDimens.space_large),
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
            ) {
                RoomListFilterChips(
                    roomListChipsState = roomListChipsState,
                    processIntent = processIntent,
                )
            }
            Spacer(modifier = Modifier.height(generalDimens.space_large))
            Divider(modifier = Modifier.padding(horizontal = generalDimens.space_large), isHorizontal = true)
            content()
        }
    }

    @Composable
    private fun StableRoomListHeaderLayout(
        state: RoomListState,
        isBottomSheetAtTop: Boolean,
        headerProgress: Float,
        processIntent: (RoomListIntent) -> Unit,
        content: @Composable () -> Unit,
    ) {
        val density = LocalDensity.current
        SubcomposeLayout(modifier = Modifier.fillMaxWidth()) { constraints ->
            val childConstraints = constraints.copy(minHeight = 0)
            val topBarPlaceable = subcompose(ROOM_LIST_HEADER_TOP_APP_BAR_SLOT) {
                RoomListTopAppBar(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding(),
                    title = state.hotelName,
                    processIntent = processIntent,
                )
            }.first().measure(childConstraints)

            val dateCardPlaceable = subcompose(ROOM_LIST_HEADER_DATE_CARD_SLOT) {
                DateAndRoomGuestCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(generalDimens.space_large)
                        .padding(top = generalDimens.space_medium),
                    dateLabel = state.datesSelected,
                    roomGuestLabel = state.roomsAndGuestsSelected,
                    onDatesClick = { processIntent(RoomListIntent.OnDatesClicked) },
                    onRoomsGuestsClick = { processIntent(RoomListIntent.OnRoomsGuestsClicked) },
                )
            }.first().measure(childConstraints)

            val dateCardTargetY =
                (topBarPlaceable.height - dateCardPlaceable.height).coerceAtLeast(0)
            val dateCardY = (dateCardTargetY * headerProgress).roundToInt()
            val headerBottomY = if (isBottomSheetAtTop) {
                topBarPlaceable.height
            } else {
                dateCardY + dateCardPlaceable.height
            }
            val bodyMaxHeight = (constraints.maxHeight - headerBottomY).coerceAtLeast(0)
            val bodyMaxHeightDp = with(density) { bodyMaxHeight.toDp() }
            val bodyPlaceable = subcompose(ROOM_LIST_HEADER_BODY_SLOT) {
                RoomListHeaderBody(
                    roomListChipsState = state.roomListChipsState,
                    processIntent = processIntent,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = bodyMaxHeightDp)
                        .fillMaxHeight(),
                    content = content,
                )
            }.first().measure(
                childConstraints.copy(maxHeight = bodyMaxHeight),
            )
            val layoutWidth = maxOf(
                topBarPlaceable.width,
                dateCardPlaceable.width,
                bodyPlaceable.width,
            ).coerceIn(constraints.minWidth, constraints.maxWidth)
            val layoutHeight = (headerBottomY + bodyPlaceable.height)
                .coerceIn(constraints.minHeight, constraints.maxHeight)

            layout(layoutWidth, layoutHeight) {
                if (isBottomSheetAtTop) {
                    topBarPlaceable.placeRelative(0, 0)
                } else {
                    dateCardPlaceable.placeRelative(0, dateCardY)
                }
                bodyPlaceable.placeRelative(0, headerBottomY)
            }
        }
    }

    @Composable
    private fun RoomListItemsWithSummary(
        listState: LazyListState,
        listItems: List<RoomListComposeItem>,
        listContentBottomPadding: Dp,
        processIntent: (RoomListIntent) -> Unit,
    ) {
        val coroutineScope = rememberCoroutineScope()

        StickyHeaderOverlayList(
            // since there is a shadow (shadow02) in sticky header, need clipToBounds to avoid show shadow at top side.
            modifier = Modifier
                .fillMaxSize()
                .clipToBounds(),
            listState = listState,
            resolveStickyTarget = { context ->
                roomSummaryScrollTarget(context, listItems)
            },
            listContent = {
                RoomListItems(
                    listState = listState,
                    listItems = listItems,
                    listContentBottomPadding = listContentBottomPadding,
                    processIntent = processIntent,
                )
            },
            stickyHeader = { roomTile ->
                val roomTileState = roomTile.viewState
                RoomStickyHeader(
                    modifier = Modifier
                        .fillMaxWidth()
                        .shadow02()
                        .background(colors.contentBackground),
                    imageUrl = roomTileState.galleryTileItems.firstOrNull()?.imageURL.orEmpty(),
                    description = roomTileState.roomTypeDescription
                        ?: roomTile.roomTypeDescription.orEmpty(),
                    onCollapseClick = {
                        roomTile.roomTypeLowestRate.roomTypeId?.let { roomTypeId ->
                            val scrollDistance = roomTileScrollDistance(
                                listState = listState,
                                listItems = listItems,
                                roomTypeId = roomTypeId,
                            )
                            roomTile.toggleRatesExpanded(
                                processIntent = processIntent,
                                roomModel = roomTile.roomModel
                            )
                            scrollDistance?.let { distance ->
                                coroutineScope.launch {
                                    listState.animateScrollBy(
                                        value = distance,
                                        animationSpec = roomCardExpandAnimationSpec(),
                                    )
                                }
                            }
                        }
                    },
                )
            },
        )
    }

    @Composable
    private fun RoomListItems(
        listState: LazyListState,
        listItems: List<RoomListComposeItem>,
        listContentBottomPadding: Dp,
        processIntent: (RoomListIntent) -> Unit,
    ) {
        val navigationBarBottomPadding = rememberNavigationBarBottomPadding()
        val bottomPadding = maxOf(listContentBottomPadding, navigationBarBottomPadding) + 18.dp

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            state = listState,
            contentPadding = PaddingValues(
                top = generalDimens.space_medium,
                bottom = bottomPadding,
            ),
        ) {
            itemsIndexed(
                items = listItems,
                contentType = { _, item -> item.contentType },
                key = { index, item -> item.key(index) }
            ) { _, item ->
                item.Content(processIntent = processIntent)
            }
        }
    }

    private fun roomTileScrollDistance(
        listState: LazyListState,
        listItems: List<RoomListComposeItem>,
        roomTypeId: String,
    ): Float? {
        val index = listItems.indexOfFirst { item ->
            item is RoomTileItem && item.roomTypeLowestRate.roomTypeId == roomTypeId
        }
        if (index < 0) return null

        val layoutInfo = listState.layoutInfo
        val viewportStart = layoutInfo.viewportStartOffset
        val viewportEnd = layoutInfo.viewportEndOffset

        return layoutInfo.visibleItemsInfo
            .find { it.index == index }
            ?.takeIf { item ->
                item.offset < viewportStart ||
                    item.offset + item.size > viewportEnd
            }
            ?.let { item ->
                (item.offset - viewportStart).toFloat().takeUnless(Float::isZero)
            }
    }

    private data class RoomListHeaderMorphState(
        val isBottomSheetAtTop: Boolean,
        val headerProgress: Float,
    )
}

@MrtPreview
@Composable
private fun RoomListViewContainerPreview() {
    BonvoyTheme {
        RoomListUi().BuildUI(
            state = RoomListState(
                isPropertyLoading = false,
                hotelName = "上海国际旅游度假区万怡酒店",
                customBrandHeaderInfo = CustomBrandHeaderInfo(
                    customBrandDescription = "崭新住宿方式，精彩体验尽享",
                    customBrandButtonText = "出行须知"
                ),
                datesSelected = "Jan 11- Jan 15",
                roomsAndGuestsSelected = "1 Room, 1 Guest"
            ),
            processIntent = {},
        )
    }
}
