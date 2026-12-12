package com.marriott.mrt.v10.features.home.view.searchhub

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonColors
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.features.home.view.searchhub.tooltip.Tooltip
import com.marriott.mrt.v10.features.home.view_model.HomeUISection
import kotlinx.coroutines.delay

@SuppressWarnings("MagicNumber", "LongMethod")
@Composable
fun HomeSearchHubContentView(
    isGuest: Boolean,
    levelType: String?,
    titaniumOrAmbassador: Boolean,
    hasRewards: Boolean?,
    search: HomeUISection.SearchHub.SearchInfo,
    onLocationClick: () -> Unit,
    onNearbyClick: () -> Unit,
    onDateSelectClick: () -> Unit,
    onGuestInfoClick: () -> Unit,
    onSpecialRateClick: () -> Unit,
    onPointsSelectionClick: () -> Unit,
    onSearchHotelClick: () -> Unit,
    onSearchHubExpandOrCollapse: (Boolean) -> Unit,
    onDisplaySearchHubCoachTooltip: () -> Unit,
    onSearchHubCoachTooltipDisplayDone: () -> Unit,
    isDisplaySearchHubCoachTooltip: Boolean,
    isCollapsed: Boolean = true
) {
    val hasSelectedSearchOption by remember(search) {
        mutableStateOf(search.hasSpecialRates.getOrFalse() || search.isBookingWithPoints)
    }
    val tierLevelState =
        buildSearchHubTierLevelState(isGuest, titaniumOrAmbassador, hasSelectedSearchOption, levelType)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_large)
            .padding(bottom = generalDimens.space_large)
            .semantics { testTagsAsResourceId = true }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = tween(durationMillis = 300)
                )
        ) {
            if (isCollapsed) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
                ) {
                    Text(
                        text = search.location.orEmpty(),
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.CUSTOM(tierLevelState.searchInfoTextColor),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .weight(51f)
                            .padding(vertical = generalDimens.space_large)
                            .clickable {
                                onLocationClick()
                            }
                            .testTag("location")
                    )
                    VerticalDivider(
                        modifier = Modifier.height(generalDimens.space_demi_xlarge),
                        color = tierLevelState.dividerColor
                    )
                    HomeSearchHubCollapsedDateRangeView(
                        modifier = Modifier.weight(72f),
                        startDate = search.startDate.orEmpty(),
                        endDate = search.endDate.orEmpty(),
                        tierLevelState,
                        onDateSelectClick
                    )
                }
                Spacer(Modifier.height(2.dp))
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
                ) {
                    Icon(
                        modifier = Modifier
                            .size(generalDimens.space_large)
                            .testTag("tooltipLocationIcon"),
                        painter = painterResource(R.drawable.ic_location_small_10),
                        contentDescription = null,
                        tint = tierLevelState.searchInfoIconTint
                    )
                    Text(
                        text = search.location.orEmpty(),
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.CUSTOM(tierLevelState.searchInfoTextColor),
                        overflow = TextOverflow.Ellipsis,
                        maxLines = 1,
                        modifier = Modifier
                            .weight(1f)
                            .padding(vertical = generalDimens.space_large)
                            .clickable {
                                onLocationClick()
                            }
                            .testTag("tooltipLocation")
                    )
                    Box(
                        modifier = Modifier
                            .height(44.dp)
                            .width(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        IconButton(onClick = { onNearbyClick() }) {
                            Icon(
                                painter = painterResource(
                                    R.drawable.ic_search_hub_location_searching
                                ),
                                contentDescription = null,
                                tint = colors.iconDecorative,
                                modifier = Modifier.testTag("tooltipLocationSearchIcon")
                            )
                        }
                    }
                }
                HorizontalDivider(
                    thickness = generalDimens.border_width_thin,
                    color = tierLevelState.dividerColor
                )
                HomeSearchHubExpandedDateRangeView(search, tierLevelState, onDateSelectClick)
                HorizontalDivider(
                    color = tierLevelState.dividerColor,
                    thickness = generalDimens.border_width_thin
                )
                SearchHubGuestInfo(
                    search.travelerDetails.orEmpty(), tierLevelState, onGuestInfoClick
                )
                HorizontalDivider(
                    color = tierLevelState.dividerColor,
                    thickness = generalDimens.border_width_thin
                )
                SearchHubSpecialOfferView(
                    search.hasSpecialRates.getOrFalse(),
                    hasRewards.getOrFalse(),
                    search.isBookingWithPoints,
                    tierLevelState,
                    onSpecialRateClick,
                    onPointsSelectionClick
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_medium),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Tooltip(
                anchor = {
                    Icon(
                        painter = painterResource(R.drawable.ic_arrow_right),
                        contentDescription = null,
                        modifier = Modifier
                            .size(40.dp)
                            .applyIf(hasSelectedSearchOption) {
                                background(
                                    shape = RoundedCornerShape(50), color = tierLevelState.arrowIconBackground
                                )
                            }
                            .rotate(if (isCollapsed) 90f else 270f)
                            .padding(generalDimens.space_medium)
                            .clickable {
                                onSearchHubExpandOrCollapse(isCollapsed)
                                onSearchHubCoachTooltipDisplayDone()
                            }
                            .testTag("tooltipExpandCollapseButton"),
                        tint = tierLevelState.arrowIconTint
                    )
                },
                isShowingTip = isDisplaySearchHubCoachTooltip,
                tooltipVerticalOffset = generalDimens.space_large,
                onAnchorMoved = { if (!it) onSearchHubCoachTooltipDisplayDone() }
            ) {
                Box {
                    Text(
                        text = stringResource(R.string.HOME_SEARCH_HUB_COACH_TIP_MESSAGE),
                        type = Text.Type.BODY,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textSize = Text.Size.SMALL,
                        modifier = Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_large)
                            .padding(vertical = generalDimens.space_demi_large),
                        colorType = Text.ColorType.INVERSE
                    )
                    LaunchedEffect(Unit) {
                        onDisplaySearchHubCoachTooltip()
                        // 5 sec to display the coach tooltip
                        val displayDuration = 5000L
                        delay(displayDuration)
                        onSearchHubCoachTooltipDisplayDone()
                    }
                    DisposableEffect(Unit) {
                        // For cases of navigating back
                        onDispose {
                            onSearchHubCoachTooltipDisplayDone()
                        }
                    }
                }
            }

            Button(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(40.dp)
                    .padding(start = generalDimens.space_large)
                    .testTag("findHotelButton"),
                contentPadding = PaddingValues(
                    horizontal = generalDimens.space_demi_xlarge
                ),
                colors = ButtonColors(
                    containerColor = tierLevelState.searchButtonBackground,
                    contentColor = tierLevelState.searchButtonBackground,
                    disabledContainerColor = colors.actionDisabled,
                    disabledContentColor = colors.actionDisabled
                ),
                onClick = {
                    onSearchHotelClick()
                }
            ) {
                Text(
                    text = if (search.isBookingWithPoints) {
                        R.string.HOME_HEADER_SEARCH_BUTTON_WITH_POINTS_LABEL
                    } else {
                        R.string.HOME_HEADER_SEARCH_BUTTON_LABEL
                    },
                    textAlign = TextAlign.Center,
                    textSize = Text.Size.SMALL,
                    type = Text.Type.BUTTON,
                    maxLines = 1,
                    colorType = Text.ColorType.CUSTOM(tierLevelState.searchButtonTextColor)
                )
            }
        }
    }
}

@Composable
private fun HomeSearchHubExpandedDateRangeView(
    search: HomeUISection.SearchHub.SearchInfo,
    tierLevelState: HomeSearchHubTierLevelState,
    onDateSelectClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(vertical = generalDimens.space_large)
            .clickable {
                onDateSelectClick()
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
    ) {
        Icon(
            modifier = Modifier
                .size(generalDimens.space_large)
                .testTag("tooltipCalenderIcon"),
            painter = painterResource(R.drawable.ic_calendar_10),
            contentDescription = null,
            tint = tierLevelState.searchInfoIconTint
        )
        Row {
            Text(
                text = search.startDate.orEmpty(),
                type = Text.Type.BODY,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.CUSTOM(tierLevelState.searchInfoTextColor),
                modifier = Modifier.testTag("tooltipStartDate")
            )
            if (search.flexibleDate.not()) {
                Text(
                    text = search.startDayOfWeek.orEmpty(),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    maxLines = 1,
                    colorType = Text.ColorType.CUSTOM(tierLevelState.searchInfoTextColor),
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(start = generalDimens.space_small)
                        .testTag("tooltipStartDayOfTheWeek")
                )
            }
        }
        Icon(
            painter = painterResource(R.drawable.ic_forward_arrow_10),
            contentDescription = null,
            tint = tierLevelState.arrowForwardIconTint
        )
        Row {
            Text(
                text = search.endDate.orEmpty(),
                type = Text.Type.BODY,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.CUSTOM(tierLevelState.searchInfoTextColor),
                modifier = Modifier.testTag("tooltipEndDate")
            )
            if (search.flexibleDate.not()) {
                Text(
                    text = search.endDayOfWeek.orEmpty(),
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    maxLines = 1,
                    colorType = Text.ColorType.CUSTOM(tierLevelState.searchInfoTextColor),
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .padding(start = generalDimens.space_small)
                        .testTag("tooltipEndDayOfTheWeek")
                )
            }
        }
        takeIf { search.flexibleDate }?.let {
            Text(
                text = "（${stringResource(R.string.HOME_HEADER_FLEXIBLE_DATES_FLEXIBLE)}）",
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                maxLines = 1,
                colorType = Text.ColorType.CUSTOM(tierLevelState.searchInfoTextColor),
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(start = generalDimens.space_small)
            )
        }
    }
}

@Composable
private fun HomeSearchHubCollapsedDateRangeView(
    modifier: Modifier = Modifier,
    startDate: String,
    endDate: String,
    tierLevelState: HomeSearchHubTierLevelState,
    onDateSelectClick: () -> Unit
) {
    Row(
        modifier = modifier
            .padding(vertical = generalDimens.space_large)
            .clickable {
                onDateSelectClick()
            },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = startDate,
            type = Text.Type.BODY,
            maxLines = 1,
            colorType = Text.ColorType.CUSTOM(tierLevelState.searchInfoTextColor),
            overflow = TextOverflow.Ellipsis,
            textSize = Text.Size.SMALL,
            modifier = Modifier.testTag("startDate")
        )
        Icon(
            painter = painterResource(R.drawable.ic_forward_arrow_10),
            contentDescription = null,
            tint = tierLevelState.arrowForwardIconTint,
            modifier = Modifier.testTag("arrowIcon")
        )
        Text(
            text = endDate,
            type = Text.Type.BODY,
            maxLines = 1,
            colorType = Text.ColorType.CUSTOM(tierLevelState.searchInfoTextColor),
            overflow = TextOverflow.Ellipsis,
            textSize = Text.Size.SMALL,
            modifier = Modifier.testTag("endDate")
        )
    }
}

@Composable
private fun SearchHubSpecialOfferView(
    rateSelected: Boolean,
    hasRewards: Boolean,
    bookingWithPoints: Boolean,
    tierLevelState: HomeSearchHubTierLevelState,
    onSpecialRateClick: () -> Unit,
    onPointsSelectionClick: () -> Unit
) {
    Row(
        modifier = Modifier.padding(vertical = generalDimens.space_large),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large)
    ) {
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            TextButton(
                label = stringResource(R.string.HOME_HEADER_SPECIAL_RATE_LABEL),
                rightIcon =
                    if (rateSelected)
                        R.drawable.ic_search_hub_offer_selected
                    else R.drawable.ic_search_hub_special_rate_plus,
                labelColor = if (rateSelected) {
                    tierLevelState.offerSelectedTint
                } else {
                    tierLevelState.searchInfoTextColor
                },
                modifier = Modifier.testTag("tooltipSpecialRate")
            ) {
                onSpecialRateClick()
            }
        }
        VerticalDivider(
            modifier = Modifier.height(generalDimens.space_demi_xlarge),
            color = tierLevelState.dividerColor
        )
        Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
            TextButton(
                label = if (hasRewards) {
                    stringResource(R.string.HOME_HEADER_USE_POINT_AWARD_LABEL)
                } else {
                    stringResource(R.string.HOME_HEADER_USE_POINT_LABEL)
                },
                rightIcon = if (bookingWithPoints) R.drawable.ic_search_hub_offer_selected else null,
                labelColor = if (bookingWithPoints) {
                    tierLevelState.offerSelectedTint
                } else {
                    tierLevelState.searchInfoTextColor
                },
                modifier = Modifier.testTag("tooltipUsePoints")
            ) {
                onPointsSelectionClick()
            }
        }
    }
}

@Composable
private fun SearchHubGuestInfo(
    guestInfo: String,
    tierLevelState: HomeSearchHubTierLevelState,
    onGuestInfoClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .padding(vertical = generalDimens.space_large)
            .clickable {
                onGuestInfoClick()
            }, verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            modifier = Modifier
                .size(generalDimens.space_large)
                .testTag("tooltipUserIcon"),
            painter = painterResource(R.drawable.ic_search_hub_guest),
            contentDescription = null,
            tint = tierLevelState.searchInfoIconTint
        )
        Text(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = generalDimens.space_medium)
                .testTag("tooltipRoomAndGuest"),
            text = guestInfo,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.CUSTOM(tierLevelState.searchInfoTextColor),
            type = Text.Type.BODY,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Preview(showBackground = true, uiMode = UI_MODE_NIGHT_NO)
@Composable
private fun HomeSearchHubContentViewPreview() {
    BonvoyTheme {
        Column {
            HomeSearchHubContentView(
                isGuest = false,
                levelType = "MRD",
                titaniumOrAmbassador = false,
                hasRewards = false,
                search = HomeUISection.SearchHub.SearchInfo(
                    location = "上海 JW酒店",
                    startDate = "12月21日",
                    startDayOfWeek = "周五",
                    endDate = "12月22日",
                    endDayOfWeek = "周六",
                    flexibleDate = false,
                    travelerDetails = "1间客房，2位宾客，宠物",
                    isBookingWithPoints = true,
                    hasSpecialRates = true
                ),
                onLocationClick = {},
                onNearbyClick = {},
                onDateSelectClick = {},
                onGuestInfoClick = {},
                onSpecialRateClick = {},
                onPointsSelectionClick = {},
                onSearchHotelClick = {},
                onSearchHubExpandOrCollapse = {},
                onDisplaySearchHubCoachTooltip = {},
                onSearchHubCoachTooltipDisplayDone = {},
                isDisplaySearchHubCoachTooltip = false
            )
            Divider(Modifier.height(24.dp))
            HomeSearchHubContentView(
                isGuest = false,
                levelType = "MRD",
                titaniumOrAmbassador = false,
                hasRewards = true,
                search = HomeUISection.SearchHub.SearchInfo(
                    location = "上海 JW酒店",
                    startDate = "12月21日",
                    endDate = "12月22日",
                    flexibleDate = true,
                    travelerDetails = "1间客房，2位宾客，宠物",
                    isBookingWithPoints = false,
                    hasSpecialRates = false
                ),
                onLocationClick = {},
                onNearbyClick = {},
                onDateSelectClick = {},
                onGuestInfoClick = {},
                onSpecialRateClick = {},
                onPointsSelectionClick = {},
                onSearchHotelClick = {},
                onSearchHubExpandOrCollapse = {},
                onDisplaySearchHubCoachTooltip = {},
                onSearchHubCoachTooltipDisplayDone = {},
                isDisplaySearchHubCoachTooltip = false
            )
        }
    }
}
