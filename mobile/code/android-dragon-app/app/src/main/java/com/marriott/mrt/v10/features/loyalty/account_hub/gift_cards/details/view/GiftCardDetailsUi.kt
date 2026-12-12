package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardExpiredCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardSecurityActionItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardSecurityControlActionType
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardStatusInfoItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardTransactionHistory
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view.tiles.GiftCardExpiredCardTile
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view.tiles.GiftCardInfoTile
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view.tiles.GiftCardRedemptionStatusTile
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view.tiles.GiftCardSecurityActionTileView
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsState
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardTransactionState
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItemStatus
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view.GiftCardView

internal object GiftCardDetailsUi : BaseComposeUI<GiftCardDetailsState, GiftCardDetailsIntent>() {

    @Composable
    override fun BuildUI(
        state: GiftCardDetailsState,
        processIntent: (GiftCardDetailsIntent) -> Unit,
    ) {
        Column(
            modifier = Modifier
                .background(color = colors.contentBackground)
                .statusBarsPadding()
                .fillMaxSize(),
        ) {
            Toolbar(
                processIntent = processIntent,
            )

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(color = colors.baseBackground)
            ) {
                state.giftCardItem?.let { giftCard ->
                    item(key = "gift_card") {
                        GiftCardView(
                            item = giftCard,
                            showPromotionalTag = true,
                            modifier = Modifier
                                .background(color = colors.contentBackground)
                                .padding(
                                    horizontal = generalDimens.app_margin,
                                    vertical = generalDimens.space_large
                                )
                        )
                    }
                }
                state.redemptionStatusInfoItem?.let { redemptionStatus ->
                    item(key = "redemption_status") {
                        GiftCardRedemptionStatusTile(
                            redemptionInfo = redemptionStatus,
                            processIntent = processIntent,
                            modifier = Modifier
                                .background(color = colors.contentBackground)
                                .padding(horizontal = generalDimens.app_margin)
                        )
                    }
                }

                state.statusInfo?.let { statusInfo ->
                    item(key = "status_info") {
                        GiftCardInfoTile(statusInfo = statusInfo)
                    }
                }

                state.expiredCardItem?.let { expiredCard ->
                    item(key = "expired_card") {
                        GiftCardExpiredCardTile(expiredCard = expiredCard)
                    }
                }

                state.securityActions.forEach { action ->
                    item(key = action.type) {
                        GiftCardSecurityActionTileView(action = action, processIntent = processIntent)
                    }
                }

                giftCardDetailsTransactionList(state = state.transactionState, processIntent = processIntent)
            }
        }
        GiftCardDialogs(state = state, processIntent = processIntent)
    }

    @Composable
    private fun Toolbar(
        processIntent: (GiftCardDetailsIntent) -> Unit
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
                        processIntent(GiftCardDetailsIntent.OnNavigateBackClick)
                    }
                    .wrapContentSize()
                    .padding(generalDimens.space_small)
                    .align(Alignment.CenterStart),
                painter = painterResource(R.drawable.ic_arrow_back_10),
                contentDescription = null,
                tint = colors.iconDefault,
            )
        }
    }
}

/**
 * Builds security actions based on gift card item status according to the specification:
 *
 * | Status         | Lock         | Report Lost | Remove |
 * |----------------|--------------|-------------|--------|
 * | Available      | ✅           | ✅          | ✅     |
 * | ExpiringSoon   | ✅           | ✅          | ✅     |
 * | NoBalance      | ✅           | ✅          | ✅    |
 * | Locked         | ✅ (checked) | ❌          | ❌     |
 * | ReportedLost   | ❌           | ❌          | ✅     |
 * | Expired        | ❌           | ❌          | ✅     |
 * | Unknown        | ❌           | ❌          | ❌     |
 */
@Suppress("LongMethod")
private fun buildSecurityActionsForPreview(
    status: GiftCardItemStatus
): List<GiftCardSecurityActionItem> {
    return when (status) {
        GiftCardItemStatus.ReportedLost -> listOf()

        GiftCardItemStatus.Expired -> listOf(
            GiftCardSecurityActionItem(
                type = GiftCardSecurityControlActionType.REMOVE_CARD,
                title = "移除卡片",
                startIconResId = R.drawable.ic_delete_10,
                endIconResId = R.drawable.ic_arrow_right_10,
                shouldDividerVisible = false
            )
        )

        GiftCardItemStatus.Locked -> listOf(
            GiftCardSecurityActionItem(
                type = GiftCardSecurityControlActionType.LOCK_CARD,
                title = "锁定卡片",
                startIconResId = R.drawable.ic_lock_10,
                isSwitchVisible = true,
                isSwitchChecked = true,
                shouldDividerVisible = true
            )
        )

        GiftCardItemStatus.Available,
        GiftCardItemStatus.NoBalance,
        GiftCardItemStatus.ExpiringSoon -> listOf(
            GiftCardSecurityActionItem(
                type = GiftCardSecurityControlActionType.LOCK_CARD,
                title = "锁定卡片",
                startIconResId = R.drawable.ic_lock_10,
                isSwitchVisible = true,
                isSwitchChecked = false,
                shouldDividerVisible = true
            ),
            GiftCardSecurityActionItem(
                type = GiftCardSecurityControlActionType.REPORT_LOST,
                title = "卡片挂失",
                startIconResId = R.drawable.ic_alert_large_10,
                endIconResId = R.drawable.ic_arrow_right_10,
                shouldDividerVisible = true
            ),
            GiftCardSecurityActionItem(
                type = GiftCardSecurityControlActionType.REMOVE_CARD,
                title = "移除卡片",
                startIconResId = R.drawable.ic_delete_10,
                endIconResId = R.drawable.ic_arrow_right_10,
                shouldDividerVisible = true
            )
        )

        GiftCardItemStatus.Unknown -> emptyList()
    }
}

@MrtPreview
@Composable
private fun Preview_ActiveCard_500Balance() {
    val giftCardItem = GiftCardItem(
        cardKey = "gift_card_1",
        status = GiftCardItemStatus.Available,
        balance = "$500.00",
        currency = "USD",
        expirationDate = "12/2026",
        serialNumber = "1234567890"
    )

    val state = GiftCardDetailsState(
        giftCardItem = giftCardItem,
        securityActions = buildSecurityActionsForPreview(giftCardItem.status),
        statusInfo = null,
        expiredCardItem = null,
        isLockSwitchChecked = false,
        transactionState = GiftCardTransactionState(
            transactionList = listOf(
                GiftCardTransactionHistory(
                    transactionDate = "MARCH 31, 2026",
                    transactionStoreName = "Marriott Marquis New York",
                    transactionAmount = "+$150.00"
                ),
                GiftCardTransactionHistory(
                    transactionDate = "MARCH 31, 2026",
                    transactionStoreName = "JW Marriott",
                    transactionAmount = "+$150.00"
                ),
                GiftCardTransactionHistory(
                    transactionDate = "MARCH 31, 2026",
                    transactionStoreName = "Marriott Marquis New York",
                    transactionAmount = "+$150.00"
                )
            )
        )
    )

    BonvoyTheme {
        GiftCardDetailsUi.BuildUI(state = state, processIntent = {})
    }
}

@MrtPreview
@Composable
private fun Preview_LockedCard() {
    val giftCardItem = GiftCardItem(
        cardKey = "gift_card_locked",
        status = GiftCardItemStatus.Locked,
        balance = "$500.00",
        currency = "USD",
        expirationDate = "12/2026",
        serialNumber = "1234567891"
    )

    val state = GiftCardDetailsState(
        giftCardItem = giftCardItem,
        securityActions = buildSecurityActionsForPreview(giftCardItem.status),
        statusInfo = GiftCardStatusInfoItem(
            iconResId = R.drawable.alert_icon,
            messageResId = R.string.GIFT_CARD_LOCKED_WARNING_MESSAGE
        ),
        expiredCardItem = null,
        isLockSwitchChecked = true,
        transactionState = GiftCardTransactionState()
    )

    BonvoyTheme {
        GiftCardDetailsUi.BuildUI(state = state, processIntent = {})
    }
}

@MrtPreview
@Composable
private fun Preview_ExpiredCard() {
    val giftCardItem = GiftCardItem(
        cardKey = "gift_card_expired",
        status = GiftCardItemStatus.Expired,
        balance = "$2.00",
        currency = "USD",
        expirationDate = "12/31/2024",
        serialNumber = "1234567896"
    )

    val state = GiftCardDetailsState(
        giftCardItem = giftCardItem,
        securityActions = buildSecurityActionsForPreview(giftCardItem.status),
        statusInfo = null,
        expiredCardItem = GiftCardExpiredCardItem(expirationDate = "12/31/2024"),
        isLockSwitchChecked = false,
        transactionState = GiftCardTransactionState()
    )

    BonvoyTheme {
        GiftCardDetailsUi.BuildUI(state = state, processIntent = {})
    }
}

@MrtPreview
@Composable
private fun Preview_ReportedLostCard() {
    val giftCardItem = GiftCardItem(
        cardKey = "gift_card_reported_lost",
        status = GiftCardItemStatus.ReportedLost,
        balance = "$500.00",
        currency = "USD",
        expirationDate = "12/2026",
        serialNumber = "1234567897"
    )

    val state = GiftCardDetailsState(
        giftCardItem = giftCardItem,
        securityActions = buildSecurityActionsForPreview(giftCardItem.status),
        statusInfo = GiftCardStatusInfoItem(
            iconResId = R.drawable.alert_icon,
            messageResId = R.string.GIFT_CARD_REPORTED_LOST_INFO_MESSAGE
        ),
        expiredCardItem = null,
        isLockSwitchChecked = false,
        transactionState = GiftCardTransactionState(),
        backgroundColor = R.color.content_background
    )

    BonvoyTheme {
        GiftCardDetailsUi.BuildUI(state = state, processIntent = {})
    }
}

@MrtPreview
@Composable
private fun Preview_NoBalanceCard() {
    val giftCardItem = GiftCardItem(
        cardKey = "gift_card_no_balance",
        status = GiftCardItemStatus.NoBalance,
        balance = "$0.00",
        currency = "USD",
        expirationDate = "12/2026",
        serialNumber = "1234567898"
    )

    val state = GiftCardDetailsState(
        giftCardItem = giftCardItem,
        securityActions = buildSecurityActionsForPreview(giftCardItem.status),
        statusInfo = null,
        expiredCardItem = null,
        isLockSwitchChecked = false,
        transactionState = GiftCardTransactionState()
    )

    BonvoyTheme {
        GiftCardDetailsUi.BuildUI(state = state, processIntent = {})
    }
}

@MrtPreview
@Composable
private fun Preview_ExpiringSoonCard() {
    val giftCardItem = GiftCardItem(
        cardKey = "gift_card_expiring_soon",
        status = GiftCardItemStatus.ExpiringSoon,
        balance = "$500.00",
        currency = "USD",
        expirationDate = "01/2026",
        serialNumber = "1234567899"
    )

    val state = GiftCardDetailsState(
        giftCardItem = giftCardItem,
        securityActions = buildSecurityActionsForPreview(giftCardItem.status),
        statusInfo = null,
        expiredCardItem = null,
        isLockSwitchChecked = false,
        transactionState = GiftCardTransactionState()
    )

    BonvoyTheme {
        GiftCardDetailsUi.BuildUI(state = state, processIntent = {})
    }
}

@MrtPreview
@Composable
private fun Preview_UnknownStatusCard() {
    val giftCardItem = GiftCardItem(
        cardKey = "gift_card_unknown",
        status = GiftCardItemStatus.Unknown,
        balance = "$100.00",
        currency = "USD",
        expirationDate = "12/2026",
        serialNumber = "1234567900"
    )

    val state = GiftCardDetailsState(
        giftCardItem = giftCardItem,
        securityActions = buildSecurityActionsForPreview(giftCardItem.status),
        statusInfo = null,
        expiredCardItem = null,
        isLockSwitchChecked = false,
        transactionState = GiftCardTransactionState()
    )

    BonvoyTheme {
        GiftCardDetailsUi.BuildUI(state = state, processIntent = {})
    }
}
