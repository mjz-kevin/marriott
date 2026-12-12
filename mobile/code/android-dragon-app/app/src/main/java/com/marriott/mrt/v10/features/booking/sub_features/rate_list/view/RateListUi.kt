package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.BottomSheetScaffold
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetScaffoldState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.extensions.isZero
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListIntent
import com.marriott.mrt.v10.features.booking.sub_features.rate_list.view_model.RateListState
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

private const val BOTTOM_SHEET_PEEK_HEIGHT_RATIO_DEFAULT = 0.75f

@Composable
fun BuildUIRateListScreen(
    state: RateListState,
    processIntent: (RateListIntent) -> Unit,
) {
    RateListViewContainer(
        state = state,
        processIntent = processIntent,
    )
}

@Composable
private fun RateListViewContainer(
    state: RateListState,
    processIntent: (RateListIntent) -> Unit,
) {
    BoxWithConstraints {
        val peekHeight by rememberSaveable(this.maxHeight) {
            val peekHeightRatio = BOTTOM_SHEET_PEEK_HEIGHT_RATIO_DEFAULT
            mutableFloatStateOf(this.maxHeight.value * peekHeightRatio)
        }

        RateListViewContent(
            state = state,
            peekHeight = peekHeight,
            processIntent = processIntent,
        )
    }
}

@Composable
@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterialApi::class)
private fun RateListViewContent(
    state: RateListState,
    peekHeight: Float,
    processIntent: (RateListIntent) -> Unit,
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
        snapshotFlow(sheetState.bottomSheetState::requireOffset).collect { offset ->
            isBottomSheetAtTop = offset.isZero()
        }
    }

    BottomSheetScaffold(
        sheetSwipeEnabled = sheetSwipeEnabled,
        sheetPeekHeight = peekHeight.dp,
        sheetDragHandle = { },
        sheetContent = {
            Column(
                modifier = Modifier.background(colors.contentBackground)
            ) {
                RateListHeader(
                    state = state,
                    isBottomSheetAtTop = isBottomSheetAtTop,
                    processIntent = processIntent,
                )
                RateListItems(
                    state = state,
                    listState = listState,
                    processIntent = processIntent
                )
            }
        },
        sheetContainerColor = colors.contentBackground,
        sheetShadowElevation = generalDimens.shadow_04,
        scaffoldState = sheetState
    ) { innerPaddings ->
        RateListGalleryView(
            modifier = Modifier,
            innerPadding = innerPaddings,
            galleryTileItems = state.galleryTileItems,
            currentImageNo = state.currentImageNo,
            processIntent = processIntent,
        )
    }
}

@Composable
private fun RateListHeader(
    state: RateListState,
    isBottomSheetAtTop: Boolean,
    modifier: Modifier = Modifier,
    processIntent: (RateListIntent) -> Unit
) {
    Column(modifier = modifier.fillMaxWidth()) {
        var contentViewHeightPx by rememberSaveable { mutableIntStateOf(0) }

        if (state.isLoading) {
            RateListHeaderSkeleton()
            Spacer(Modifier.height(generalDimens.space_large))
            HorizontalDivider(Modifier.padding(generalDimens.space_large))
        } else {
            Crossfade(isBottomSheetAtTop) { sheetAtTop ->
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .onSizeChanged {
                            if (contentViewHeightPx == 0) contentViewHeightPx = it.height
                        }
                ) {
                    if (sheetAtTop) {
                        val recommendedToolbarHeight = with(LocalDensity.current) {
                            contentViewHeightPx.toDp()
                        }
                        RateListTopToolbar(
                            title = state.roomName,
                            recommendedHeight = recommendedToolbarHeight,
                            processIntent = processIntent
                        )
                    } else {
                        RateListHeaderContentView(
                            roomName = state.roomName,
                            processIntent = processIntent,
                            modifier = Modifier
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RateListItems(
    state: RateListState,
    listState: LazyListState,
    processIntent: (RateListIntent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        state = listState
    ) {
        item {
            Spacer(Modifier.height(generalDimens.space_large))
        }
        itemsIndexed(
            items = state.rateCardListItems,
            contentType = { _, item -> item.contentType },
            key = { index, item -> item.key(index) }
        ) { _, item ->
            item.Content(processIntent = processIntent)
        }
    }
}

@MrtPreview
@Composable
private fun RoomListViewContainerPreview() {
    BonvoyTheme {
        BuildUIRateListScreen(
            state = RateListState(
                currentImageNo = 1,
                galleryTileItems = listOf(
                    RoomGalleryTileComposeItem(
                        imageURL = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg"
                    ),
                    RoomGalleryTileComposeItem(
                        imageURL = "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg"
                    )
                )
            ),
            processIntent = {},
        )
    }
}
