package com.marriott.mrt.v10.features.booking.sub_features.search_results.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.PrimaryButton
import com.marriott.mrt.bonvoy_components.composables.Switch
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@Composable
fun SearchResultsTopModal(
    locationText: String?,
    uiStartDate: String?,
    uiEndDate: String?,
    showTopModalFlexibleDateText: Boolean,
    numberOfRooms: Int,
    numberOfGuests: Int,
    isPetsIncluded: Boolean,
    specialRatesText: String?,
    isUsePoints: Boolean,
    pointMessage: String?,
    rewardMessage: String?,
    onTopModalClose: () -> Unit,
    onLocationClick: () -> Unit,
    onDateClick: () -> Unit,
    onRoomGuestsClick: () -> Unit,
    onSpecialRatesClick: () -> Unit,
    onUsePointsCheckedChange: (Boolean) -> Unit,
    onRewardToolTipClick: () -> Unit,
    onApplyButtonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(color = colors.overlaySolid)
            .clickable(false) {}
    ) {
        Column(
            modifier = modifier
                .background(colors.contentBackground)
                .padding(top = generalDimens.space_medium)
                .systemBarsPadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = generalDimens.space_demi_large),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(R.string.SEARCH_OPTIONS_FIND_HOTELS),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    maxLines = 1,
                    modifier = Modifier
                )
                Icon(
                    painterResource(R.drawable.ic_close_10),
                    stringResource(R.string.CLOSE_ADA),
                    tint = colors.iconDefault,
                    modifier = Modifier
                        .padding(
                            end = generalDimens.space_xlarge,
                        )
                        .clickable { onTopModalClose() }
                        .align(Alignment.CenterEnd)
                )
            }
            SearchResultsInfoOptionsContentView(
                locationText = locationText,
                uiStartDate = uiStartDate,
                uiEndDate = uiEndDate,
                showTopModalFlexibleDateText = showTopModalFlexibleDateText,
                numberOfRooms = numberOfRooms,
                numberOfGuests = numberOfGuests,
                isPetsIncluded = isPetsIncluded,
                specialRatesText = specialRatesText,
                isUsePoints = isUsePoints,
                rewardMessage = rewardMessage,
                pointMessage = pointMessage,
                onLocationClick = onLocationClick,
                onDateClick = onDateClick,
                onRoomGuestsClick = onRoomGuestsClick,
                onSpecialRatesClick = onSpecialRatesClick,
                onUsePointsCheckedChange = onUsePointsCheckedChange,
                onRewardToolTipClick = onRewardToolTipClick,
                onApplyButtonClick = onApplyButtonClick
            )
        }
    }
}

@Composable
private fun SearchResultsInfoOptionsContentView(
    locationText: String?,
    uiStartDate: String?,
    uiEndDate: String?,
    showTopModalFlexibleDateText: Boolean,
    numberOfRooms: Int,
    numberOfGuests: Int,
    isPetsIncluded: Boolean,
    specialRatesText: String?,
    isUsePoints: Boolean,
    rewardMessage: String?,
    pointMessage: String?,
    onLocationClick: () -> Unit,
    onDateClick: () -> Unit,
    onRoomGuestsClick: () -> Unit,
    onSpecialRatesClick: () -> Unit,
    onUsePointsCheckedChange: (Boolean) -> Unit,
    onRewardToolTipClick: () -> Unit,
    onApplyButtonClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .padding(
                top = generalDimens.space_large,
                bottom = generalDimens.space_demi_xlarge
            )
            .padding(horizontal = generalDimens.app_margin)
    ) {
        LocationTextOptionItem(
            locationText = locationText,
            onLocationClick = onLocationClick
        )
        Spacer(modifier = Modifier.height(generalDimens.space_medium))
        DateOptionItem(
            uiStartDate = uiStartDate,
            uiEndDate = uiEndDate,
            showTopModalFlexibleDateText = showTopModalFlexibleDateText,
            onDateClick = onDateClick
        )
        Spacer(modifier = Modifier.height(generalDimens.space_medium))
        RoomGuestsOptionItem(
            numberOfRooms = numberOfRooms,
            numberOfGuests = numberOfGuests,
            isPetsIncluded = isPetsIncluded,
            onRoomGuestsClick = onRoomGuestsClick
        )
        Spacer(modifier = Modifier.height(generalDimens.space_medium))
        SpecialRatesOptionItem(
            specialRatesText = specialRatesText,
            onSpecialRatesClick = onSpecialRatesClick
        )
        Spacer(modifier = Modifier.height(generalDimens.space_large))
        PointsAwardsView(
            isUsePoints = isUsePoints,
            rewardMessage = rewardMessage,
            pointMessage = pointMessage,
            onUsePointsCheckedChange = onUsePointsCheckedChange,
            onRewardToolTipClick = onRewardToolTipClick
        )
        Spacer(modifier = Modifier.height(generalDimens.space_large))
        Spacer(modifier = Modifier.height(generalDimens.space_large))
        PrimaryButton(
            label = stringResource(R.string.GENERAL_OK_BUTTON),
            type = PrimaryButton.Type.LARGE
        ) { onApplyButtonClick() }
    }
}

@Composable
private fun PointsAwardsView(
    isUsePoints: Boolean,
    rewardMessage: String?,
    pointMessage: String?,
    onUsePointsCheckedChange: (Boolean) -> Unit,
    onRewardToolTipClick: () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                    text = if (rewardMessage == null)
                        stringResource(R.string.SEARCH_RESULTS_TOP_MODAL_USE_POINTS_LABEL)
                    else stringResource(R.string.SEARCH_RESULTS_TOP_MODAL_USE_POINTS_AWARDS_LABEL),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL
            )
            Switch(isUsePoints) { onUsePointsCheckedChange(it) }
        }
        Spacer(modifier = Modifier.height(generalDimens.space_small))
        if (isUsePoints) {
            pointMessage?.let {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_ico_star_filled_10),
                        contentDescription = null,
                        tint = colors.iconBasic,
                        modifier = Modifier
                            .padding(end = generalDimens.space_medium)
                            .size(16.dp)
                    )
                    Text(
                        text = pointMessage,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.ALTERNATE
                    )
                }
            }
            rewardMessage?.let {
                Spacer(modifier = Modifier.height(generalDimens.space_small))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_free_night_award_10),
                        contentDescription = null,
                        tint = colors.iconBasic,
                        modifier = Modifier
                            .padding(end = generalDimens.space_medium)
                            .size(16.dp)
                    )
                    Text(
                        text = rewardMessage,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.ALTERNATE
                    )
                    Icon(
                        painter = painterResource(id = R.drawable.ic_icp_tooltip_10),
                        contentDescription = stringResource(R.string.BUTTON_ADA),
                        tint = colors.alternateTextInverse,
                        modifier = Modifier
                            .padding(end = generalDimens.space_medium)
                            .size(16.dp)
                            .clickable { onRewardToolTipClick() }
                    )
                }
            }
        }
    }
}

@Composable
private fun LocationTextOptionItem(
    locationText: String?,
    onLocationClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .border(
                width = generalDimens.border_width_thin,
                color = colors.borderDefault,
                shape = RoundedCornerShape(
                    generalDimens.border_radius_card_default
                )
            )
            .padding(
                start = generalDimens.space_large,
                end = generalDimens.space_demi_large
            )
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onLocationClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_location_10),
            contentDescription = null,
            tint = colors.iconDefault,
            modifier = Modifier
                .padding(end = generalDimens.space_medium)
                .size(16.dp)
        )
        Text(
            text = locationText ?: stringResource(R.string.HOME_HEADER_LOCATION_DEFAULT_CITY),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun DateOptionItem(
    uiStartDate: String?,
    uiEndDate: String?,
    showTopModalFlexibleDateText: Boolean,
    onDateClick: () -> Unit,
) {
    if (uiStartDate != null && uiEndDate != null) {
        Row(
            modifier = Modifier
                .border(
                    width = generalDimens.border_width_thin,
                    color = colors.borderDefault,
                    shape = RoundedCornerShape(
                        generalDimens.border_radius_card_default
                    )
                )
                .padding(
                    start = generalDimens.space_large,
                    end = generalDimens.space_demi_large
                )
                .fillMaxWidth()
                .height(56.dp)
                .clickable { onDateClick() },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_calendar_10),
                contentDescription = null,
                tint = colors.iconDefault,
                modifier = Modifier
                    .padding(end = generalDimens.space_medium)
                    .size(16.dp)
            )
            Text(
                text = uiStartDate,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Image(
                painter = painterResource(id = R.drawable.ic_arrow_forward_10),
                contentDescription = null,
                colorFilter = ColorFilter.tint(colors.iconDefault),
                modifier = Modifier
                    .padding(horizontal = generalDimens.space_medium)
                    .size(12.dp)
            )
            Text(
                text = uiEndDate,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (showTopModalFlexibleDateText) {
                Text(
                    text = "(${stringResource(R.string.FLEXIBLE_DATES_FLEXIBLE)})",
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(start = generalDimens.space_medium)
                )
            }
        }
    }
}

@Composable
private fun RoomGuestsOptionItem(
    numberOfRooms: Int,
    numberOfGuests: Int,
    isPetsIncluded: Boolean,
    onRoomGuestsClick: () -> Unit
) {

    val roomsInfo = pluralStringResource(R.plurals.ROOM_PLURAL, numberOfRooms, numberOfRooms)
    val guestsInfo =
        pluralStringResource(
            R.plurals.NUMBER_OF_GUESTS_PLURAL, numberOfGuests, numberOfGuests
        )
    val isPetsIncludedInfo = if (isPetsIncluded) stringResource(R.string.PETS_LABEL) else null
    val info = remember(numberOfRooms, numberOfGuests, isPetsIncluded) {
        listOfNotNull(roomsInfo, guestsInfo, isPetsIncludedInfo).joinToString()
    }

    Row(
        modifier = Modifier
            .border(
                width = generalDimens.border_width_thin,
                color = colors.borderDefault,
                shape = RoundedCornerShape(
                    generalDimens.border_radius_card_default
                )
            )
            .padding(
                start = generalDimens.space_large,
                end = generalDimens.space_demi_large
            )
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onRoomGuestsClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_sign_in_10),
            contentDescription = null,
            tint = colors.iconDefault,
            modifier = Modifier
                .padding(end = generalDimens.space_medium)
                .size(16.dp)
        )
        Text(
            text = info,
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SpecialRatesOptionItem(
    specialRatesText: String?,
    onSpecialRatesClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .border(
                width = generalDimens.border_width_thin,
                color = colors.borderDefault,
                shape = RoundedCornerShape(
                    generalDimens.border_radius_card_default
                )
            )
            .padding(
                start = generalDimens.space_large,
                end = generalDimens.space_demi_large
            )
            .fillMaxWidth()
            .height(56.dp)
            .clickable { onSpecialRatesClick() },
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_member_rates_10),
            contentDescription = null,
            tint = colors.iconDefault,
            modifier = Modifier
                .padding(end = generalDimens.space_medium)
                .size(16.dp)
        )
        Text(
            text = specialRatesText ?: stringResource(R.string.ADD_SPECIAL_RATES_LABEL),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            colorType = if (specialRatesText == null) Text.ColorType.ALTERNATE else Text.ColorType.DEFAULT,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(
    showBackground = true,
    locale = "zh"
)
@Composable
private fun SearchResultsTopModalPreview() {
    BonvoyTheme {
        SearchResultsTopModal(
            modifier = Modifier,
            onTopModalClose = {},
            locationText = "中国广东省深圳",
            uiStartDate = "12月20日 周五",
            uiEndDate = "12月23日 周一",
            showTopModalFlexibleDateText = true,
            numberOfRooms = 1,
            numberOfGuests = 2,
            isPetsIncluded = true,
            specialRatesText = null,
            isUsePoints = true,
            rewardMessage = "您有25晚免费住宿奖励。",
            pointMessage = "您有6,894,573点积分",
            onLocationClick = {},
            onDateClick = {},
            onRoomGuestsClick = {},
            onSpecialRatesClick = {},
            onUsePointsCheckedChange = {},
            onRewardToolTipClick = {},
            onApplyButtonClick = {}
        )
    }
}