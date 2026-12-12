package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.isZero
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductModel
import com.marriott.mrt.v10.core.persistence.models.rooms_rates.RoomTypeLowestRate
import com.marriott.mrt.v10.features.booking.sub_features.custom_brands.utils.CustomBrandHeaderInfo
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model.RoomRateListState
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view_model.RoomRateListViewModel
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.DateAndRoomGuestCard
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

@Composable
fun RoomRateListView(viewModel: RoomRateListViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    RoomRateListViewContainer(
        state = state,
        onBackClick = viewModel::onBackClicked,
        onPullRefresh = viewModel::forceRefreshRoomsOnPullDown,
        onHotelClick = viewModel::onHotelClicked,
        onCustomBrandsHeaderButtonClick = viewModel::onCustomBrandsHeaderButtonClicked,
        onDateClick = viewModel::onDatesClicked,
        onRoomGuestClick = viewModel::onRoomsGuestsClicked,
        onRoomDetailsSelected = viewModel::onRoomDetailsSelected,
        onRoomSelected = viewModel::onRoomSelected,
        onRateDetailsSelected = viewModel::onRateDetailsSelected,
        onMandatoryFeesDetailsSelected = viewModel::onMandatoryFeesDetailsSelected,
        onGalleryImageClick = viewModel::onGalleryImageClicked
    )
}

private const val BOTTOM_SHEET_PEEK_HEIGHT_RATIO_HIGH = 0.67f
private const val BOTTOM_SHEET_PEEK_HEIGHT_RATIO_DEFAULT = 0.6f

@SuppressWarnings("LongParameterList", "LongMethod")
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RoomRateListViewContainer(
    state: RoomRateListState,
    onBackClick: () -> Unit,
    onPullRefresh: () -> Unit,
    onHotelClick: () -> Unit,
    onCustomBrandsHeaderButtonClick: () -> Unit,
    onDateClick: () -> Unit,
    onRoomGuestClick: () -> Unit,
    onRoomDetailsSelected: (RoomProductModel?) -> Unit,
    onRoomSelected: (RoomTypeLowestRate) -> Unit,
    onRateDetailsSelected: (RoomTypeLowestRate) -> Unit,
    onMandatoryFeesDetailsSelected: () -> Unit,
    onGalleryImageClick: (RoomTypeLowestRate?, RoomGalleryTileComposeItem) -> Unit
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

        RoomRateListViewContent(
            state = state,
            peekHeight = peekHeight,
            onHeroAnchorBottomMeasured = { heroAnchorBottomPx = it },
            onBackClick = onBackClick,
            onPullRefresh = onPullRefresh,
            onDateClick = onDateClick,
            onRoomGuestClick = onRoomGuestClick,
            onRoomDetailsSelected = onRoomDetailsSelected,
            onRoomSelected = onRoomSelected,
            onRateDetailsSelected = onRateDetailsSelected,
            onMandatoryFeesDetailsSelected = onMandatoryFeesDetailsSelected,
            onHotelClick = onHotelClick,
            onCustomBrandsHeaderButtonClick = onCustomBrandsHeaderButtonClick,
            onGalleryImageClick = onGalleryImageClick
        )
    }
}

@SuppressWarnings("LongParameterList")
@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
private fun RoomRateListViewContent(
    state: RoomRateListState,
    peekHeight: Float,
    onHeroAnchorBottomMeasured: (Float) -> Unit,
    onBackClick: () -> Unit,
    onPullRefresh: () -> Unit,
    onDateClick: () -> Unit,
    onRoomGuestClick: () -> Unit,
    onRoomDetailsSelected: (RoomProductModel?) -> Unit,
    onRoomSelected: (RoomTypeLowestRate) -> Unit,
    onRateDetailsSelected: (RoomTypeLowestRate) -> Unit,
    onMandatoryFeesDetailsSelected: () -> Unit,
    onHotelClick: () -> Unit,
    onCustomBrandsHeaderButtonClick: () -> Unit,
    onGalleryImageClick: (RoomTypeLowestRate?, RoomGalleryTileComposeItem) -> Unit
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
    val refreshState = rememberPullRefreshState(state.isRefreshing, onPullRefresh)
    var isBottomSheetAtTop by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        snapshotFlow { sheetState.bottomSheetState.requireOffset() }
            .collect { offset ->
                isBottomSheetAtTop = offset.isZero()
            }
    }
    Box(modifier = Modifier.pullRefresh(refreshState)) {
        BottomSheetScaffold(
            sheetSwipeEnabled = sheetSwipeEnabled,
            sheetPeekHeight = peekHeight.dp,
            sheetDragHandle = { },
            sheetContent = {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(colors.contentBackground)
                ) {
                    RoomRateListHeader(
                        state,
                        isBottomSheetAtTop,
                        onBackClick,
                        onDateClick,
                        onRoomGuestClick
                    )
                    if (state.isOnePageRlmEnabled) {
                        OnePageRoomRateListItems(
                            state,
                            listState,
                            onRoomDetailsSelected,
                            onRoomSelected,
                            onRateDetailsSelected,
                            onMandatoryFeesDetailsSelected,
                            onGalleryImageClick
                        )
                    } else {
                        RoomRateListItems(
                            state,
                            listState,
                            onRoomDetailsSelected,
                            onRoomSelected,
                            onRateDetailsSelected,
                            onMandatoryFeesDetailsSelected,
                            onGalleryImageClick
                        )
                    }
                }
            },
            sheetShadowElevation = generalDimens.shadow_04,
            scaffoldState = sheetState
        ) { innerPaddings ->
            RoomRateListHeroView(
                modifier = Modifier,
                innerPadding = innerPaddings,
                state = state,
                onHeroAnchorBottomMeasured = onHeroAnchorBottomMeasured,
                onHotelClick = onHotelClick,
                onBackClick = onBackClick,
                onCustomBrandsHeaderButtonClick = onCustomBrandsHeaderButtonClick
            )
        }
        PullRefreshIndicator(state.isRefreshing, refreshState, Modifier.align(Alignment.TopCenter))
    }
}

@Composable
private fun RoomRateListHeader(
    state: RoomRateListState,
    isBottomSheetAtTop: Boolean,
    onBackClick: () -> Unit,
    onDateClick: () -> Unit,
    onRoomGuestClick: () -> Unit
) {
    if (state.isPropertyLoading) {
        RoomRateListHeaderSkeleton()
    } else {
        when {
            isBottomSheetAtTop -> RoomRateListTopAppBar(state.hotelName) { onBackClick() }
            else -> {
                DateAndRoomGuestCard(
                    modifier = Modifier
                        .padding(horizontal = generalDimens.space_large)
                        .padding(top = generalDimens.space_demi_xlarge),
                    dateLabel = state.datesSelected,
                    roomGuestLabel = state.roomsAndGuestsSelected,
                    onDatesClick = onDateClick,
                    onRoomsGuestsClick = onRoomGuestClick,
                )
            }
        }
    }
}

@SuppressWarnings("UnusedPrivateMember")
@MrtPreview
@Composable
private fun RoomListViewContainerPreview() {
    BonvoyTheme {
        RoomRateListViewContainer(
            state = RoomRateListState(
                isPropertyLoading = false,
                hotelName = "上海国际旅游度假区万怡酒店",
                customBrandHeaderInfo = CustomBrandHeaderInfo(
                    customBrandDescription = "崭新住宿方式，精彩体验尽享",
                    customBrandButtonText = "出行须知"
                ),
                datesSelected = "Jan 11- Jan 15",
                roomsAndGuestsSelected = "1 Room, 1 Guest"
            ),
            onBackClick = {},
            onPullRefresh = {},
            onHotelClick = {},
            onCustomBrandsHeaderButtonClick = {},
            onDateClick = {},
            onRoomGuestClick = {},
            onRoomDetailsSelected = {},
            onRoomSelected = {},
            onRateDetailsSelected = {},
            onMandatoryFeesDetailsSelected = {},
            onGalleryImageClick = { _, _ -> Unit }
        )
    }
}
