package com.marriott.mrt.v10.features.search.sub_features.location_input.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.search.sub_features.location_input.view_model.RecentSearchItem

private const val RECENT_SEARCH_SKELETON_NUMBER_3 = 3
@Composable
fun RecentSearchView(
        items: List<RecentSearchItem>,
        onRecentSearchItemClick: (String) -> Unit,
        onDeleteButtonClick: (String) -> Unit,
        onDeleteAllButtonClick: () -> Unit,
        onEnableRecentSearchesDeleteMode: () -> Unit,
        modifier: Modifier = Modifier
) {
    if (items.isNotEmpty()) {

        var isEditMode by remember { mutableStateOf(false) }

        Column(
                modifier = modifier
                        .fillMaxWidth()
                        .padding(bottom = BonvoyTheme.generalDimens.space_xlarge)
        ) {
            Row(
                    modifier = Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(bottom = BonvoyTheme.generalDimens.space_large)
                            .fillMaxWidth(),
                    horizontalArrangement = Arrangement.Absolute.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                        text = stringResource(R.string.RECENT_SEARCHES_LABEL),
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.MEDIUM,
                )
                if (isEditMode) {
                    Row(
                            horizontalArrangement = Arrangement.spacedBy(
                                    BonvoyTheme.generalDimens.space_small
                            )
                    ) {
                        DeleteView(
                                buttonText = stringResource(
                                        R.string.RECENT_SEARCHES_DELETE_ALL_BUTTON
                                ),
                                onButtonClick = { onDeleteAllButtonClick() },
                        )
                        DeleteView(
                                buttonText = stringResource(R.string.RECENT_SEARCHES_DELETE_DONE),
                                onButtonClick = { isEditMode = false }
                        )
                    }
                } else {
                    Image(
                            painter = painterResource(id = R.drawable.ic_delete_10),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAlt),
                            modifier = Modifier
                                    .size(24.dp)
                                    .clickable {
                                        onEnableRecentSearchesDeleteMode()
                                        isEditMode = true
                                    }.testTag("recentSearchDeleteIcon")

                    )
                }
            }
            LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_medium
                    ),
                    contentPadding = PaddingValues(
                            horizontal = BonvoyTheme.generalDimens.space_xlarge
                    )
            ) {
                items(
                        items = items,
                        key = { it.key }
                ) { item ->
                    RecentSearchItemView(
                            item = item,
                            isEditMode = isEditMode,
                            onRecentSearchItemViewClick = onRecentSearchItemClick,
                            onDeleteButtonClick = onDeleteButtonClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun RecentSearchItemView(
        item: RecentSearchItem,
        isEditMode: Boolean,
        onRecentSearchItemViewClick: (String) -> Unit,
        onDeleteButtonClick: (String) -> Unit
) {
    Row(
            modifier = Modifier
                    .background(
                            color = BonvoyTheme.colors.actionTertiary,
                            shape = RoundedCornerShape(
                                    BonvoyTheme.generalDimens.border_radius_m
                            )
                    )
                    .heightIn(min = 80.dp)
                    .padding(BonvoyTheme.generalDimens.space_demi_large),
            horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_small),
    ) {
        Column(
                modifier = Modifier
                        .widthIn(max = 168.dp, min = 116.dp)
                        .clickable {
                            onRecentSearchItemViewClick(item.recentLocationSearchId)
                        },
                verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_small)
        ) {
            Text(
                    text = item.locationName,
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.testTag("recentSearchLocation")
            )
            Row(
                    horizontalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_small
                    ),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                if (item.uiStartDate != null && item.uiEndDate != null) {
                    Text(
                            text = item.uiStartDate,
                            type = Text.Type.BODY,
                            textSize = Text.Size.XX_SMALL,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            colorType = Text.ColorType.ALTERNATE,
                            modifier = Modifier.testTag("recentSearchStartDate")
                    )
                    Image(
                            painter = painterResource(id = R.drawable.ic_arrow_forward_10),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAlt),
                            modifier = Modifier.size(12.dp)
                    )
                    Text(
                            text = item.uiEndDate,
                            type = Text.Type.BODY,
                            textSize = Text.Size.XX_SMALL,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            colorType = Text.ColorType.ALTERNATE,
                            modifier = Modifier.testTag("recentSearchEndDate")
                    )
                }
                if (item.isFlexDatesSearch) {
                    Text(
                            text = stringResource(R.string.RECENT_SEARCHES_FLEXIBLE_DATES_FLEXIBLE),
                            type = Text.Type.BODY,
                            textSize = Text.Size.XX_SMALL,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            colorType = Text.ColorType.ALTERNATE
                    )
                }
            }
            Row(
                    horizontalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_small
                    ),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Image(
                        painter = painterResource(id = R.drawable.ic_room_ready_10),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAlt),
                        modifier = Modifier.size(12.dp).testTag("recentSearchRoomIcon")
                )
                Text(
                        text = item.numOfRooms.toString(),
                        type = Text.Type.BODY,
                        textSize = Text.Size.XX_SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        modifier = Modifier
                            .wrapContentHeight()
                            .align(Alignment.CenterVertically)
                            .testTag("recentSearchNumberOfRooms")
                )
                Image(
                        painter = painterResource(id = R.drawable.ic_join_now_10),
                        contentDescription = null,
                        colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAlt),
                        modifier = Modifier.size(12.dp).testTag("recentSearchGuestsIcon")
                )
                Text(
                        text = item.numOfGuests.toString(),
                        type = Text.Type.BODY,
                        textSize = Text.Size.XX_SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        modifier = Modifier
                            .wrapContentHeight()
                            .align(Alignment.CenterVertically)
                            .testTag("recentSearchNumberOfGuests")
                )
                if (item.isPetsIncluded) {
                    Image(
                            painter = painterResource(id = R.drawable.ic_pet_friendly_10),
                            contentDescription = null,
                            colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAlt),
                            modifier = Modifier.size(12.dp).testTag("recentSearchPetFriendlyIcon")
                    )
                }
            }
        }
        if (isEditMode) {
            Image(
                    painter = painterResource(id = R.drawable.ic_close_10),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconAlt),
                    modifier = Modifier
                            .size(16.dp)
                            .clickable {
                                onDeleteButtonClick(item.recentLocationSearchId)
                            }
            )
        }
    }
}

@Composable
private fun DeleteView(
        buttonText: String,
        onButtonClick: () -> Unit
) {
    Box(
            modifier = Modifier
                    .background(
                            color = BonvoyTheme.colors.actionTertiary,
                            RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_xs)
                    )
                    .padding(
                            horizontal = BonvoyTheme.generalDimens.space_medium,
                    )
                    .height(24.dp)
                    .clickable { onButtonClick() },
            contentAlignment = Alignment.Center
    ) {
        Text(
                text = buttonText, type = Text.Type.BODY, textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.ALTERNATE
        )
    }
}

@Composable
fun RecentSearchSkeletonView() {
    Row(
            modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = BonvoyTheme.generalDimens.space_large),
            horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_medium)
    ) {
        repeat(RECENT_SEARCH_SKELETON_NUMBER_3) {
            SkeletonLoader(
                    modifier = Modifier
                            .height(80.dp)
                            .weight(1f),
                    cornerRadius = BonvoyTheme.generalDimens.border_radius_m
            )
        }
    }
}

@Preview
@Composable
private fun RecentSearchSkeletonViewPreview() {
    BonvoyTheme {
        RecentSearchSkeletonView()
    }
}

@Preview(
        showBackground = true,
        locale = "zh"
)
@Composable
private fun RecentSearchViewPreview() {
    BonvoyTheme {
        RecentSearchView(
                items = listOf(
                        RecentSearchItem(
                                recentLocationSearchId = "1",
                                locationName = "中国江苏省南京市鼓楼区中央路金鹰国际购物中心",
                                uiStartDate = "7月10日",
                                uiEndDate = "7月11日",
                                isFlexDatesSearch = true,
                                numOfRooms = 1,
                                numOfGuests = 2,
                                isPetsIncluded = true
                        )
                ),
                onRecentSearchItemClick = {},
                onDeleteButtonClick = {},
                onDeleteAllButtonClick = {},
                onEnableRecentSearchesDeleteMode = {}
        )
    }
}

@Preview(
        showBackground = true,
        locale = "zh"
)
@Composable
private fun RecentSearchViewShortTitleWithoutDatePreview() {
    BonvoyTheme {
        RecentSearchView(
                items = listOf(
                        RecentSearchItem(
                                recentLocationSearchId = "1",
                                locationName = "中国",
                                uiStartDate = null,
                                uiEndDate = null,
                                isFlexDatesSearch = false,
                                numOfRooms = 1,
                                numOfGuests = 2,
                                isPetsIncluded = true
                        )
                ),
                onRecentSearchItemClick = {},
                onDeleteButtonClick = {},
                onDeleteAllButtonClick = {},
                onEnableRecentSearchesDeleteMode = {}
        )
    }
}

@Preview(
        showBackground = true,
        locale = "zh"
)
@Composable
private fun RecentSearchViewShortTitleWithDatePreview() {
    BonvoyTheme {
        RecentSearchView(
                items = listOf(
                        RecentSearchItem(
                                recentLocationSearchId = "1",
                                locationName = "中国",
                                uiStartDate = null,
                                uiEndDate = null,
                                isFlexDatesSearch = false,
                                numOfRooms = 1,
                                numOfGuests = 2,
                                isPetsIncluded = true
                        )
                ),
                onRecentSearchItemClick = {},
                onDeleteButtonClick = {},
                onDeleteAllButtonClick = {},
                onEnableRecentSearchesDeleteMode = {}
        )
    }
}
