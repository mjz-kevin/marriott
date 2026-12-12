@file:OptIn(ExperimentalMaterialApi::class)

package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.FloatingButton
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.core.android_components.view.rememberNavigationBarBottomPadding
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsAction
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsState
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsViewModel
import kotlinx.coroutines.launch

@Composable
fun SearchResultsView(
        viewModel: SearchResultsViewModel
) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    SearchResultsViewContent(
            state = state,
            propertyHashCodeForPosition = remember { viewModel::propertyHashCodeForPosition },
            updateSearchAreaButtonVisibility = remember { viewModel::updateSearchAreaButtonVisibility },
            updateHotelCarouselVisibility = remember { viewModel::updateHotelCarouselVisibility },
            updateMapViewState = remember { viewModel::updateMapViewState },
            addMapAnalytics = remember { viewModel::addMapAnalytics },
            updateScrollTopState = remember { viewModel::updateScrollTopState },
            resetSearchUIMode = remember { viewModel::resetSearchUIMode },
            onAction = remember { viewModel::onAction }
    )
}

@OptIn(ExperimentalComposeUiApi::class)
@Composable
private fun SearchResultsViewContent(
        state: SearchResultsState,
        propertyHashCodeForPosition: (position: Int) -> Int,
        updateSearchAreaButtonVisibility: (Boolean) -> Unit,
        updateHotelCarouselVisibility: (Boolean) -> Unit,
        updateMapViewState: (Boolean) -> Unit,
        addMapAnalytics: () -> Unit,
        updateScrollTopState: (Boolean) -> Unit,
        resetSearchUIMode: suspend () -> Unit,
        onAction: (SearchResultsAction) -> Unit
) {
    val density = LocalDensity.current
    var mapController by remember { mutableStateOf<MapController?>(null) }
    val navigationBarBottomPadding = rememberNavigationBarBottomPadding()
    val bottomSheetPeekHeight = 64.dp + navigationBarBottomPadding
    val bottomSheetPeekHeightPx = with(density) { bottomSheetPeekHeight.toPx() }
    val mapOverlayBottomPadding = bottomSheetPeekHeight + 16.dp
    var rootViewHeight by rememberSaveable { mutableIntStateOf(0) }
    var headerHeight by rememberSaveable { mutableIntStateOf(0) }
    val bottomSheetContainerHeight by rememberSaveable(rootViewHeight, headerHeight) {
        val height = rootViewHeight - headerHeight + bottomSheetPeekHeightPx
        mutableFloatStateOf(height)
    }
    val bottomSheetScrollHeight by rememberSaveable(rootViewHeight, headerHeight) {
        val height = rootViewHeight - headerHeight
        mutableFloatStateOf(height.toFloat())
    }
    val bottomSheetHalfHeight =
            remember(rootViewHeight) { with(density) { (rootViewHeight * 0.56f).toDp() } }
    var bottomSheetOffsetInitialValue by rememberSaveable(
            bottomSheetContainerHeight, bottomSheetHalfHeight
    ) {
        val offset = with(density) { bottomSheetContainerHeight - bottomSheetHalfHeight.toPx() }
        mutableFloatStateOf(offset)
    }
    val bottomSheetOffset = remember(bottomSheetContainerHeight, bottomSheetHalfHeight) {
        Animatable(bottomSheetOffsetInitialValue)
    }
    val isFullyExpanded by remember(bottomSheetOffset) { derivedStateOf { bottomSheetOffset.value == 0f } }
    val scope = rememberCoroutineScope()
    val pagerState = rememberPagerState { state.resultsCarouselItems.size }
    val pagerAnimationScope = rememberCoroutineScope()
    val showMapView by remember(bottomSheetOffset) { derivedStateOf { bottomSheetOffset.value == bottomSheetScrollHeight } }

    LaunchedEffect(bottomSheetOffset.value) {
        bottomSheetOffsetInitialValue = bottomSheetOffset.value
    }

    LaunchedEffect(showMapView) {
        updateMapViewState(showMapView)
    }

    fun animateBottomSheetToBottomAnchor() {
        scope.launch {
            bottomSheetOffset.animateTo(
                bottomSheetScrollHeight, animationSpec = spring(
                    stiffness = Spring.StiffnessVeryLow
                )
            )
        }
    }

    fun animateBottomSheetToTopAnchor() {
        scope.launch {
            bottomSheetOffset.animateTo(
                0f, animationSpec = spring(
                    stiffness = Spring.StiffnessVeryLow
                )
            )
        }
    }

    Box(
            modifier = Modifier
                .onSizeChanged {
                    rootViewHeight = it.height
                }
                .semantics { testTagsAsResourceId = true }
    ) {
        SearchResultsMapView(
                isLoading = state.isLoading,
                onMarkerClick = { onAction(SearchResultsAction.OnMarkerClick(it)) },
                updateHotelCarouselVisibility = updateHotelCarouselVisibility,
                updateSearchAreaButtonVisibility = updateSearchAreaButtonVisibility,
                onMapReady = { controller ->
                    mapController = controller
                },
                collapsedBottomSheet = {
                    scope.launch {
                        bottomSheetOffset.animateTo(
                                (bottomSheetContainerHeight - bottomSheetPeekHeightPx).toFloat()
                        )
                    }
                },
                modifier = Modifier.padding(top = with(density) { headerHeight.toDp() }),
        )
        Box(
                contentAlignment = Alignment.TopCenter,
                modifier = Modifier.fillMaxSize()
        ) {
            if (state.shouldShowSearchAreaButton) {
                PrimaryButton(
                        modifier = Modifier.padding(
                                top = 142.dp + generalDimens.space_xlarge
                        ),
                        label = stringResource(R.string.SEARCH_THIS_AREA),
                        type = PrimaryButton.Type.SMALL,
                        loadingText = stringResource(R.string.SEARCH_RESULTS_SEARCHING),
                        isLoading = state.isLoading
                ) {
                    mapController?.apply {
                        mapCenter()?.let {
                            onAction(SearchResultsAction.SearchAreaWithLatLong(it))
                            clearMarkers()
                        }
                    }
                }
            }
            if (state.isHotelCarouselVisible) {
                SearchResultsCarouselView(
                        pagerState = pagerState,
                        resultsCarouselItems = state.resultsCarouselItems,
                        onHotelInfoCardClick = {
                            onAction(SearchResultsAction.OnHotelInfoCardClick(it))
                        },
                        onCardViewRateClick = {
                            onAction(SearchResultsAction.OnCardViewRateClick(it))
                        },
                        onCardFavoriteClick = {
                            onAction(SearchResultsAction.OnCardFavoriteClick(it))
                        },
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = mapOverlayBottomPadding)
                )
            } else {
                FloatingButton(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = mapOverlayBottomPadding),
                        label = stringResource(
                                R.string.SEARCH_RESULTS_MAP_AREA_OVERLAY_BUTTON_LIST
                        ),
                        icon = R.drawable.ic_list_view_10,
                        backgroundColor = colors.contentBackground
                ) {
                    animateBottomSheetToTopAnchor()
                }
            }
            SearchResultsBottomSheet(
                    isLoading = state.isLoading,
                    isUsePoints = state.isSearchUsePoints,
                    fullHeight = bottomSheetContainerHeight,
                    halfHeight = bottomSheetHalfHeight,
                    peekHeight = bottomSheetPeekHeight,
                    bottomSheetOffset = bottomSheetOffset,
                    searchResultNumber = state.resultsCount ?: 0,
                    groupedResultsListItems = state.groupedResultsListItems,
                    pointMessage = state.pointMessage,
                    rewardMessage = state.rewardMessage,
                    errorEmptyItem = state.errorEmptyItem,
                    shouldListViewScrollToTop = state.shouldListViewScrollToTop,
                    updateScrollTopState = updateScrollTopState,
                    onHotelInfoTileClick = {
                        onAction(SearchResultsAction.OnHotelInfoTileClick(it))
                    },
                    onGalleryImageClick = { item, ratePair, propertyLARModel ->
                        onAction(
                                SearchResultsAction.OnGalleryImageClick(
                                        item, ratePair, propertyLARModel
                                )
                        )
                    },
                    onFavoriteClick = { onAction(SearchResultsAction.OnFavoriteClick(it)) },
                    onViewRateButtonClick = {
                        onAction(SearchResultsAction.OnViewRateButtonClick(it))
                    },
                    onErrorActionSelect = {
                        onAction(SearchResultsAction.OnErrorActionSelect(it))
                    },
                    onRewardItemClick = {
                        onAction(SearchResultsAction.OnRewardItemClick)
                    },
                    addMapAnalytics = addMapAnalytics,
                    modifier = Modifier
                            .padding(
                                    top = remember(headerHeight) {
                                        if (headerHeight > 0) with(
                                                density
                                        ) { headerHeight.toDp() - bottomSheetPeekHeight } else 0.dp
                                    })
            )
            if (state.isQuickAccessFilterHeaderView) {
                SearchResultsQuickAccessFilterHeaderView(
                    modifier = Modifier.onSizeChanged { headerHeight = it.height },
                    locationSearchText = state.uiHeaderLocation,
                    onBackClick = { onAction(SearchResultsAction.OnBackClick) },
                    onSearchResultsHeaderClick = {
                        onAction(SearchResultsAction.OnSearchResultsHeaderClick)
                    },
                    uiStartDate = state.uiHeaderStartDate,
                    uiEndDate = state.uiHeaderEndDate,
                    filterChipItem = state.filterChipItem,
                    sortChipItem = state.sortChipItem,
                    usePoints = state.isSearchUsePoints,
                    onSortButtonClick = { onAction(SearchResultsAction.OnSortButtonClick) },
                    onFilterButtonClick = { onAction(SearchResultsAction.OnFilterButtonClick) },
                    onUsePointsToggle = {
                        onAction(SearchResultsAction.OnUsePointsToggle)
                    },
                    numberOfRooms = state.uiHeaderNumberOfRooms,
                    numberOfGuests = state.uiHeaderNumberOfGuests,
                    isPetsIncluded = state.uiHeaderIsPetsIncluded,
                    quickAccessFilterStates = state.quickAccessFilterStates,
                    quickAccessFilterPositionResetIndicator = state.quickAccessFilterPositionResetIndicator,
                    onQuickAccessFilterClick = { onAction(SearchResultsAction.OnQuickAccessFilterClick(it)) }
                )
            } else {
                SearchResultsHeaderView(
                    modifier = Modifier.onSizeChanged { headerHeight = it.height },
                    locationSearchText = state.uiHeaderLocation,
                    onBackClick = { onAction(SearchResultsAction.OnBackClick) },
                    onSearchResultsHeaderClick = {
                        onAction(SearchResultsAction.OnSearchResultsHeaderClick)
                    },
                    uiStartDate = state.uiHeaderStartDate,
                    uiEndDate = state.uiHeaderEndDate,
                    filterChipItem = state.filterChipItem,
                    sortChipItem = state.sortChipItem,
                    usePoints = state.isSearchUsePoints,
                    onSortButtonClick = { onAction(SearchResultsAction.OnSortButtonClick) },
                    onFilterButtonClick = { onAction(SearchResultsAction.OnFilterButtonClick) },
                    onUsePointsToggle = {
                        onAction(SearchResultsAction.OnUsePointsToggle)
                    },
                    numberOfRooms = state.uiHeaderNumberOfRooms,
                    numberOfGuests = state.uiHeaderNumberOfGuests,
                    isPetsIncluded = state.uiHeaderIsPetsIncluded
                )
            }

            if (state.isTopModalVisible) {
                SearchResultsTopModal(
                        locationText = state.uiTopModalLocation,
                        uiStartDate = state.uiTopModalStartDate,
                        uiEndDate = state.uiTopModalEndDate,
                        showTopModalFlexibleDateText = state.showTopModalFlexibleDateText,
                        numberOfRooms = state.uiTopModalNumberOfRooms,
                        numberOfGuests = state.uiTopModalNumberOfGuests,
                        isPetsIncluded = state.uiTopModalIsPetsIncluded,
                        specialRatesText = state.uiTopModalSpecialRatesText,
                        isUsePoints = state.isTopModalUsePoints,
                        pointMessage = state.pointMessage,
                        rewardMessage = state.rewardMessage,
                        onTopModalClose = {
                            onAction(SearchResultsAction.OnTopModalCloseClick)
                        },
                        onLocationClick = {
                            onAction(SearchResultsAction.OnTopModalLocationClick)
                        },
                        onDateClick = { onAction(SearchResultsAction.OnTopModalDateClick) },
                        onRoomGuestsClick = {
                            onAction(SearchResultsAction.OnTopModalRoomGuestsClick)
                        },
                        onSpecialRatesClick = {
                            onAction(SearchResultsAction.OnTopModalSpecialRatesClick)
                        },
                        onUsePointsCheckedChange = {
                            onAction(SearchResultsAction.OnUsePointsClick)
                        },
                        onRewardToolTipClick = { onAction(SearchResultsAction.OnRewardItemClick) },
                        onApplyButtonClick = {
                            onAction(SearchResultsAction.OnTopModalApplyClick)
                        },
                )
            }
            if (isFullyExpanded) {
                FloatingButton(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp + navigationBarBottomPadding),
                        label = stringResource(R.string.SEARCH_RESULTS_MAP_AREA_OVERLAY_BUTTON_MAP),
                        icon = R.drawable.ic_map_10,
                        backgroundColor = colors.contentBackground
                ) {
                    animateBottomSheetToBottomAnchor()
                }
            }
        }
    }

    LaunchedEffect(state.searchUIMode) {
        state.searchUIMode?.let {
            when (state.searchUIMode ) {
                SearchModel.SearchUIMode.ListView -> animateBottomSheetToTopAnchor()
                SearchModel.SearchUIMode.MapView -> animateBottomSheetToBottomAnchor()
            }
            resetSearchUIMode()
        }
    }

    LaunchedEffect(
        mapController,
        state.selectedHotelCardTilePropertyCode,
        state.resultsCarouselItems,
    ) {
        mapController?.run {
            if (state.selectedHotelCardTilePropertyCode != null) {
                selectMapMarker(state.selectedHotelCardTilePropertyCode)
            } else {
                updatePreviouslySelectedMarkerId(null)
            }
        }
    }

    LaunchedEffect(
        mapController,
            state.resultsListItems,
            state.isFullPrice,
            state.isCategorySearch,
            state.hasLocation,
            state.searchLocationLat,
            state.searchLocationLong
    ) {
        mapController?.run {
            setMapMarkers(
                resultsListItems = state.resultsListItems,
                isFullPrice = state.isFullPrice,
                isCategorySearch = state.isCategorySearch,
                hasLocation = state.hasLocation,
                searchLocationLat = state.searchLocationLat,
                searchLocationLong = state.searchLocationLong,
                moveCamera = false,
            )

            val propertyCode = state.selectedHotelCardTilePropertyCode
            when {
                propertyCode != null -> {
                    selectMapMarker(
                        propertyCode = propertyCode,
                        moveCamera = false,
                    )
                }
                state.hasLocation -> {
                    moveCameraCenter(lat = state.searchLocationLat, long = state.searchLocationLong)
                }
            }
        }
    }

    LaunchedEffect(
        pagerState.settledPage,
        state.resultsCarouselItems,
    ) {
        if (state.isHotelCarouselVisible && pagerState.isScrollInProgress.not()) {
            val propertyHashCode = propertyHashCodeForPosition(pagerState.settledPage)
            onAction(SearchResultsAction.RestoreSelectedProperty(propertyHashCode))
        }
    }

    val targetHotelCardTileIndex by remember(
        state.selectedHotelCardTilePropertyCode,
        state.resultsCarouselItems,
    ) {
        derivedStateOf {
            state.selectedHotelCardTilePropertyCode?.run {
                state.resultsCarouselItems.indexOfFirst { it.propertyCode == this }
            } ?: -1
        }
    }

    LaunchedEffect(
        targetHotelCardTileIndex,
        state.resultsCarouselItems.size,
    ) {
        if (targetHotelCardTileIndex in 0 until state.resultsCarouselItems.size) {
            pagerAnimationScope.launch {
                pagerState.animateScrollToPage(
                    page = targetHotelCardTileIndex,
                    animationSpec = spring(stiffness = Spring.StiffnessVeryLow)
                )
            }
        } else {
            pagerState.scrollToPage(0)
        }
    }

    HandleLocationChanged(
        state = state,
        mapController = mapController,
        onAction = onAction,
    )

    DisposableEffect(Unit) {
        onDispose {
            mapController?.updatePreviouslySelectedMarkerId(null)
        }
    }
}

@Composable
private fun HandleLocationChanged(
    state: SearchResultsState,
    mapController: MapController?,
    onAction: (SearchResultsAction) -> Unit,
) {
    val isResultsListItemsNotEmpty by remember(state.resultsCarouselItems) {
        derivedStateOf(state.resultsCarouselItems::isNotEmpty)
    }

    LaunchedEffect(
        mapController,
        state.searchLocationLat,
        state.searchLocationLong,
        isResultsListItemsNotEmpty,
    ) {
        if (isResultsListItemsNotEmpty) {
            mapController?.selectMapMarker(
                propertyCode = if (state.selectedHotelCardTilePropertyCode == null ||
                    state.resultsCarouselItems.none { it.propertyCode == state.selectedHotelCardTilePropertyCode }
                ) {
                    val propertyCode = state.resultsCarouselItems.getOrNull(0)?.propertyCode ?: return@LaunchedEffect
                    onAction(SearchResultsAction.RestoreSelectedProperty(propertyCode.hashCode()))
                    propertyCode
                } else {
                    state.selectedHotelCardTilePropertyCode
                }
            )
        }
    }
}

@Composable
fun RateToolTipsMessageView(
        message: String,
        modifier: Modifier = Modifier
) {
    Column(
            modifier = modifier
                    .size(311.dp, 56.dp)
    ) {
        Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(generalDimens.border_radius_m))
                    .background(colors.messageBackground)
                    .padding(
                        vertical = generalDimens.space_medium,
                        horizontal = generalDimens.space_demi_large
                    )
        ) {
            Text(
                    text = message,
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.INVERSE,
                    textAlign = TextAlign.Center

            )
        }
        Icon(
                painterResource(R.drawable.ic_down_triangle),
                contentDescription = null,
                modifier = Modifier
                        .padding(start = generalDimens.space_demi_large),
                tint = colors.messageBackground
        )
    }
}

private fun MapController.selectMapMarker(
    propertyCode: String,
    moveCamera: Boolean = true,
) {
    val propertyHashCode = propertyCode.hashCode()
    if (moveCamera || propertyHashCode != getPreviouslySelectedMarkerId()) {
        selectMarker(
            markerId = propertyHashCode,
            moveCamera = moveCamera,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RateToolTipsMessageViewPreview() {
    BonvoyTheme {
        RateToolTipsMessageView(
                message = stringResource(R.string.PROPERTY_SEARCH_RATING_TOOLTIPS_SOURCE)
        )
    }
}


@Preview
@Composable
private fun SearchResultsViewContentPreview() {
    BonvoyTheme {
        SearchResultsViewContent(
            state = SearchResultsState(
                uiHeaderLocation = "中国江苏省南京市",
                resultsCount = 60,
                shouldShowSearchAreaButton = true,
            ),
            updateHotelCarouselVisibility = {},
            updateSearchAreaButtonVisibility = {},
            updateMapViewState = {},
            propertyHashCodeForPosition = { 0 },
            updateScrollTopState = {},
            addMapAnalytics = {},
            onAction = {},
            resetSearchUIMode = {}
        )
    }
}
