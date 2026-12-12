@file:OptIn(ExperimentalCoroutinesApi::class)

package com.marriott.mrt.v10.features.search.sub_features.location_input.view

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.BottomSheet
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.negativeHorizontalPadding
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.CityItem
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputOptionItem
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputState
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.LocationInputViewModel
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.RecentSearchItem
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.UiTopCityItem
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private const val LETTER_START_ITEM_POSITION = 4
private const val TOP_SIZE_CONFIG_NUMBER = 3
private const val LETTER_OFFSET_INCREMENT_NUMBER = 2000f

@Composable
fun LocationInputView(viewModel: LocationInputViewModel) {
    val state by viewModel.viewState.observeAsState(initial = viewModel.buildInitialState())

    LocationInputContentView(
            state = state,
            onLocationInputChange = remember { viewModel::onLocationInputQueryTextChanged },
            onTileItemSelect = remember { viewModel::onTileItemSelected },
            onLocationClick = remember { viewModel::onLocationClick },
            onLocationPermissionRequest = remember { viewModel::onLocationPermissionRequest },
            onLocationInputClear = remember { viewModel::onClearQueryTextClicked },
            onRecentSearchItemClick = remember { viewModel::onRecentSearchClick },
            onDeleteButtonClick = remember { viewModel::onDeleteButtonClick },
            onDeleteAllButtonClick = remember { viewModel::onDeleteAllButtonClick },
            onEnableRecentSearchesDeleteMode = remember { viewModel::onEnableRecentSearchesDeleteMode },
            onMapViewClick = remember { viewModel::onMapViewClick },
            onDismiss = remember { viewModel::onCancelSearchClicked },
            onCityItemClick = remember { viewModel::onCityItemClick }
    )
}

@Composable
fun LocationInputContentView(
        state: LocationInputState,
        onLocationInputChange: (String) -> Unit,
        onTileItemSelect: (LocationInputOptionItem) -> Unit,
        onLocationClick: () -> Unit,
        onLocationPermissionRequest: () -> Unit,
        onLocationInputClear: () -> Unit,
        onMapViewClick: () -> Unit,
        onRecentSearchItemClick: (String) -> Unit,
        onDeleteButtonClick: (String) -> Unit,
        onDeleteAllButtonClick: () -> Unit,
        onEnableRecentSearchesDeleteMode: () -> Unit,
        onCityItemClick: (UiTopCityItem) -> Unit,
        onDismiss: () -> Unit,
) {
    BottomSheet(
            onDismiss = onDismiss,
            title = stringResource(id = R.string.SEARCH_LOCATION_INPUT_TITLE),
            showTitleDivider = false,
            titleRowLeftView = {
                Row(
                        modifier = Modifier
                                .fillMaxHeight()
                                .clickable { onMapViewClick() },
                        verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                            painterResource(R.drawable.ic_map_10),
                            stringResource(R.string.CLOSE_ADA),
                            tint = colors.iconDefault,
                            modifier = Modifier.testTag("mapIcon")
                    )
                    Text(
                            text = stringResource(R.string.MAP_ADA),
                            type = Text.Type.BUTTON,
                            textSize = Text.Size.SMALL,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.testTag("mapLabel")

                    )
                }
            },
            modifier = Modifier.fillMaxSize()
    ) {
        var searchBarBottomOffsetY by remember { mutableFloatStateOf(0f) }
        // give a big initial offset to avoid show showAlphabeticScrollbar at beginning
        var letterAOffsetY by remember { mutableFloatStateOf(LETTER_OFFSET_INCREMENT_NUMBER) }
        val showAlphabeticScrollbar by remember {
            derivedStateOf {
                letterAOffsetY <= searchBarBottomOffsetY
            }
        }

        val lazyListState = rememberLazyListState()
        val isScrollInProgress = lazyListState.isScrollInProgress
        LaunchedEffect(isScrollInProgress) {
            searchBarBottomOffsetY = lazyListState.layoutInfo.viewportStartOffset.toFloat()
        }

        LaunchedEffect(state.locationInputOptionItems.size) {
            if (state.locationInputOptionItems.isNotEmpty()) {
                letterAOffsetY = searchBarBottomOffsetY + LETTER_OFFSET_INCREMENT_NUMBER
            }
        }

        Column(
                modifier = Modifier
                        .fillMaxSize()
                        .padding(
                                horizontal = generalDimens.space_xlarge
                        )
        ) {
            SearchSelectionsHeaderView(
                    modifier = Modifier.onGloballyPositioned {
                        searchBarBottomOffsetY = it.positionInRoot().y + it.size.height
                    },
                    onLocationInputChange = onLocationInputChange,
                    onLocationClick = onLocationClick,
                    onLocationPermissionRequest = onLocationPermissionRequest,
                    onLocationInputClear = onLocationInputClear,
                    searchQuery = state.searchQuery,
                    isLocationPermissionNotAllowed = state.isLocationPermissionNotAllowed,
                    showLocationInputOptionItems = state.locationInputOptionItems.isNotEmpty()
            )
            SearchSelectionsScrollableViewContent(
                    recentSearchItems = state.recentSearchItems,
                    onRecentSearchItemClick = onRecentSearchItemClick,
                    onDeleteButtonClick = onDeleteButtonClick,
                    onDeleteAllButtonClick = onDeleteAllButtonClick,
                    onEnableRecentSearchesDeleteMode = onEnableRecentSearchesDeleteMode,
                    onCityItemClick = onCityItemClick,
                    citiesListItems = state.citiesListItems,
                    lettersList = state.lettersList,
                    onLetterChanged = {
                        letterAOffsetY = it
                    },
                    showAlphabeticScrollbar = showAlphabeticScrollbar,
                    topImageCityItems = state.topImageCityItems,
                    topTextCityItems = state.topTextCityItems,
                    locationInputOptionItems = state.locationInputOptionItems,
                    onTileItemSelect = onTileItemSelect,
                    isRecentSearchLoading = state.isRecentSearchLoading,
                    isCityListLoading = state.isCityListLoading
            )

        }
    }
}

@Composable
fun SearchSelectionsHeaderView(
        searchQuery: String,
        isLocationPermissionNotAllowed: Boolean,
        showLocationInputOptionItems: Boolean,
        modifier: Modifier = Modifier,
        onLocationInputChange: (String) -> Unit,
        onLocationClick: () -> Unit,
        onLocationPermissionRequest: () -> Unit,
        onLocationInputClear: () -> Unit,
) {
    Column(
            modifier = modifier
    ) {
        LocationInputSearchBar(
                locationInput = searchQuery,
                onLocationInputChange = onLocationInputChange,
                onLocationClick = onLocationClick,
                onLocationInputClear = onLocationInputClear,
        )
        if (isLocationPermissionNotAllowed && !showLocationInputOptionItems) {
            LocationAccessNotAuthorizedView(
                    onLocationPermissionRequest = onLocationPermissionRequest
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SearchSelectionsScrollableViewContent(
        isRecentSearchLoading: Boolean,
        isCityListLoading: Boolean,
        recentSearchItems: List<RecentSearchItem>,
        citiesListItems: List<CityItem>,
        locationInputOptionItems: List<LocationInputOptionItem>,
        onCityItemClick: (UiTopCityItem) -> Unit,
        lettersList: List<String>,
        topImageCityItems: List<UiTopCityItem>,
        topTextCityItems: List<UiTopCityItem>,
        onRecentSearchItemClick: (String) -> Unit,
        onDeleteButtonClick: (String) -> Unit,
        onDeleteAllButtonClick: () -> Unit,
        onEnableRecentSearchesDeleteMode: () -> Unit,
        onLetterChanged: (Float) -> Unit,
        onTileItemSelect: (LocationInputOptionItem) -> Unit,
        showAlphabeticScrollbar: Boolean
) {

    val groupedTopImageCityItems = remember(topImageCityItems) {
        if (topImageCityItems.size != TOP_SIZE_CONFIG_NUMBER) {
            topImageCityItems.chunked(2)
        } else {
            emptyList()
        }
    }

    val groupedTopTextCityItems = remember(topTextCityItems) {
        topTextCityItems.chunked(4)
    }

    val lastLetter = remember(lettersList) { lettersList.lastOrNull() }
    val letterPositions = remember {
        mutableMapOf(Pair("A", LETTER_START_ITEM_POSITION))
    }
    var showLetterSelected by remember { mutableStateOf(false) }
    var currentSelectedLetter by remember { mutableStateOf("A") }
    val coroutineScope = rememberCoroutineScope()
    val letterCityMap by remember(citiesListItems) {
        mutableStateOf(citiesListItems.groupBy { it.letter })
    }
    LaunchedEffect(citiesListItems) {
        lettersList.forEachIndexed { index, letter ->
            val newPositionIndex = LETTER_START_ITEM_POSITION + index
            if (!letterPositions.containsKey(letter)) {
                letterPositions.put(letter, newPositionIndex)
            }
        }
    }
    val lazyListState = rememberLazyListState()
    val isScrollInProgress by remember { derivedStateOf { lazyListState.isScrollInProgress } }
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(isScrollInProgress) {
        if (isScrollInProgress) {
            keyboardController?.hide()
        }
    }

    LaunchedEffect(recentSearchItems.size) {
        if (recentSearchItems.isNotEmpty()) {
            lazyListState.scrollToItem(0)
        }
    }

    LaunchedEffect(locationInputOptionItems.size) {
        if (locationInputOptionItems.isNotEmpty()) {
            lazyListState.scrollToItem(0)
        }
    }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
                state = lazyListState
        ) {
            item {
                LocationSuggestionsView(
                        items = locationInputOptionItems,
                        onTileItemSelect = onTileItemSelect
                )
            }
            item {
                ContinueBookingView()
            }
            item {
                if (isRecentSearchLoading) {
                    RecentSearchSkeletonView()
                } else {
                    RecentSearchView(
                            items = recentSearchItems,
                            onRecentSearchItemClick = onRecentSearchItemClick,
                            onDeleteButtonClick = onDeleteButtonClick,
                            onDeleteAllButtonClick = onDeleteAllButtonClick,
                            onEnableRecentSearchesDeleteMode = onEnableRecentSearchesDeleteMode,
                            modifier = Modifier.negativeHorizontalPadding(
                                    generalDimens.space_xlarge
                            )
                    )
                }
            }

            if (isCityListLoading) {
                item {
                    CityListSkeletonView()
                }
            } else {
                if (citiesListItems.isNotEmpty()) {
                    item {
                        Text(
                                text = stringResource(
                                        R.string.SEARCH_LOCATION_TOP_DESTINATIONS_TITLE
                                ),
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.MEDIUM,
                                modifier = Modifier.padding(bottom = generalDimens.space_large)
                        )
                        if (topImageCityItems.size == TOP_SIZE_CONFIG_NUMBER) {
                            TopImageCityItemsView(
                                    topImageCityItems = topImageCityItems,
                                    onCityItemClick = onCityItemClick
                            )
                            Spacer(modifier = Modifier.height(generalDimens.space_medium))
                        } else {
                            groupedTopImageCityItems.forEach { groupedCities ->
                                TopImageCityItemsView(
                                        topImageCityItems = groupedCities,
                                        onCityItemClick = onCityItemClick
                                )
                                Spacer(modifier = Modifier.height(generalDimens.space_medium))
                            }
                        }
                        groupedTopTextCityItems.forEachIndexed { groupIndex, groupedCities ->
                            TopTextCityItemsView(
                                    topTextCityItems = groupedCities,
                                    onCityItemClick = onCityItemClick
                            )
                            if (groupIndex == groupedTopTextCityItems.lastIndex) {
                                Spacer(modifier = Modifier.height(generalDimens.space_xlarge))
                            } else {
                                Spacer(modifier = Modifier.height(generalDimens.space_medium))
                            }
                        }
                        Text(
                                text = stringResource(
                                        R.string.SEARCH_LOCATION_CHINA_CITIES_LIST_TITLE
                                ),
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.MEDIUM,
                                modifier = Modifier.padding(bottom = generalDimens.space_large)
                        )
                    }
                    letterCityMap.forEach { letter, cityList ->
                        item {
                            key(letter) {
                                Text(
                                        text = letter,
                                        type = Text.Type.OVERLINE,
                                        textSize = Text.Size.SMALL,
                                        colorType = Text.ColorType.DEFAULT,
                                        modifier = Modifier
                                                .onGloballyPositioned {
                                                    if (letter == "A") {
                                                        onLetterChanged(it.positionInRoot().y)
                                                    }
                                                }
                                                .fillMaxWidth()
                                                .background(colors.contentBackground)
                                                .padding(bottom = generalDimens.space_large)
                                )
                                cityList.forEachIndexed { index, cityItem ->
                                    Text(
                                            text = cityItem.localName,
                                            type = Text.Type.SUB_TITLE,
                                            textSize = Text.Size.SMALL,
                                            modifier = Modifier
                                                    .semantics {
                                                        contentDescription =
                                                                cityItem.itemContentDescription
                                                    }
                                                    .fillMaxWidth()
                                                    .padding(
                                                            bottom = if (index != cityList.lastIndex)
                                                                generalDimens.space_large else 0.dp
                                                    )
                                                    .clickable {
                                                        cityItem.onItemClick(
                                                                cityItem
                                                        )
                                                    })

                                }
                                if (letter != lastLetter) {
                                    CitiesDivider(
                                            modifier = Modifier.padding(
                                                    vertical = generalDimens.space_demi_xlarge
                                            )
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        if (showAlphabeticScrollbar) {
            AlphabeticScrollbar(
                    lettersList = lettersList,
                    onLetterSelect = { letter ->
                        if (letter != currentSelectedLetter) {
                            coroutineScope.launch {
                                letterPositions[letter]?.let { pos ->
                                    showLetterSelected = true
                                    currentSelectedLetter = letter
                                    lazyListState.scrollToItem(pos)
                                    delay(300)
                                    showLetterSelected = false
                                }
                            }
                        }
                    }
            )
            if (showLetterSelected) {
                Box(
                        Modifier
                                .background(colors.shadow03, RoundedCornerShape(10.dp))
                                .size(60.dp, 68.dp)
                                .align(Alignment.Center)
                ) {
                    Text(
                            text = currentSelectedLetter,
                            type = Text.Type.TITLE,
                            textSize = Text.Size.SMALL,
                            colorType = Text.ColorType.INVERSE,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.align(Alignment.Center)
                    )
                }
            }
        }
    }
}

@Preview(locale = "zh")
@Composable
private fun LocationInputContentViewPreview() {
    BonvoyTheme {
        LocationInputContentView(
                state = LocationInputState(),
                onTileItemSelect = {},
                onLocationInputChange = {},
                onMapViewClick = {},
                onLocationPermissionRequest = {},
                onDismiss = {},
                onLocationClick = {},
                onLocationInputClear = {},
                onRecentSearchItemClick = {},
                onDeleteButtonClick = {},
                onDeleteAllButtonClick = {},
                onEnableRecentSearchesDeleteMode = {},
                onCityItemClick = {}
        )
    }
}