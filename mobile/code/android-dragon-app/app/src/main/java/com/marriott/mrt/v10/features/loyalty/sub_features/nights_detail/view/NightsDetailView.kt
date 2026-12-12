package com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view

import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.CollapsibleHeaderLayout
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Dropdown
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.theme.BONVOY_DARK
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.core.util.Common
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelColorByCode
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.NightsDetailState
import com.marriott.mrt.v10.features.loyalty.sub_features.nights_detail.view_model.NightsDetailViewModel

@Composable
fun NightsDetailView(viewModel: NightsDetailViewModel) {
    val state by viewModel.viewState.observeAsState(viewModel.buildInitialState())

    NightsDetailViewContent(
            state,
            viewModel::navigateToBenefits,
            viewModel::nightsDetailBearWithUsMessagingLearnMore,
            viewModel::onYearSelected,
            viewModel::openNightsDetailNightsStayedTooltip,
            viewModel::openNightsDetailNightsBonusTooltip,
            viewModel::navigateToAccountActivity,
            viewModel::navigateToLifetimeStatus,
            viewModel::openNightsDetailMissingStayTooltip,
            viewModel::onNightsDetailDone
    )
}

@Composable
private fun NightsDetailViewContent(
        state: NightsDetailState,
        navigateToProgramBenefits: () -> Unit,
        learnMoreClicked: () -> Unit,
        onYearSelected: (Int) -> Unit,
        onNightsStayedTooltipClicked: () -> Unit,
        onBonusNightsTooltipClicked: () -> Unit,
        onSeeAccountActivityClicked: () -> Unit,
        onSeeLifetimeStatusClicked: () -> Unit,
        onMissingPastStayClicked: () -> Unit,
        onUpClicked: () -> Unit
) {
    CollapsibleHeaderLayout(
            collapsedContent = {
        Text(
                R.string.NIGHTS_DETAIL_NIGHTS_DETAIL, Text.Type.SUB_TITLE,
                Text.Size.MEDIUM,
                Modifier.padding(vertical = 24.dp), maxLines = 2,
                overflow = TextOverflow.Ellipsis
        )
    }, expandedContent = {
        if (state.isLoading) {
            HeaderSkeletonView()
            return@CollapsibleHeaderLayout
        }
        ExpandedContent(state, navigateToProgramBenefits, learnMoreClicked)
    },
                            leftAction = {
                                Icon(
                                        painterResource(
                                                com.marriott.mrt.bonvoy_components.R.drawable.ic_arrow_back
                                        ),
                                        stringResource(
                                                com.marriott.mrt.bonvoy_components.R.string.BACK_ADA
                                        ),
                                        tint = BonvoyTheme.colors.iconAction,
                                        modifier = Modifier.clickable {
                                            onUpClicked()
                                        }.testTag("backButton")
                                )
                            },
                            requestExpandedContentHeightSet = {
                                state.isDisplayNightsDetailsEliteLevelCongratulations != null
                                        && state.isNightsRenewFeatureFlag != null
                                        && state.isNightsDetailBearWithUsMessagingVisible != null
                            }
    ) {
        if (state.isLoading) {
            ContentSkeletonView()
            return@CollapsibleHeaderLayout
        }
        CompositionLocalProvider(LocalContentColor provides BonvoyTheme.colors.iconDefault) {
            Column(
                    Modifier
                            .fillMaxSize()
                            .background(BonvoyTheme.colors.baseBackground)
                            .verticalScroll(rememberScrollState())
                            .padding(
                                    horizontal = BonvoyTheme.generalDimens.space_xlarge,
                            )
                            .padding(
                                    bottom = BonvoyTheme.generalDimens.space_xlarge
                            ).testTag("pageScroll"),
                    verticalArrangement = Arrangement.spacedBy(
                            BonvoyTheme.generalDimens.space_medium
                    )
            ) {
                TableRow(
                        modifier = Modifier.padding(
                                top = BonvoyTheme.generalDimens.space_demi_xlarge
                        ), left = {
                    Text(R.string.NIGHTS_DETAIL_NIGHTS_TOTAL, Text.Type.SUB_TITLE, Text.Size.LARGE)
                }, right = {
                    Dropdown(
                            state.displayNightsDetailYear, state.previousYearsList,
                            modifier = Modifier.testTag("yearDropDown"),
                            dropdownModifier = Modifier.fillMaxWidth(.43f)
                    ) { _, value ->
                        value.toIntOrNull()?.let {
                            onYearSelected(it)
                        }
                    }
                })
                TableRow(
                        modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_medium),
                        left = {
                            Row(
                                    Modifier.clickable { onNightsStayedTooltipClicked() },
                                    horizontalArrangement = Arrangement.spacedBy(
                                            BonvoyTheme.generalDimens.space_small
                                    )
                            ) {
                                Text(
                                        R.string.NIGHTS_DETAIL_NIGHTS_STAYED, Text.Type.SUB_TITLE,
                                        Text.Size.SMALL
                                )
                                Icon(
                                        painterResource(R.drawable.ic_info_10), null,
                                        Modifier.size(16.dp)
                                )
                            }
                        }, right = {
                    Text(state.nightsDetailNightsStayed, Text.Type.SUB_TITLE, Text.Size.SMALL,
                         modifier = Modifier.testTag("nightsStayCount"))
                })
                Divider()
                DetailsRow(R.string.NIGHTS_DETAIL_PAID, state.nightsDetailPaid)
                DetailsRow(R.string.NIGHTS_DETAIL_REDEEMED, state.nightsDetailRedeemed)
                TableRow(
                        modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_large),
                        left = {
                            Row(
                                    Modifier.clickable { onBonusNightsTooltipClicked() },
                                    horizontalArrangement = Arrangement.spacedBy(
                                            BonvoyTheme.generalDimens.space_small
                                    )
                            ) {
                                Text(
                                        R.string.NIGHTS_DETAIL_BONUS_NIGHTS, Text.Type.SUB_TITLE,
                                        Text.Size.SMALL
                                )
                                Icon(
                                        painterResource(R.drawable.ic_info_10), null,
                                        Modifier.size(16.dp)
                                )
                            }
                        }, right = {
                    Text(state.nightsDetailBonusNights, Text.Type.SUB_TITLE, Text.Size.SMALL,
                            modifier = Modifier.testTag("bonusNightsCount"))
                })
                Divider()
                DetailsRow(state.nightsDetailPromotionalDescription, state.nightsDetailPromotional)
                DetailsRow(
                        state.nightsDetailRewardsCreditCardDescription,
                        state.nightsDetailRewardsCreditCard
                )
                DetailsRow(
                        state.nightsDetailRewardsEventsDescription, state.nightsDetailRewardsEvents
                )
                TableRow(
                        modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_large),
                        left = {
                            Text(
                                    stringResource(
                                            R.string.NIGHTS_DETAIL_YEAR_TOTAL_FORMAT,
                                            state.displayNightsDetailYear
                                    ), Text.Type.SUB_TITLE,
                                    Text.Size.SMALL,
                                    modifier = Modifier.testTag("yearTotalNights")
                            )
                        }, right = {
                    Text(state.nightsDetailTotalNights, Text.Type.SUB_TITLE, Text.Size.SMALL,
                         modifier = Modifier.testTag("totalNightsCount"))
                })
                Divider()
                if (state.isTotalQualifiedSpendLabelVisibility) {
                    DetailsRow(
                            R.string.NIGHTS_DETAIL_TOTAL_QUALIFIED_SPEND_LABEL,
                            state.totalQualifiedSpend
                    )
                }
                Column {
                    TextButton(
                            stringResource(R.string.NIGHTS_DETAIL_SEE_ALL_ACCOUNT_ACTIVITY_LABEL),
                            rightIcon = R.drawable.ic_forward_arrow_10,
                            modifier = Modifier.padding(vertical = 12.dp)
                                    .testTag("seeAllActivityLink")
                    ) {
                        onSeeAccountActivityClicked()
                    }
                    TextButton(
                            stringResource(
                                    R.string.NIGHTS_DETAIL_SEE_LIFETIME_STATUS_PROGRESS_LABEL
                            ),
                            rightIcon = R.drawable.ic_forward_arrow_10,
                            modifier = Modifier.padding(vertical = 12.dp)
                                    .testTag("seeLifetimeStatusProgressLink")
                    ) {
                        onSeeLifetimeStatusClicked()
                    }
                }
                Divider(Modifier.padding(bottom = BonvoyTheme.generalDimens.space_medium))
                Row(Modifier.clickable { onMissingPastStayClicked() }) {
                    Text(R.string.NIGHTS_DETAIL_MISSING_STAY, Text.Type.BODY, Text.Size.X_SMALL)
                    Icon(
                            painterResource(R.drawable.ic_info_10), null,
                            Modifier
                                    .padding(start = BonvoyTheme.generalDimens.space_small)
                                    .size(16.dp)
                                    .testTag("missingPastDayLink")
                    )
                }
            }
        }
    }
}

@Composable
private fun TableRow(
        left: @Composable RowScope.() -> Unit,
        right: @Composable RowScope.() -> Unit,
        modifier: Modifier = Modifier
) {
    Row(
            modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
    ) {
        left()
        right()
    }
}

@Composable
private fun DetailsRow(
        @StringRes left: Int,
        right: String,
        modifier: Modifier = Modifier
) {
    DetailsRow(stringResource(left), right, modifier)
}

@Composable
private fun DetailsRow(
        left: String,
        right: String,
        modifier: Modifier = Modifier
) {
    TableRow(left = {
        Text(left, Text.Type.BODY, Text.Size.X_SMALL, colorType = Text.ColorType.ALTERNATE,modifier = Modifier.testTag("rowText"))
    }, right = {
        Text(right, Text.Type.BODY, Text.Size.X_SMALL, colorType = Text.ColorType.ALTERNATE,modifier = Modifier.testTag("rowCount"))
    }, modifier)
}

@Composable

private fun ExpandedContent(
        state: NightsDetailState,
        navigateToProgramBenefits: () -> Unit,
        learnMoreClicked: () -> Unit,
) {
    Column(
            Modifier
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
    ) {
        Text(
                R.string.NIGHTS_DETAIL_NIGHTS_DETAIL, Text.Type.TITLE, Text.Size.SMALL,
                Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_medium,
                        bottom = BonvoyTheme.generalDimens.space_large
                ).testTag("pageTitle")
        )
        Text(state.nightsDetailProgramBenefitMemberLevel, Text.Type.SUB_TITLE, Text.Size.LARGE,
             modifier = Modifier.testTag("memberLevel"))
        if (state.isDisplayNightsDetailsEliteLevelCongratulations == true) {
            Row(Modifier.padding(top = BonvoyTheme.generalDimens.space_large)) {
                CompositionLocalProvider(LocalBonvoyColors provides BONVOY_DARK) {
                    Image(
                            painterResource(R.drawable.ic_my_account_promotion_achieved_10),
                            null,
                            Modifier.padding(top = BonvoyTheme.generalDimens.space_small),
                            colorFilter = ColorFilter.tint(
                                    colorResource(
                                            state.currentLevelType.findRewardLevelColorByCode(
                                                    Common.UIMode.DARK
                                            )
                                    )
                            )
                    )
                }
                Column(Modifier.padding(start = BonvoyTheme.generalDimens.space_large)) {
                    Text(
                            R.string.NIGHTS_DETAIL_CONGRATULATIONS_LABEL, Text.Type.SUB_TITLE,
                            Text.Size.MEDIUM
                    )
                    Text(
                            state.nightsDetailCongratulationsDescription, Text.Type.BODY,
                            Text.Size.SMALL, modifier = Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_small,
                            bottom = BonvoyTheme.generalDimens.space_large
                    )
                    )
                }
            }
            Divider()
        }
        if (state.isNightsDetailBearWithUsMessagingVisible == true) {
            Card(
                    Card.Type.TYPE_9,
                    Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_demi_xlarge,
                            bottom = BonvoyTheme.generalDimens.space_xlarge
                    )
            ) {
                Row(
                        Modifier
                                .background(BonvoyTheme.colors.contentBackground)
                                .padding(horizontal = BonvoyTheme.generalDimens.space_large)
                                .padding(
                                        top = BonvoyTheme.generalDimens.space_large,
                                        bottom = BonvoyTheme.generalDimens.space_medium
                                )
                ) {
                    Image(
                            painterResource(R.drawable.ic_ico_elitestatus_10), null
                    )
                    Column(Modifier.padding(start = BonvoyTheme.generalDimens.space_large)) {
                        Text(
                                state.nightsDetailBearWithUsMessagingTitle, Text.Type.SUB_TITLE,
                                Text.Size.SMALL, modifier = Modifier.testTag("nightsDetailBearWithUsMessagingTitle")
                        )
                        Text(
                                state.nightsDetailBearWithUsMessagingSubTitle, Text.Type.BODY,
                                Text.Size.X_SMALL, colorType = Text.ColorType.ALTERNATE,
                                modifier = Modifier.padding(
                                        top = BonvoyTheme.generalDimens.space_small,
                                        bottom = BonvoyTheme.generalDimens.space_medium
                                ).testTag("nightsDetailBearWithUsMessagingSubTitle")
                        )
                        TextButton(
                                stringResource(R.string.LEARN_MORE),
                                rightIcon = R.drawable.ic_forward_arrow_10,
                                padding = PaddingValues(0.dp),
                                modifier = Modifier.padding(vertical = 12.dp).testTag("learnMoreCTA")
                        ) {
                            learnMoreClicked()
                        }
                    }
                }
            }
        } else if (state.isNightsRenewFeatureFlag == true) {
            Row(
                    Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_large,
                            bottom = BonvoyTheme.generalDimens.space_xlarge
                    )
            ) {
                Image(
                        painterResource(state.eliteLevelRenewalStatusIcon), null,
                        Modifier.padding(top = BonvoyTheme.generalDimens.space_small)
                                .testTag("nightsStatusImage"),
                        colorFilter = ColorFilter.tint(
                                colorResource(
                                        state.currentLevelType.findRewardLevelColorByCode(
                                                Common.UIMode.DARK
                                        )
                                )
                        )
                )
                Column(Modifier.padding(start = BonvoyTheme.generalDimens.space_large)) {
                    Text(
                            state.nightsDetailRenewalStatusLabel, Text.Type.SUB_TITLE,
                            Text.Size.MEDIUM,
                            modifier = Modifier.testTag("nightsStatusTitle")
                    )
                    Text(
                            state.nightsDetailStretchMessage, Text.Type.BODY,
                            Text.Size.SMALL, modifier = Modifier.padding(
                            top = BonvoyTheme.generalDimens.space_small,
                            bottom = BonvoyTheme.generalDimens.space_large
                    ).testTag("nightsStatusDescription")
                    )
                    TextButton(
                            stringResource(R.string.NIGHTS_DETAIL_PREVIEW_BENEFITS_LABEL),
                            rightIcon = R.drawable.ic_forward_arrow_10,
                            modifier = Modifier.testTag("previewBenefitLink")
                    ) {
                        navigateToProgramBenefits()
                    }
                }
            }
        }
    }
}

@Composable
private fun HeaderSkeletonView() {
    Column(
            Modifier
                    .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                    .padding(top = BonvoyTheme.generalDimens.space_xlarge)
    ) {
        SkeletonLoaderText(
                Modifier.padding(bottom = BonvoyTheme.generalDimens.space_demi_xlarge),
                SkeletonSize.LARGE,
                SkeletonLength.THREE_QUARTERS
        )
        SkeletonLoaderText()
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_large),
                SkeletonSize.SMALL,
                SkeletonLength.THREE_QUARTERS
        )
        SkeletonLoaderText(
                Modifier.padding(vertical = BonvoyTheme.generalDimens.space_medium),
                SkeletonSize.SMALL, SkeletonLength.HALF
        )
        SkeletonLoaderText(size = SkeletonSize.SMALL, length = SkeletonLength.QUARTER)
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_large, bottom = 30.dp),
                SkeletonSize.SMALL,
                length = SkeletonLength.HALF
        )
    }
}

@Composable
private fun ContentSkeletonView() {
    Column(
            Modifier
                    .fillMaxSize()
                    .background(BonvoyTheme.colors.baseBackground)
                    .padding(BonvoyTheme.generalDimens.space_xlarge)
    ) {
        SkeletonLoaderText()
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
                SkeletonSize.SMALL
        )
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_large),
                SkeletonSize.SMALL,
                SkeletonLength.HALF
        )
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_large),
                SkeletonSize.SMALL,
                SkeletonLength.QUARTER
        )
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
                SkeletonSize.SMALL
        )
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_large),
                SkeletonSize.SMALL,
                SkeletonLength.HALF
        )
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_large),
                SkeletonSize.SMALL,
                SkeletonLength.QUARTER
        )
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_large),
                SkeletonSize.SMALL,
                SkeletonLength.HALF
        )
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
                SkeletonSize.SMALL
        )
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_large),
                SkeletonSize.SMALL,
                SkeletonLength.HALF
        )
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_xlarge),
                SkeletonSize.SMALL,
                SkeletonLength.QUARTER
        )
        SkeletonLoaderText(
                Modifier.padding(top = BonvoyTheme.generalDimens.space_large),
                SkeletonSize.SMALL,
                SkeletonLength.HALF
        )
    }
}

@Preview
@Composable
private fun NightsDetailViewContentPreview() {
    BonvoyTheme {
        NightsDetailViewContent(
                NightsDetailState(
                eliteLevelRenewalStatusIcon = R.drawable.ic_renew_icon,
                isTotalQualifiedSpendLabelVisibility = true,
                totalQualifiedSpend = "$123.45 USD",
                nightsDetailBearWithUsMessagingTitle = "Unlock more benefits",
                nightsDetailBearWithUsMessagingSubTitle = "Unlock more benefits"
        ), {}, {}, {}, {}, {}, {}, {}, {}, {})
    }
}