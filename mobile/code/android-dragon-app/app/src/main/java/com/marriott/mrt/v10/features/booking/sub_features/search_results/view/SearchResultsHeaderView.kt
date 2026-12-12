package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.ChipFilter
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.booking.sub_features.search_results.view_model.SearchResultsChipItem

@SuppressWarnings("LongParameterList")
@Composable
fun SearchResultsHeaderView(
    locationSearchText: String?,
    uiStartDate: String?,
    uiEndDate: String?,
    numberOfRooms: Int,
    numberOfGuests: Int,
    isPetsIncluded: Boolean,
    filterChipItem: SearchResultsChipItem?,
    sortChipItem: SearchResultsChipItem?,
    usePoints: Boolean,
    onSearchResultsHeaderClick: () -> Unit,
    onBackClick: () -> Unit,
    onFilterButtonClick: () -> Unit,
    onSortButtonClick: () -> Unit,
    onUsePointsToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .shadow(elevation = 20.dp)
            .background(BonvoyTheme.colors.contentBackground)
            .padding(
                horizontal = BonvoyTheme.generalDimens.space_xlarge,
                vertical = BonvoyTheme.generalDimens.space_large
            )
            .statusBarsPadding()
    ) {
        SearchResultsAppBar(
            locationSearchText = locationSearchText,
            onBackClick = onBackClick,
            onSearchResultsHeaderClick = onSearchResultsHeaderClick,
            uiStartDate = uiStartDate,
            uiEndDate = uiEndDate,
            numberOfRooms = numberOfRooms,
            numberOfGuests = numberOfGuests,
            isPetsIncluded = isPetsIncluded
        )
        Spacer(Modifier.padding(bottom = BonvoyTheme.generalDimens.space_medium))
        SearchResultsFilterChipsView(
            filterChipItem = filterChipItem,
            sortChipItem = sortChipItem,
            usePoints = usePoints,
            onFilterButtonClick = onFilterButtonClick,
            onSortButtonClick = onSortButtonClick,
            onUsePointsToggle = onUsePointsToggle,
        )
    }
}

@Composable
private fun SearchResultsAppBar(
    locationSearchText: String?,
    uiStartDate: String?,
    uiEndDate: String?,
    numberOfRooms: Int,
    numberOfGuests: Int,
    isPetsIncluded: Boolean,
    onSearchResultsHeaderClick: () -> Unit,
    onBackClick: () -> Unit,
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
            .border(
                width = BonvoyTheme.generalDimens.border_width_thin,
                color = BonvoyTheme.colors.borderDefault,
                shape = RoundedCornerShape(
                    BonvoyTheme.generalDimens.border_radius_card_default
                )
            )
            .padding(horizontal = BonvoyTheme.generalDimens.card_margin_default)
            .fillMaxWidth()
            .height(56.dp)
            .clickable {
                onSearchResultsHeaderClick()
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(
                id = R.drawable.ic_arrow_back_10
            ),
            contentDescription = stringResource(R.string.BACK_ADA),
            tint = BonvoyTheme.colors.iconDefault,
            modifier = Modifier
                .clickable { onBackClick() }
                .padding(end = BonvoyTheme.generalDimens.space_medium)
                .testTag("backButton")
        )
        Column(modifier = Modifier.weight(1f)) {
            locationSearchText?.let {
                Text(
                    text = locationSearchText,
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    textAlign = TextAlign.Start,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                    modifier = Modifier
                        .clickable { onSearchResultsHeaderClick() }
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
        Icon(
            painter = painterResource(id = R.drawable.ic_edit_10),
            contentDescription = stringResource(R.string.EDIT_ADA),
            tint = BonvoyTheme.colors.iconAlt,
            modifier = Modifier
                .clickable { onSearchResultsHeaderClick() }
                .padding(start = BonvoyTheme.generalDimens.space_medium)
                .size(24.dp)
                .testTag("editButton")
        )
    }
}

@Composable
private fun SearchResultsFilterChipsView(
    filterChipItem: SearchResultsChipItem?,
    sortChipItem: SearchResultsChipItem?,
    usePoints: Boolean,
    onFilterButtonClick: () -> Unit,
    onSortButtonClick: () -> Unit,
    onUsePointsToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(32.dp),
        horizontalArrangement = Arrangement.spacedBy(
            space = BonvoyTheme.generalDimens.space_small,
            alignment = Alignment.Start
        )
    ) {
        ChipFilter(
            label = stringResource(R.string.SEARCH_FILTER_TITLE),
            activatedText = filterChipItem?.filterActivatedText,
            counter = filterChipItem?.filterCount,
            dropdownType = true,
            onClick = onFilterButtonClick
        )
        ChipFilter(
            label = stringResource(R.string.PROPERTY_SEARCH_SORT_RESULTS_TITLE),
            activatedText = sortChipItem?.filterActivatedText,
            counter = sortChipItem?.filterCount,
            dropdownType = true,
            onClick = onSortButtonClick,
            modifier = Modifier
        )
        Spacer(Modifier.weight(1f))
        ChipFilter(
            label = stringResource(R.string.PROPERTY_SEARCH_USE_POINTS_RESULTS_TITLE),
            applied = usePoints,
            onClick = onUsePointsToggle,
        )
    }
}

@Preview(
    showBackground = true,
    locale = "zh"
)
@Composable
private fun SearchResultsAppBarPreview() {
    BonvoyTheme {
        SearchResultsHeaderView(
            locationSearchText = "中国江苏省中国江苏省中国江苏省中国江苏省中国江苏省中国江苏省中国江苏省",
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
        )
    }
}
