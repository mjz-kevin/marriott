package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ChipFilter
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.persistence.models.filter.Amenity
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.QuickAccessFilterState
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsChipItem
import kotlin.math.roundToInt

@SuppressWarnings("LongParameterList")
@Composable
fun SearchResultsQuickAccessFilterHeaderView(
    locationSearchText: String?,
    uiStartDate: String?,
    uiEndDate: String?,
    numberOfRooms: Int,
    numberOfGuests: Int,
    isPetsIncluded: Boolean,
    filterChipItem: SearchResultsChipItem?,
    sortChipItem: SearchResultsChipItem?,
    usePoints: Boolean,
    quickAccessFilterStates: List<QuickAccessFilterState>,
    quickAccessFilterPositionResetIndicator: Int,
    onSearchResultsHeaderClick: () -> Unit,
    onBackClick: () -> Unit,
    onFilterButtonClick: () -> Unit,
    onSortButtonClick: () -> Unit,
    onUsePointsToggle: () -> Unit,
    onQuickAccessFilterClick: (Amenity) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .shadow(elevation = 20.dp)
            .background(BonvoyTheme.colors.contentBackground)
            .padding(
                top = BonvoyTheme.generalDimens.space_medium,
                bottom = BonvoyTheme.generalDimens.space_large
            )
            .statusBarsPadding()
    ) {
        SearchResultsQuickAccessFilterAppBar(
            locationSearchText = locationSearchText,
            onBackClick = onBackClick,
            onFilterButtonClick = onFilterButtonClick,
            onSearchResultsHeaderClick = onSearchResultsHeaderClick,
            uiStartDate = uiStartDate,
            uiEndDate = uiEndDate,
            numberOfRooms = numberOfRooms,
            numberOfGuests = numberOfGuests,
            isPetsIncluded = isPetsIncluded,
            filterChipItem = filterChipItem
        )
        Spacer(Modifier.padding(bottom = BonvoyTheme.generalDimens.space_medium))
        SearchResultsQuickAccessFilterChipsView(
            sortChipItem = sortChipItem,
            usePoints = usePoints,
            quickAccessFilterStates = quickAccessFilterStates,
            quickAccessFilterPositionResetIndicator = quickAccessFilterPositionResetIndicator,
            onSortButtonClick = onSortButtonClick,
            onUsePointsToggle = onUsePointsToggle,
            onQuickAccessFilterClick = onQuickAccessFilterClick
        )
    }
}

@SuppressWarnings("LongParameterList", "LongComposableMethod")
@Composable
private fun SearchResultsQuickAccessFilterAppBar(
    locationSearchText: String?,
    uiStartDate: String?,
    uiEndDate: String?,
    numberOfRooms: Int,
    numberOfGuests: Int,
    isPetsIncluded: Boolean,
    filterChipItem: SearchResultsChipItem?,
    onSearchResultsHeaderClick: () -> Unit,
    onBackClick: () -> Unit,
    onFilterButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val numberOfRoomsText =
        pluralStringResource(R.plurals.ROOM_PLURAL, numberOfRooms, numberOfRooms)
    val numberOfGuestsText =
        pluralStringResource(R.plurals.NUMBER_OF_GUESTS_PLURAL, numberOfGuests, numberOfGuests)
    val petText = if (isPetsIncluded) stringResource(R.string.PETS_LABEL) else null
    val guestsRoomInfo = remember(numberOfRoomsText, numberOfGuestsText, petText) {
        " • " + listOfNotNull(numberOfRoomsText, numberOfGuestsText, petText).joinToString("，")
    }
    Row(
        modifier = modifier
            .padding(horizontal = BonvoyTheme.generalDimens.space_large)
            .fillMaxWidth()
            .height(54.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .padding(end = BonvoyTheme.generalDimens.space_medium)
                .size(36.dp)
                .clickable(onClick = onBackClick)
                .testTag("backButton")
        ) {
            Icon(
                painter = painterResource(
                    id = R.drawable.ic_arrow_back_10
                ),
                contentDescription = stringResource(R.string.BACK_ADA),
                tint = BonvoyTheme.colors.iconDefault,
                modifier = Modifier
                    .size(20.dp)
                    .align(alignment = Alignment.Center)
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .clip(shape = RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_card_default))
                .border(
                    width = BonvoyTheme.generalDimens.border_width_thin,
                    color = BonvoyTheme.colors.borderDefault,
                    shape = RoundedCornerShape(
                        BonvoyTheme.generalDimens.border_radius_card_default
                    )
                )
                .clickable(onClick = onSearchResultsHeaderClick)
                .padding(horizontal = BonvoyTheme.generalDimens.card_margin_default),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            locationSearchText?.let {
                Text(
                    text = locationSearchText,
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    textAlign = TextAlign.Start,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    modifier = Modifier
                        .clickable(onClick = onSearchResultsHeaderClick)
                        .testTag("searchedLocation")
                )
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    BonvoyTheme.generalDimens.space_small
                ),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (uiStartDate != null && uiEndDate != null) {
                    Text(
                        text = uiStartDate,
                        type = Text.Type.BODY,
                        textSize = Text.Size.XX_SMALL,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        colorType = Text.ColorType.ALTERNATE,
                        modifier = Modifier.testTag("startDate")
                    )
                    Image(
                        painter = painterResource(id = R.drawable.ic_arrow_forward_10),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAlt),
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = uiEndDate,
                        type = Text.Type.BODY,
                        textSize = Text.Size.XX_SMALL,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        colorType = Text.ColorType.ALTERNATE,
                        modifier = Modifier.testTag("endDate")

                    )
                }
                Text(
                    text = guestsRoomInfo,
                    type = Text.Type.BODY,
                    textSize = Text.Size.XX_SMALL,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier.testTag("guestRoomInfo")
                )
            }
        }

        val anyFilterSelected = filterChipItem?.filterCount != null && filterChipItem.filterCount > 0
        val selectedBgShape = RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_m)
        Box(
            Modifier
                .padding(start = BonvoyTheme.generalDimens.space_medium)
                .size(36.dp)
                .applyIf(anyFilterSelected) {
                    clip(selectedBgShape)
                }
                .applyIf(anyFilterSelected) {
                    background(color = BonvoyTheme.colors.actionTertiary)
                }
                .applyIf(anyFilterSelected) {
                    border(
                        width = BonvoyTheme.generalDimens.border_width_thin,
                        color = BonvoyTheme.colors.actionBorder,
                        shape = selectedBgShape
                    )
                }
                .clickable(onClick = onFilterButtonClick)
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_filter_10),
                contentDescription = null,
                tint = BonvoyTheme.colors.iconDefault,
                modifier = Modifier
                    .size(20.dp)
                    .align(alignment = Alignment.Center)
            )
        }
    }
}

@Composable
private fun SearchResultsQuickAccessFilterChipsView(
    sortChipItem: SearchResultsChipItem?,
    usePoints: Boolean,
    quickAccessFilterStates: List<QuickAccessFilterState>,
    quickAccessFilterPositionResetIndicator: Int,
    onSortButtonClick: () -> Unit,
    onUsePointsToggle: () -> Unit,
    onQuickAccessFilterClick: (Amenity) -> Unit,
) {
    val scrollState = rememberScrollState()
    LaunchedEffect(quickAccessFilterPositionResetIndicator) {
        scrollState.scrollTo(0)
    }
    val spaceWidthAfterDivider = BonvoyTheme.generalDimens.space_medium
    val firstItemInPixel = with(LocalDensity.current) { spaceWidthAfterDivider.toPx() }.roundToInt()
    val shouldShowShadow by remember {
        derivedStateOf {
            scrollState.value >= firstItemInPixel
        }
    }

    Row(
        modifier = Modifier.height(BonvoyTheme.generalDimens.space_xlarge),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Spacer(Modifier.width(BonvoyTheme.generalDimens.space_large))
        ChipFilter(
            label = stringResource(R.string.QUICK_ACCESS_FILTERS_POINTS),
            applied = usePoints,
            onClick = onUsePointsToggle,
        )
        Spacer(Modifier.width(BonvoyTheme.generalDimens.space_medium))
        ChipFilter(
            label = stringResource(R.string.PROPERTY_SEARCH_SORT_RESULTS_TITLE),
            activatedText = sortChipItem?.filterActivatedText,
            counter = sortChipItem?.filterCount,
            dropdownType = true,
            onClick = onSortButtonClick,
            modifier = Modifier
        )
        Spacer(Modifier.width(BonvoyTheme.generalDimens.space_medium))
        if (quickAccessFilterStates.isNotEmpty() && !shouldShowShadow) {
            VerticalDivider(
                modifier = Modifier.height(BonvoyTheme.generalDimens.space_demi_xlarge),
                color = BonvoyTheme.colors.divider
            )
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.CenterStart
        ) {
            Row(
                Modifier
                    .fillMaxSize()
                    .horizontalScroll(scrollState),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (quickAccessFilterStates.isNotEmpty()) {
                    Spacer(Modifier.width(BonvoyTheme.generalDimens.space_medium))
                }
                quickAccessFilterStates.forEach { state ->
                    state.amenity.textResId?.let {
                        ChipFilter(
                            label = stringResource(it),
                            applied = state.isChecked,
                            onClick = { onQuickAccessFilterClick(state.amenity) },
                        )
                        Spacer(Modifier.width(BonvoyTheme.generalDimens.space_medium))
                    }
                }
            }
            if (quickAccessFilterStates.isNotEmpty() && shouldShowShadow) {
                GradientShadowRect(
                    modifier = Modifier
                        .width(4.dp)
                        .fillMaxHeight()
                )
            }
        }
    }
}

@Composable
private fun GradientShadowRect(
    modifier: Modifier = Modifier,
    startColor: Color = BonvoyTheme.colors.shadow01,
    endColor: Color = Color.Transparent
) {
    Canvas(modifier = modifier) {
        val canvasWidth = size.width
        val canvasHeight = size.height

        drawHorizontalGradientShadow(
            width = canvasWidth,
            height = canvasHeight,
            startColor = startColor,
            endColor = endColor
        )
    }
}

private fun DrawScope.drawHorizontalGradientShadow(
    width: Float,
    height: Float,
    startColor: Color,
    endColor: Color
) {
    val gradientBrush = Brush.linearGradient(
        colors = listOf(startColor, endColor),
        start = Offset(0f, height / 2),
        end = Offset(width, height / 2)
    )
    drawRect(brush = gradientBrush)
}

@MrtPreview
@Composable
private fun SearchResultsAppBarPreview() {
    BonvoyTheme {
        Column {
            SearchResultsQuickAccessFilterHeaderView(
                locationSearchText = "中国江苏省中国江苏省中国江苏省中国江苏省中国江苏省中国江苏省中国江苏省",
                onSearchResultsHeaderClick = {},
                onBackClick = {},
                uiStartDate = "12月20日",
                uiEndDate = "12月23日",
                modifier = Modifier,
                filterChipItem = SearchResultsChipItem(filterCount = 2),
                sortChipItem = SearchResultsChipItem(filterCount = 0),
                usePoints = true,
                onFilterButtonClick = {},
                onSortButtonClick = {},
                onUsePointsToggle = {},
                numberOfRooms = 1,
                numberOfGuests = 1,
                isPetsIncluded = true,
                quickAccessFilterStates = listOf(
                    QuickAccessFilterState(amenity = Amenity.POOL, true),
                    QuickAccessFilterState(amenity = Amenity.NEW_HOTEL, true),
                    QuickAccessFilterState(amenity = Amenity.BEACH, false),
                    QuickAccessFilterState(amenity = Amenity.EV_CHARGING_STATION, false)
                ),
                onQuickAccessFilterClick = {},
                quickAccessFilterPositionResetIndicator = 0,
            )

            Spacer(Modifier.height(8.dp))

            SearchResultsQuickAccessFilterHeaderView(
                locationSearchText = "中国江苏省苏州市",
                onSearchResultsHeaderClick = {},
                onBackClick = {},
                uiStartDate = "12月20日",
                uiEndDate = "12月23日",
                modifier = Modifier,
                filterChipItem = SearchResultsChipItem(filterCount = 2),
                sortChipItem = SearchResultsChipItem(filterCount = 0),
                usePoints = true,
                onFilterButtonClick = {},
                onSortButtonClick = {},
                onUsePointsToggle = {},
                numberOfRooms = 1,
                numberOfGuests = 1,
                isPetsIncluded = true,
                quickAccessFilterStates = listOf(
                    QuickAccessFilterState(amenity = Amenity.BEACH, false),
                    QuickAccessFilterState(amenity = Amenity.EV_CHARGING_STATION, false)
                ),
                onQuickAccessFilterClick = {},
                quickAccessFilterPositionResetIndicator = 0,
            )

            Spacer(Modifier.height(8.dp))

            SearchResultsQuickAccessFilterHeaderView(
                locationSearchText = "中国江苏省",
                onSearchResultsHeaderClick = {},
                onBackClick = {},
                uiStartDate = "12月20日",
                uiEndDate = "12月23日",
                modifier = Modifier,
                filterChipItem = SearchResultsChipItem(filterCount = 0),
                sortChipItem = SearchResultsChipItem(filterCount = 0),
                usePoints = true,
                onFilterButtonClick = {},
                onSortButtonClick = {},
                onUsePointsToggle = {},
                numberOfRooms = 1,
                numberOfGuests = 1,
                isPetsIncluded = true,
                quickAccessFilterStates = emptyList(),
                onQuickAccessFilterClick = {},
                quickAccessFilterPositionResetIndicator = 0,
            )
            GradientShadowRect(Modifier.size(50.dp, 100.dp))
        }
    }
}
