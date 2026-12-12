package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.view

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItem
import com.marriott.mrt.v10.features.loyalty.account_hub.viewModel.adapter_model.WalletRewardsItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletDetailIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletDetailState
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand.CoBrandLoyaltyOfferItemListView

internal object WalletDetailUi : BaseComposeUI<WalletDetailState, WalletDetailIntent>() {

    @Composable
    override fun BuildUI(
        state: WalletDetailState,
        processIntent: (WalletDetailIntent) -> Unit,
    ) {
        var showBottomSheet by remember { mutableStateOf(false) }

        Column(
            modifier = Modifier
                .background(color = colors.contentBackground)
                .statusBarsPadding()
                .fillMaxSize(),
        ) {
            Toolbar(
                processIntent = processIntent,
                onShowBottomSheet = {
                    showBottomSheet = true
                    processIntent(WalletDetailIntent.OnMoreOptionsClick)
                }
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
            ) {
                CardsPager(
                    modifier = Modifier.padding(
                        top = generalDimens.space_large,
                        bottom = generalDimens.space_demi_xlarge,
                    ),
                    state = state,
                    processIntent = processIntent,
                )

                HorizontalDivider(
                    thickness = generalDimens.space_medium,
                    color = colors.baseBackground,
                )

                KeyActionList(
                    state = state,
                    processIntent = processIntent,
                )
            }
        }

        if (showBottomSheet) {
            WalletMoreBottomSheet(
                processIntent = processIntent,
                onDismiss = { showBottomSheet = false },
            )
        }
    }

    @Composable
    private fun Toolbar(
        processIntent: (WalletDetailIntent) -> Unit,
        onShowBottomSheet: () -> Unit,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .padding(horizontal = 28.dp),
        ) {
            Icon(
                modifier = Modifier
                    .clickable {
                        processIntent(WalletDetailIntent.OnNavigateBackClick)
                    }
                    .wrapContentSize()
                    .padding(generalDimens.space_small)
                    .align(Alignment.CenterStart),
                painter = painterResource(R.drawable.ic_arrow_back_10),
                contentDescription = null,
                tint = colors.iconDefault,
            )

            Text(
                modifier = Modifier.align(Alignment.Center),
                text = stringResource(R.string.WALLET),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
            )

            Icon(
                modifier = Modifier
                    .clickable(onClick = onShowBottomSheet)
                    .wrapContentSize()
                    .padding(generalDimens.space_small)
                    .align(Alignment.CenterEnd),
                painter = painterResource(R.drawable.ic_more_10),
                contentDescription = null,
                tint = colors.iconDefault,
            )
        }
    }

    @Composable
    private fun CardsPager(
        modifier: Modifier,
        state: WalletDetailState,
        processIntent: (WalletDetailIntent) -> Unit,
    ) {
        val cards = remember(
            state.memberCard,
            state.giftCards,
        ) {
            buildList {
                state.memberCard?.run { add(this) }
                addAll(state.giftCards)
            }
        }

        HorizontalPager(
            modifier = modifier,
            state = rememberPagerState(pageCount = cards::size),
            key = { index ->
                cards.getOrNull(index)?.key(index) ?: index
            },
            contentPadding = PaddingValues(horizontal = generalDimens.space_xlarge),
            pageSpacing = generalDimens.space_large,
        ) { index ->
            cards.getOrNull(index)?.Content(processIntent)
        }
    }

    @Composable
    private fun KeyActionList(
        state: WalletDetailState,
        processIntent: (WalletDetailIntent) -> Unit,
    ) {
        Column(modifier = Modifier.padding(vertical = generalDimens.space_medium)) {
            KeyActionListItems(
                state = state,
                processIntent = processIntent,
            )

            CoBrandLoyaltyOfferItemListView(
                offerItems = state.coBrandLoyaltyOfferItems,
                onClicked = { url ->
                    url?.run {
                        processIntent(WalletDetailIntent.OnNavigateToWeb(this))
                    }
                }
            )
        }
    }

    @Composable
    private fun KeyActionListItems(
        state: WalletDetailState,
        processIntent: (WalletDetailIntent.KeyActions) -> Unit,
    ) {
        state.rewardsItem?.run {
            KeyActionListItem(
                item = this,
                iconRes = R.drawable.ic_wallet_rewards,
                titleRes = R.string.DATE_FILTER_TYPE_REWARDS,
                subTitle = stringResource(
                    R.string.WALLET_SUBTITLE_REWARDS,
                    stringResource(R.string.WALLET_NUMBER_REWARDS, total),
                ),
                numberString = R.string.WALLET_NUMBER_REWARDS,
                onClick = {
                    processIntent(WalletDetailIntent.KeyActions.OnRewardsClick)
                }
            )
        }

        state.giftCardsItem?.run {
            KeyActionListItem(
                item = this,
                iconRes = R.drawable.ic_gift_card,
                titleRes = R.string.REDEEM_SHOPPING_GIFT_CARDS_TITLE,
                subTitle = stringResource(
                    R.string.WALLET_SUBTITLE_GIFT_CARDS,
                    stringResource(R.string.WALLET_NUMBER_CARDS, total),
                ),
                numberString = R.string.WALLET_NUMBER_CARDS,
                onClick = {
                    processIntent(WalletDetailIntent.KeyActions.OnGiftCardsClick)
                }
            )
        }

        state.paymentsItem?.run {
            KeyActionListItem(
                item = this,
                iconRes = R.drawable.ic_digital_wallet_credit_card_10,
                titleRes = R.string.PROFILE_HUB_PAYMENT_METHODS,
                subTitle = stringResource(
                    R.string.WALLET_SUBTITLE_PAYMENT,
                    stringResource(R.string.WALLET_NUMBER_CARDS, total),
                ),
                numberString = R.string.WALLET_NUMBER_CARDS,
                onClick = {
                    processIntent(WalletDetailIntent.KeyActions.OnPaymentsClick)
                }
            )
        }

        KeyActionListItem(
            item = remember(::WalletRewardsItem),
            iconRes = R.drawable.ic_activities_history,
            titleRes = R.string.REWARDS_PAGE_ACCOUNT_ACTIVITY_TITLE,
            subTitle = stringResource(R.string.WALLET_SUBTITLE_ACTIVITY),
            numberString = R.string.WALLET_NUMBER_REWARDS,
            divider = false,
            onClick = {
                processIntent(WalletDetailIntent.KeyActions.OnActivitiesClick)
            }
        )
    }

    @Composable
    private fun KeyActionListItem(
        item: WalletRewardsItem,
        @DrawableRes iconRes: Int,
        @StringRes titleRes: Int,
        subTitle: String,
        @StringRes numberString: Int,
        divider: Boolean = true,
        onClick: () -> Unit,
    ) {
        Row(
            modifier = Modifier
                .clickable(onClick = onClick)
                .padding(
                    vertical = generalDimens.space_large,
                    horizontal = generalDimens.space_xlarge,
                )
                .fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = colors.iconDefault,
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(generalDimens.space_small),
            ) {
                Text(
                    text = stringResource(titleRes),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                )

                Row {
                    Text(
                        text = "$subTitle${item.status.pointOrEmpty}",
                        type = Text.Type.BODY,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                    )

                    when (item.status) {
                        is WalletRewardsItemStatus.ExpiringSoon -> {
                            Text(
                                text = stringResource(
                                    R.string.WALLET_EXPIRING,
                                    stringResource(numberString, item.status.total),
                                    stringResource(R.string.ACCOUNT_HUB_QUICK_MY_REWARDS_BADGE_EXPIRING),
                                ),
                                type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.CUSTOM(colors.attentionText),
                            )
                        }

                        WalletRewardsItemStatus.New ->
                            Text(
                                text = stringResource(R.string.ACCOUNT_HUB_QUICK_MY_REWARDS_BADGE_NEW),
                                type = Text.Type.BODY,
                                textSize = Text.Size.X_SMALL,
                                colorType = Text.ColorType.CUSTOM(colors.successText),
                            )

                        null -> Unit
                    }
                }
            }

            Icon(
                painter = painterResource(R.drawable.ic_arrow_right_10),
                contentDescription = null,
                tint = colors.iconDefault,
            )
        }

        if (divider) {
            HorizontalDivider(
                modifier = Modifier.padding(horizontal = generalDimens.space_xlarge),
                color = colors.divider,
            )
        }
    }

    private val WalletRewardsItemStatus?.pointOrEmpty: String
        get() = if (this == null) "" else "·"
}

@MrtPreview
@Composable
private fun WalletDetailPreview() {
    BonvoyTheme {
        WalletDetailUi.BuildUI(
            state = WalletDetailState(
                memberCard = mockWalletMemberCardItem,
                giftCards = listOf(mockWalletGiftCardItem),
                rewardsItem = WalletRewardsItem(
                    total = "3",
                    status = WalletRewardsItemStatus.ExpiringSoon(1),
                ),
                giftCardsItem = WalletRewardsItem(
                    total = "2",
                    status = WalletRewardsItemStatus.New,
                ),
                paymentsItem = WalletRewardsItem(
                    total = "99",
                    status = null,
                ),
            ),
            processIntent = {},
        )
    }
}
