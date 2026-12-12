package com.marriott.mrt.v10.features.loyalty.account_hub.view.headerarc

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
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
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.composables.TextButton
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.RawLoyaltyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColorByCode
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getAccountHubBackgroundBrush
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getRewardLevelDescription
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.MyAccountMemberRewardsMeterData
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubEarningsTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubHeaderArcTileItem

@SuppressWarnings("LongParameterList", "LongComposableMethod")
@Composable
fun HeaderArcTileView(
        item: AccountHubHeaderArcTileItem,
        showMemberTierExpirationMessage: Boolean,
        onEliteStatusClicked: () -> Unit,
        onNightsDetailsClicked: () -> Unit,
        onAnnualQualifyingSpendingClicked: () -> Unit,
        onCloseMemberTierExpirationMessage: () -> Unit,
        onAnimationHasPlayed: () -> Unit,
        onShowLevelLabels: () -> Unit,
        onShowMemberTierMessage: () -> Unit
) {
    Column(
            Modifier
                    .fillMaxWidth()
                    .background(BonvoyTheme.colors.contentBackground)
                    .padding(
                            top = BonvoyTheme.generalDimens.space_large,
                            bottom = BonvoyTheme.generalDimens.space_demi_xlarge
                    )
    ) {
        Row(
                Modifier
                        .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                        .clickable { onEliteStatusClicked() },
                verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                    painterResource(item.memberIconBackground),
                    stringResource(R.string.ELITE_STATUS_ADA),
                    Modifier
                            .size(BonvoyTheme.generalDimens.space_xlarge)
                            .testTag("statusImage")
            )
            Column(
                    Modifier
                            .weight(1f)
                            .padding(start = BonvoyTheme.generalDimens.space_medium)
            ) {
                Row(
                        Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column() {
                        Text(
                                R.string.YOUR_LEVEL, Text.Type.BODY, Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE
                        )
                        Text(item.memberLevelText ?: "", Text.Type.SUB_TITLE, Text.Size.MEDIUM,
                             modifier = Modifier.testTag("memberLevelText"))
                    }
                    item.activeBenefitsCount?.let {
                        Row(
                                Modifier
                                        .padding(start = BonvoyTheme.generalDimens.space_small),
                                verticalAlignment = Alignment.CenterVertically
                        ) {
                            val textColor = item.memberLevel?.let {
                                if (RewardLevelTypes.LevelDescription.isBasicMember(it.getRewardLevelDescription())) {
                                    RawLoyaltyColors.member_middle
                                } else null
                            } ?: item.memberLevel.findRewardLevelComposeColorByCode()
                            Text(
                                    stringResource(
                                            R.string.ACCOUNT_HUB_EXCLUSIVE_BENEFITS_NOTIFICATION,
                                            it
                                    ), Text.Type.BODY, Text.Size.X_SMALL,
                                    colorType = Text.ColorType.CUSTOM(textColor),
                                    modifier = Modifier.testTag("exclusiveBenefitButton")
                            )
                            Image(
                                    painterResource(R.drawable.ic_arrow_right_10), null,
                                    Modifier.size(BonvoyTheme.generalDimens.space_demi_large),
                                    colorFilter = ColorFilter.tint(textColor)
                            )
                        }
                    }
                }
            }
        }
        Divider(
                Modifier
                        .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                        .padding(top = BonvoyTheme.generalDimens.space_large)
        )
        RewardsLevelArc(
                item.myAccountMemberRewardsMeterData,
                item.noPointsVisible(),
                Modifier
                        .padding(horizontal = 12.dp)
                        .padding(top = BonvoyTheme.generalDimens.space_large),
                onAnimationHasPlayed,
                onShowLevelLabels,
                onShowMemberTierMessage
        )
        if (item.nightsDetailsButtonVisible()) {
            TextButton(
                    stringResource(R.string.REWARDS_NIGHTS_THIS_YEAR),
                    Modifier
                            .align(Alignment.CenterHorizontally)
                            .padding(bottom = BonvoyTheme.generalDimens.space_small)
                            .testTag("nightsDetailsButton"),
                    rightIcon = R.drawable.ic_arrow_right_10
            ) { onNightsDetailsClicked() }
        }
        if (showMemberTierExpirationMessage && item.memberTierExpirationMessage != null) {
            val backgroundBrush = item.memberLevel?.getAccountHubBackgroundBrush()
            val backgroundShape = RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_m)
            Box(
                    Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .padding(
                                    top = BonvoyTheme.generalDimens.space_medium,
                                    bottom = BonvoyTheme.generalDimens.space_large
                            )
                            .applyIf(backgroundBrush != null, elseBlock = {
                                background(BonvoyTheme.colors.baseBackground, backgroundShape)
                            }) {
                                background(backgroundBrush!!, backgroundShape)
                            }
                            .padding(
                                    vertical = BonvoyTheme.generalDimens.space_demi_large,
                                    horizontal = BonvoyTheme.generalDimens.space_large
                            )
            ) {
                Row(Modifier.fillMaxWidth()) {
                    Text(
                            item.memberTierExpirationMessage, Text.Type.BODY, Text.Size.X_SMALL,
                            Modifier.weight(1f).testTag("nightsInfoText"),
                            colorType = Text.ColorType.CUSTOM(
                            StaticBonvoyColors.base_20
                    )
                    )
                    Image(
                            painterResource(R.drawable.ic_close_10),
                            stringResource(R.string.CLOSE_ADA), Modifier
                                    .size(14.dp)
                                    .clickable { onCloseMemberTierExpirationMessage() }
                                    .testTag("closeNightsInfoButton"),
                            colorFilter = ColorFilter.tint(StaticBonvoyColors.base_20)
                    )
                }
            }
        }
        if (item.isRevenueCountVisible) {
            Row(
                    Modifier
                            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
                            .fillMaxWidth()
                            .background(
                                    BonvoyTheme.colors.baseBackground,
                                    RoundedCornerShape(
                                            BonvoyTheme.generalDimens.border_radius_m
                                    )
                            )
                            .clickable { onAnnualQualifyingSpendingClicked() }
                            .padding(BonvoyTheme.generalDimens.space_demi_large),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                        R.string.REDESIGN_ANNUAL_QUALIFYING_SPEND, Text.Type.BODY,
                        Text.Size.X_SMALL, maxLines = 1, overflow = TextOverflow.Ellipsis
                )
                Image(
                        painterResource(R.drawable.ic_info_10),
                        null,
                        Modifier
                                .padding(start = BonvoyTheme.generalDimens.space_small)
                                .size(BonvoyTheme.generalDimens.space_large),
                        colorFilter = ColorFilter.tint(BonvoyTheme.colors.iconDefault)
                )
                Spacer(Modifier.weight(1f))
                Text(item.displayTotalRevenue, Text.Type.SUB_TITLE, Text.Size.SMALL)
            }
        }
    }
}

@Preview(locale = "zh")
@Composable
private fun HeaderArcTilePreview_ZH() {
    HeaderArcTilePreview()
}

@SuppressWarnings("Wrapping")
@Preview
@Composable
private fun HeaderArcTilePreview() {
    BonvoyTheme {
        HeaderArcTileView(AccountHubHeaderArcTileItem(
                "SLR",
                "Silver Elite",
                "You're Only 4 Nights Away from Ambassador Elite",
                R.drawable.ic_member_10,
                MyAccountMemberRewardsMeterData(
                        65,
                        100,
                        "GAC",
                        true,
                        false,
                        memberTierMessage = stringResource(
                                R.string.ACCOUNT_TAB_ACCOUNT_HEADER_ARC_TIER_MESSAGE_RENEWAL, 5
                        )
                ),
                true,
                10,
                true,
                1234,
                "$12.34",
                memberTierExpirationMessage = "You haven\'t achieved the necessary nights to keep your membership level this year.",
                headerTiles = listOf(
                        AccountHubEarningsTileItem(
                                propertyName = "Your stay at Park MGM Las Vegas 1",
                                pointsText = "123 Points Earned",
                                imageUrl = "",
                                propertyCode = "NYCMQ",
                                brandCode = "MC",
                                earnSummaryInfo = ""
                        ),
                        AccountHubEarningsTileItem(
                                propertyName = "Your stay at Park MGM Las Vegas 2",
                                pointsText = "123 Points Earned",
                                imageUrl = "",
                                propertyCode = "NYCMQ",
                                brandCode = "MC",
                                earnSummaryInfo = ""
                        ),
                        AccountHubEarningsTileItem(
                                propertyName = "Your stay at Park MGM Las Vegas 3",
                                pointsText = "123 Points Earned",
                                imageUrl = "",
                                propertyCode = "NYCMQ",
                                brandCode = "MC",
                                earnSummaryInfo = ""
                        )
                ),
        ), true, {}, {}, {}, {}, {}, {}, {})
    }
}
