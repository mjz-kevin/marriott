package com.marriott.mrt.v10.features.booking.sub_features.room_list.view

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.BottomSheetScaffold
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
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.isZero
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrandHeaderInfo
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListChipsState
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListState

object RoomListUi : BaseComposeUI<RoomListState, RoomListIntent>() {

    @Composable
    override fun BuildUI(
        state: RoomListState,
        processIntent: (RoomListIntent) -> Unit,
    ) {
        RoomListViewContainer(
            state = state,
            roomListChipsState = state.roomListChipsState,
            processIntent = processIntent,
        )
    }

    private const val BOTTOM_SHEET_PEEK_HEIGHT_RATIO_HIGH = 0.67f
    private const val BOTTOM_SHEET_PEEK_HEIGHT_RATIO_DEFAULT = 0.6f

    @OptIn(ExperimentalMaterial3Api::class)
    @Composable
    fun RoomListViewContainer(
        state: RoomListState,
        roomListChipsState: RoomListChipsState,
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
                roomListChipsState = roomListChipsState,
                onHeroAnchorBottomMeasured = { heroAnchorBottomPx = it },
                processIntent = processIntent,
            )
        }
    }

    @Composable
    @OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
    private fun RoomListViewContent(
        state: RoomListState,
        peekHeight: Float,
        roomListChipsState: RoomListChipsState,
        onHeroAnchorBottomMeasured: (Float) -> Unit,
        processIntent: (RoomListIntent) -> Unit,
    ) {
        val sheetState = rememberBottomSheetScaffoldState()
        val listState = rememberLazyListState()
        val isExpanded by remember {
            derivedStateOf {
                sheetState.bottomSheetState.currentValue == SheetValue.Expanded
            }
        }
        val sheetSwipeEnabled by remember {
            derivedStateOf {
                (listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0) || !listState.isScrollInProgress || !isExpanded
            }
        }

        var isBottomSheetAtTop by remember { mutableStateOf(false) }
        LaunchedEffect(Unit) {
            snapshotFlow(sheetState.bottomSheetState::requireOffset)
                .collect { offset ->
                    isBottomSheetAtTop = offset.isZero()
                }
        }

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
                            modifier = Modifier.verticalScroll(rememberScrollState()),
                            state = state,
                            isBottomSheetAtTop = isBottomSheetAtTop,
                            roomListChipsState = roomListChipsState,
                            processIntent = processIntent,
                        )
                        RoomListItems(
                            state = state,
                            listState = listState,
                            processIntent = processIntent,
                        )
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
        roomListChipsState: RoomListChipsState,
        processIntent: (RoomListIntent) -> Unit,
        modifier: Modifier = Modifier,
    ) {
        Column(modifier = modifier) {
            if (state.isPropertyLoading) {
                RoomListHeaderSkeleton()
            } else {
                if (isBottomSheetAtTop) {
                    RoomListTopAppBar(
                        title = state.hotelName,
                        processIntent = processIntent,
                    )
                } else {
                    DateAndRoomGuestCard(
                        modifier = Modifier
                            .padding(generalDimens.space_large)
                            .padding(top = generalDimens.space_medium),
                        dateLabel = state.datesSelected,
                        roomGuestLabel = state.roomsAndGuestsSelected,
                        onDatesClick = { processIntent(RoomListIntent.OnDatesClicked) },
                        onRoomsGuestsClick = { processIntent(RoomListIntent.OnRoomsGuestsClicked) }
                    )
                }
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
            }
        }
    }

    @Composable
    private fun RoomListItems(
        state: RoomListState,
        listState: LazyListState,
        processIntent: (RoomListIntent) -> Unit,
    ) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_medium),
            state = listState
        ) {
            itemsIndexed(
                items = if (state.isShowingOfferOnlyRooms) state.offerCardListItems else state.roomCardListItems,
                contentType = { _, item -> item.contentType },
                key = { index, item -> item.key(index) }
            ) { _, item ->
                item.Content(processIntent = processIntent)
            }
        }
    }
}

@MrtPreview
@Composable
private fun RoomListViewContainerPreview() {
    BonvoyTheme {
        RoomListUi.BuildUI(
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
