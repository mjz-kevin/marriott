package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.annotation.StringRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.text.MBadge
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.AccountHubWalletItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItemStatus
import com.marriott.mrt.v10.features.loyalty.sub_features.account_signed_out_state.view_model.headerBackgroundBrush
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItemListView
import java.text.NumberFormat
import java.util.Locale

private const val CARD_HEADER_BG_ALPHA = 0.1F

@Composable
internal fun AccountHubWalletView(
    item: AccountHubWalletItem,
    processIntent: (AccountHubWalletViewIntent) -> Unit,
) {
    Column(
        Modifier
            .background(colors.contentBackground)
            .fillMaxWidth()
            .padding(bottom = generalDimens.space_xlarge),
    ) {
        Row(
            Modifier
                .padding(top = generalDimens.space_xlarge)
                .padding(horizontal = generalDimens.space_xlarge),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                modifier = Modifier.size(20.dp),
                painter = painterResource(id = R.drawable.ic_wallet),
                contentDescription = null,
                tint = colors.iconDefault,
            )

            Text(
                text = R.string.MY_WALLET,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                modifier = Modifier.padding(start = generalDimens.space_medium)
            )
        }

        WalletCard(
            modifier = Modifier
                .padding(top = generalDimens.space_demi_xlarge)
                .padding(horizontal = generalDimens.space_xlarge)
                .fillMaxWidth(),
            item = item,
            processIntent = processIntent,
        )

        PointsLinkCardsLazyRow(
            modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
            rewardsLevel = item.rewardsLevel,
            processIntent = processIntent,
        )

        CoBrandLoyaltyOfferItemListView(
            modifier = Modifier.padding(top = generalDimens.space_demi_xlarge),
            offerItems = item.coBrandLoyaltyOfferItems,
            onClicked = {
                processIntent(AccountHubWalletViewIntent.OnCoBrandLoyaltyOfferItemClicked(it))
            }
        )
    }
}

@Composable
private fun WalletCard(
    modifier: Modifier,
    item: AccountHubWalletItem,
    processIntent: (AccountHubWalletViewIntent) -> Unit,
) {
    Card(
        type = Card.Type.TYPE_2,
        modifier = modifier,
    ) {
        CardHeader(
            item = item,
            processIntent = processIntent,
        )

        RewardOrGiftCard(
            item = item,
            processIntent = processIntent,
        )

        Row(
            modifier = Modifier
                .padding(bottom = generalDimens.space_demi_large)
                .clickable {
                    processIntent(AccountHubWalletViewIntent.OnNavigateToWalletDetailClicked)
                }
                .padding(all = generalDimens.space_small),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = R.string.GO_TO_WALLET,
                type = Text.Type.BUTTON,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.DEFAULT,
            )

            Icon(
                modifier = Modifier.size(generalDimens.chip_default_icon_size),
                painter = painterResource(id = R.drawable.ic_arrow_right_10),
                contentDescription = null,
                tint = colors.iconDefault,
            )
        }
    }
}

@Composable
private fun CardHeader(
    item: AccountHubWalletItem,
    processIntent: (AccountHubWalletViewIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                brush = remember(item.rewardsLevel, item.rewardsLevel::headerBackgroundBrush),
                alpha = CARD_HEADER_BG_ALPHA,
            ),
    ) {
        Row(
            Modifier
                .padding(top = generalDimens.space_demi_large)
                .padding(horizontal = generalDimens.space_large)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_small),
        ) {
            Text(
                modifier = Modifier.padding(vertical = generalDimens.space_small),
                text = R.string.REWARDS_POINTS,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
            )

            item.expiredDate?.let {
                Text(
                    text = "$it ⓘ",
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                    modifier = Modifier
                        .clickable {
                            processIntent(AccountHubWalletViewIntent.OnPointsExpirationDateClicked)
                        }
                        .wrapContentSize()
                        .padding(all = generalDimens.space_small),
                )
            }
        }

        Row(
            Modifier
                .padding(
                    start = generalDimens.space_large,
                    end = generalDimens.space_demi_large,
                    bottom = generalDimens.space_demi_large,
                )
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            PointsText(
                modifier = Modifier.alignByBaseline(),
                item = item,
                processIntent = processIntent,
            )

            Row(
                modifier = Modifier
                    .padding(top = generalDimens.space_small)
                    .clickable {
                        processIntent(AccountHubWalletViewIntent.OnAccountActivityClicked)
                    }
                    .alignByBaseline()
                    .wrapContentSize()
                    .padding(generalDimens.space_small),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_small),
            ) {
                Text(
                    modifier = Modifier,
                    text = R.string.ACCOUNT_TAB_ACCOUNT_ACTIVITY_BUTTON_TITLE,
                    type = Text.Type.BUTTON,
                    textSize = Text.Size.SMALL,
                    colorType = Text.ColorType.DEFAULT,
                )

                Icon(
                    painter = painterResource(id = R.drawable.ic_arrow_forward_10),
                    contentDescription = null,
                    tint = colors.iconDefault,
                )
            }
        }
    }
}

@Composable
private fun RewardOrGiftCard(
    item: AccountHubWalletItem,
    processIntent: (AccountHubWalletViewIntent) -> Unit,
) {
    var width by remember { mutableStateOf(0.dp) }
    val density = LocalDensity.current

    ConstraintLayout(
        modifier = Modifier
            .fillMaxWidth()
            .onSizeChanged {
                width = with(density) {
                    it.width.toDp()
                }
            },
    ) {
        val (topDivider, content) = createRefs()
        val (rewardsBadge, giftCardBadge) = createRefs()
        val generalDimens = generalDimens

        HorizontalDivider(
            modifier = Modifier.constrainAs(topDivider) {
                top.linkTo(anchor = parent.top)
            },
            color = colors.divider,
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .constrainAs(content) {
                    top.linkTo(anchor = topDivider.bottom)
                    bottom.linkTo(anchor = parent.bottom)
                },
        ) {
            item.rewardsItem?.run {
                RewardOrGiftCardItem(
                    modifier = Modifier
                        .clickable {
                            processIntent(AccountHubWalletViewIntent.OnMyRewardsClicked)
                        }
                        .padding(vertical = generalDimens.space_large),
                    resId = R.string.DATE_FILTER_TYPE_REWARDS,
                    item = item.rewardsItem,
                )
            }

            if (item.rewardsItem != null && item.giftCardItem != null) {
                VerticalDivider(
                    modifier = Modifier
                        .fillMaxHeight()
                        .padding(vertical = generalDimens.space_large),
                    color = colors.divider,
                )
            }

            item.giftCardItem?.run {
                RewardOrGiftCardItem(
                    modifier = Modifier
                        .clickable {
                            processIntent(AccountHubWalletViewIntent.OnGiftCardsClicked)
                        }
                        .padding(vertical = generalDimens.space_large),
                    resId = R.string.REDEEM_SHOPPING_GIFT_CARDS_TITLE,
                    item = item.giftCardItem,
                )
            }
        }

        item.rewardsItem?.status?.run {
            MBadge(
                modifier = Modifier.constrainAs(rewardsBadge) {
                    start.linkTo(anchor = parent.start, margin = generalDimens.space_medium)
                    bottom.linkTo(anchor = parent.top, margin = -generalDimens.space_large)
                },
                text = text(),
                textColor = color(),
            )
        }

        item.giftCardItem?.status?.run {
            MBadge(
                modifier = Modifier.constrainAs(giftCardBadge) {
                    start.linkTo(anchor = parent.start, margin = width / 2 + generalDimens.space_medium)
                    bottom.linkTo(anchor = parent.top, margin = -generalDimens.space_large)
                },
                text = text(),
                textColor = color(),
            )
        }
    }

    HorizontalDivider(
        modifier = Modifier.padding(bottom = generalDimens.space_demi_large),
        color = colors.divider,
    )
}

@Composable
private fun PointsText(
    modifier: Modifier,
    item: AccountHubWalletItem,
    processIntent: (AccountHubWalletViewIntent) -> Unit,
) {
    var playNumbersAnimation by remember { mutableStateOf(item.shouldAnimatePoints) }
    val pointsAnimation by animateIntAsState(
        targetValue = if (playNumbersAnimation) item.previousPoints else item.currentPoints,
        animationSpec = tween(durationMillis = 2000, easing = LinearEasing)
    )
    val numberFormat = remember { NumberFormat.getInstance(Locale.getDefault()) }
    val formattedPoints = remember(key1 = pointsAnimation) {
        numberFormat.format(pointsAnimation)
    }

    LaunchedEffect(item.shouldAnimatePoints) {
        if (item.shouldAnimatePoints) {
            processIntent(AccountHubWalletViewIntent.OnPointsAnimationPlayed)
        }
    }

    Text(
        modifier = modifier,
        text = formattedPoints,
        type = Text.Type.PRICE,
        textSize = Text.Size.LARGE,
        maxLines = 1,
    )
}

@Composable
private fun RowScope.RewardOrGiftCardItem(
    modifier: Modifier,
    @StringRes resId: Int,
    item: WalletRewardsItem,
) {
    Column(
        modifier = modifier
            .padding(horizontal = generalDimens.space_large)
            .weight(1f),
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_small),
    ) {
        Text(
            text = resId,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.SMALL,
        )

        Text(
            text = item.total,
            type = Text.Type.PRICE,
            textSize = Text.Size.LARGE,
        )
    }
}

internal sealed interface AccountHubWalletViewIntent {
    data object OnPointsExpirationDateClicked : AccountHubWalletViewIntent
    data object OnPointsAnimationPlayed : AccountHubWalletViewIntent
    data class OnPointsCarouselItemClicked(val type: PointsLinkCardItemType) : AccountHubWalletViewIntent
    data object OnAccountActivityClicked : AccountHubWalletViewIntent
    data object OnNavigateToWalletDetailClicked : AccountHubWalletViewIntent
    data class OnCoBrandLoyaltyOfferItemClicked(val url: String?) : AccountHubWalletViewIntent
    data object OnMyRewardsClicked : AccountHubWalletViewIntent
    data object OnGiftCardsClicked : AccountHubWalletViewIntent
}

@SuppressWarnings("MagicNumber")
@MrtPreview
@Composable
private fun PointsTileViewPreview() {
    BonvoyTheme {
        AccountHubWalletView(
            item = AccountHubWalletItem(
                currentPoints = 99642209,
                previousPoints = 1000,
                expiredDate = "Expires Aug 01, 2025",
                showExpirationWarning = true,
                rewardsLevel = RewardsLevels.PLATINUM,
                shouldAnimatePoints = true,
                rewardsItem = WalletRewardsItem(
                    total = "99",
                    status = WalletRewardsItemStatus.ExpiringSoon(0),
                ),
                giftCardItem = WalletRewardsItem(
                    total = "99",
                    status = WalletRewardsItemStatus.New,
                ),
            ),
            processIntent = { _ -> },
        )
    }
}
