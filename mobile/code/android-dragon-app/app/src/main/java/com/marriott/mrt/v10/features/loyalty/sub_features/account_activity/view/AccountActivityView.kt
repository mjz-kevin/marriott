package com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.pullrefresh.PullRefreshIndicator
import androidx.compose.material.pullrefresh.pullRefresh
import androidx.compose.material.pullrefresh.rememberPullRefreshState
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Dropdown
import com.marriott.mrt.bonvoy_components.composables.SingleTitleCollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderCustom
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.persistence.models.user.AccountActivityDetails
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getAccountMemberGradient
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardsTextComposeColor
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.adapter_models.AccountActivityMonthlyBalanceItem
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model.AccountActivityIntent
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model.AccountActivityViewModel
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model.AccountActivityViewState
import com.marriott.mrt.v10.features.loyalty.sub_features.account_activity.view_model.toStringRes

@Composable
fun AccountActivityView(viewModel: AccountActivityViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())
    AccountActivityViewContent(
        state = state,
        processIntent = viewModel::processIntent
    )
}

@Suppress("CyclomaticComplexMethod", "LongComposableMethod")
@OptIn(ExperimentalMaterialApi::class, ExperimentalComposeUiApi::class)
@Composable
private fun AccountActivityViewContent(
    state: AccountActivityViewState,
    processIntent: (AccountActivityIntent) -> Unit
) {
    val brush = state.currentLevelType?.getAccountMemberGradient()
        ?: SolidColor(StaticBonvoyColors.neutral_30)
    SingleTitleCollapsibleHeaderLayout(
        stringResource(R.string.REWARDS_PAGE_ACCOUNT_ACTIVITY_TITLE),
        backgroundBrush = brush,
        onLeftIconClicked = { processIntent(AccountActivityIntent.NavigateBack) },
        rightActions = {
            if (state.isContextMenuFlagEnabled) {
                Icon(
                    painterResource(R.drawable.ic_share_10),
                    stringResource(R.string.SHARE_SHEET_SHARE),
                    Modifier
                        .clickable {
                            processIntent(AccountActivityIntent.ShareClicked)
                        }
                        .testTag("ShareButton")
                )
            }
        },
        headerContent = {
            Column(
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                    .padding(top = BonvoyTheme.generalDimens.space_medium)
                    .semantics { testTagsAsResourceId = true }
            ) {
                val headerTextColor = state.currentLevelType.getRewardsTextComposeColor()
                val headerTextColorType = Text.ColorType.CUSTOM(headerTextColor)
                Row {
                    Text(
                        text = stringResource(R.string.FLEXIBLE_DATES_TOTAL_POINTS),
                        type = Text.Type.OVERLINE,
                        textSize = Text.Size.MEDIUM,
                        colorType = headerTextColorType,
                        modifier = Modifier
                            .weight(0.55f)
                            .testTag("totalPointLabel")
                    )
                    Text(
                        text = stringResource(R.string.NIGHTS_THIS_YEAR),
                        type = Text.Type.OVERLINE,
                        textSize = Text.Size.MEDIUM,
                        colorType = headerTextColorType,
                        modifier = Modifier
                            .weight(0.45f)
                            .testTag("nightsThisYearLabel")
                    )
                }
                Row {
                    if (state.totalPoints != null && !state.isLoading) {
                        Text(
                            text = state.totalPoints,
                            type = Text.Type.TITLE,
                            textSize = Text.Size.SMALL,
                            colorType = headerTextColorType,
                            modifier = Modifier
                                .weight(0.55f)
                                .testTag("totalPoints")
                        )
                    } else {
                        Box(
                            Modifier
                                .padding(
                                    top = BonvoyTheme.generalDimens.space_large,
                                    bottom = BonvoyTheme.generalDimens.space_medium
                                )
                                .weight(0.55f)
                        ) {
                            SkeletonLoader(
                                modifier = Modifier
                                    .size(100.dp, 12.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                        }
                    }
                    if (state.nightsThisYear != null && !state.isLoading) {
                        Text(
                            text = state.nightsThisYear,
                            type = Text.Type.TITLE,
                            textSize = Text.Size.SMALL,
                            colorType = headerTextColorType,
                            modifier = Modifier
                                .weight(0.45f)
                                .testTag("numberOfNights")
                        )
                    } else {
                        SkeletonLoader(
                            modifier = Modifier
                                .padding(
                                    top = BonvoyTheme.generalDimens.space_large,
                                    bottom = BonvoyTheme.generalDimens.space_medium
                                )
                                .size(100.dp, 12.dp)
                                .clip(RoundedCornerShape(50))
                        )
                    }
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Dropdown(
                        label = stringResource(state.selectedDateFilter.labelResId),
                        dropdownItems = state.dateFilterTypes.map {
                            stringResource(it.labelResId)
                        },
                        labelColor = headerTextColor,
                        onDropdownItemSelected = { index, _ ->
                            state.dateFilterTypes.getOrNull(index)?.let {
                                processIntent(AccountActivityIntent.DateFilterSelected(it))
                            }
                        },
                        modifier = Modifier.testTag("dateDropDown")
                    )
                    Dropdown(
                        label = stringResource(state.selectedFilterType.toStringRes()),
                        dropdownItems = AccountActivityViewModel.typeFilters.map {
                            stringResource(it.toStringRes())
                        },
                        labelColor = headerTextColor,
                        onDropdownItemSelected = { index, _ ->
                            AccountActivityViewModel.typeFilters.getOrNull(index)?.let {
                                processIntent(AccountActivityIntent.TypeFilterSelected(it))
                            }
                        },
                        modifier = Modifier.testTag("typeDropDown")
                    )
                }
            }
        }
    ) {
        val refreshState = rememberPullRefreshState(
            refreshing = state.isLoading,
            onRefresh = { processIntent(AccountActivityIntent.Refresh) }
        )
        Box(
            Modifier
                .background(brush)
                .pullRefresh(refreshState)
        ) {
            val showMonthlyBilling =
                state.selectedDateFilter == AccountActivityViewModel.DateFilter.MONTHLY_BALANCES
            LazyColumn(
                Modifier
                    .fillMaxSize()
                    .background(BonvoyTheme.colors.contentBackground)
                    .semantics { testTagsAsResourceId = true }
            ) {
                if (state.userAccountActivity == null) {
                    items(3) {
                        ActivityItemSkeletonLoader()
                    }
                } else if ((showMonthlyBilling && state.monthlyBalanceList.isNotEmpty()) || (!showMonthlyBilling && state.activityList.isNotEmpty())) {
                    item {
                        Column(Modifier.background(BonvoyTheme.colors.baseBackground)) {
                            MissingStayOrBillHeader(processIntent)
                            if (!showMonthlyBilling) {
                                Row(
                                    Modifier
                                        .align(Alignment.End)
                                        .padding(
                                            horizontal = BonvoyTheme.generalDimens.space_xlarge
                                        )
                                        .padding(vertical = BonvoyTheme.generalDimens.space_large),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = stringResource(R.string.ACTIVITY_PAGE_QUALIFYING_TITLE),
                                        type = Text.Type.OVERLINE,
                                        textSize = Text.Size.MEDIUM
                                    )
                                    Image(
                                        painter = painterResource(R.drawable.ic_star_empty_gray_10),
                                        contentDescription = null,
                                        modifier = Modifier
                                            .padding(4.dp)
                                            .testTag("qualifyingActivityStarIcon")
                                    )
                                }
                            }
                        }
                    }
                    if (showMonthlyBilling) {
                        items(state.monthlyBalanceList) {
                            MonthlyBalanceItemView(it)
                        }
                    } else {
                        items(state.activityList) {
                            AccountActivityItemView(it, processIntent)
                        }
                    }
                    item {
                        MissingStayView(processIntent)
                    }
                } else {
                    item {
                        Column(Modifier.fillParentMaxSize()) {
                            MissingStayOrBillHeader(processIntent)
                            Text(
                                text = stringResource(R.string.ACTIVITY_NONE_FOUND),
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.LARGE,
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .padding(top = BonvoyTheme.generalDimens.space_xxlarge)
                                    .testTag("noActivityLabel"),
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.weight(1f))
                            MissingStayView(processIntent)
                        }
                    }
                }
            }
            PullRefreshIndicator(
                state.isLoading, refreshState, Modifier.align(Alignment.TopCenter)
            )
        }
    }
}

@Composable
private fun MissingStayView(processIntent: (AccountActivityIntent) -> Unit) {
    TextButton(
        label = stringResource(R.string.ACTIVITY_PAGE_MISSING_STAY_TITLE),
        modifier = Modifier
            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
            .padding(
                top = BonvoyTheme.generalDimens.space_large,
                bottom = BonvoyTheme.generalDimens.space_xlarge
            )
            .testTag("missingStayLink"),
        rightIcon = R.drawable.ic_forward_arrow_10
    ) {
        processIntent(AccountActivityIntent.MissingStayClicked)
    }
}

@Composable
private fun MissingStayOrBillHeader(processIntent: (AccountActivityIntent) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(BonvoyTheme.colors.baseBackground)
            .clickable {
                processIntent(AccountActivityIntent.MissingStayOrBillHeaderClicked)
            }
            .padding(vertical = BonvoyTheme.generalDimens.space_large)
            .testTag("missingStayOrBillHeader"),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.ACCOUNT_ACTIVITY_MISSING_STAY_OR_BILL_MESSAGE),
            type = Text.Type.LABEL,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.ALTERNATE,
        )
        Icon(
            painter = painterResource(R.drawable.ic_info_10),
            contentDescription = stringResource(R.string.BUTTON_ADA),
            modifier = Modifier
                .padding(start = BonvoyTheme.generalDimens.space_small)
                .size(14.dp)
                .testTag("missingStayOrBillInfoIcon"),
            tint = BonvoyTheme.colors.iconDefault
        )
    }
}

@Composable
private fun MonthlyBalanceItemView(item: AccountActivityMonthlyBalanceItem) {
    Column(
        Modifier.padding(
            horizontal = BonvoyTheme.generalDimens.space_xlarge,
            vertical = BonvoyTheme.generalDimens.space_medium
        ),
        verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_medium)
    ) {
        Text(item.month, Text.Type.OVERLINE, Text.Size.MEDIUM, colorType = Text.ColorType.ALTERNATE)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                stringResource(R.string.MONTHLY_STARTING_BALANCE), Text.Type.SUB_TITLE,
                Text.Size.SMALL
            )
            Text(item.startingBalance, Text.Type.BODY, Text.Size.SMALL)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                stringResource(R.string.POINTS_EARNED), Text.Type.BODY, Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE
            )
            Text(
                item.pointsEarned, Text.Type.BODY, Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE
            )
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                stringResource(R.string.MONTHLY_ENDING_BALANCE), Text.Type.BODY,
                Text.Size.SMALL
            )
            Text(item.endingBalance, Text.Type.BODY, Text.Size.SMALL)
        }
        Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_medium))
    }
}

@Composable
private fun AccountActivityItemView(
    item: AccountActivityItem,
    processIntent: (AccountActivityIntent) -> Unit
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clickable { processIntent(AccountActivityIntent.ActivityClicked(item)) }
            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
            .padding(top = BonvoyTheme.generalDimens.space_medium)
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .padding(bottom = BonvoyTheme.generalDimens.space_small),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(item.displayStartDate, Text.Type.OVERLINE, Text.Size.MEDIUM, modifier = Modifier.testTag("tileDate"))
            Row(
                horizontalArrangement = Arrangement.spacedBy(
                    BonvoyTheme.generalDimens.space_small
                )
            ) {
                Text(
                    text = item.typeDescription,
                    type = Text.Type.OVERLINE,
                    textSize = Text.Size.MEDIUM,
                    modifier = Modifier.testTag("tileActivityType")
                )
                if (item.isQualifyingItem) {
                    Icon(painterResource(R.drawable.ic_star_empty_gray_10), null)
                }
            }
        }
        Row(Modifier.fillMaxWidth()) {
            Column(
                Modifier
                    .weight(1f)
                    .height(IntrinsicSize.Min),
                verticalArrangement = Arrangement.spacedBy(
                    BonvoyTheme.generalDimens.space_small
                )
            ) {
                Text(item.title, Text.Type.SUB_TITLE, Text.Size.SMALL, modifier = Modifier.testTag("tileTitle"))
                item.description?.let {
                    Text(it, Text.Type.BODY, Text.Size.SMALL, colorType = Text.ColorType.ALTERNATE)
                }
                Text(
                    item.awardsOrNightsPointsDescription, Text.Type.BODY, Text.Size.SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier.testTag("tileSubTitle")
                )
                if (item.isHotelStay) {
                    Row(
                        modifier = Modifier
                            .clickable {
                                processIntent(
                                    AccountActivityIntent.StayAgainClicked(item.propertyId)
                                )
                            }
                            .padding(bottom = 12.dp)
                    ) {
                        Text(
                            stringResource(R.string.STAY_AGAIN_BUTTON), Text.Type.BUTTON,
                            Text.Size.SMALL, modifier = Modifier.testTag("tileCTA")
                        )
                        Icon(
                            painterResource(R.drawable.ic_forward_arrow_10), null,
                            Modifier
                                .padding(start = BonvoyTheme.generalDimens.space_small)
                                .size(BonvoyTheme.generalDimens.space_large)
                                .testTag("tileCTAIcon"),
                            tint = BonvoyTheme.colors.defaultText
                        )
                    }
                }
            }
            if (!item.typeCode.equals(
                    AccountActivityDetails.ACTIVITY_TYPE_OTHER, true
                ) && !item.typeCode.equals(AccountActivityDetails.ACTIVITY_TYPE_TRANSFER, true)
            ) {
                Image(
                    painterResource(
                        com.marriott.mrt.bonvoy_components.R.drawable.ic_arrow_right
                    ),
                    null,
                    modifier = Modifier.padding(
                        start = BonvoyTheme.generalDimens.space_medium,
                        top = BonvoyTheme.generalDimens.space_large
                    ),
                    colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
                )
            }
        }
        Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_large))
    }
}

@Composable
private fun ActivityItemSkeletonLoader() {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(horizontal = BonvoyTheme.generalDimens.space_demi_xlarge)
            .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
        verticalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
    ) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            SkeletonLoaderCustom(Modifier.size(100.dp, 12.dp))
            SkeletonLoaderCustom(Modifier.size(100.dp, 12.dp))
        }
        SkeletonLoaderCustom(Modifier.size(200.dp, 12.dp))
        SkeletonLoaderCustom(
            Modifier
                .height(12.dp)
                .fillMaxWidth()
        )
        SkeletonLoaderCustom(Modifier.size(100.dp, 12.dp))
        Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_medium))
    }
}

@Preview
@Composable
private fun ActivityItemSkeletonLoaderPreview() {
    BonvoyTheme {
        ActivityItemSkeletonLoader()
    }
}

@Preview
@Composable
private fun AccountActivityViewContentPreview() {
    BonvoyTheme {
        AccountActivityViewContent(AccountActivityViewState(), {})
    }
}