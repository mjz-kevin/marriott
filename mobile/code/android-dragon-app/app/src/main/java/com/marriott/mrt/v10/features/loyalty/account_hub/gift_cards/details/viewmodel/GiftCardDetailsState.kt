package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel

import androidx.annotation.ColorRes
import com.marriott.mrt.R
import com.marriott.mrt.v10.core.persistence.models.gift_cards.GiftCardTransactionModel
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardExpiredCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardRedemptionStatusInfoItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardSecurityActionItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardStatusInfoItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem

/**
 * @property transactions already fetched transactions
 * @property transactionHistoryOffset offset to support transaction history pagination
 * @property backgroundColor Background color of the page, which depends on the card status.
 */
data class GiftCardDetailsState(
    val giftCardItem: GiftCardItem? = null,
    val transactionState: GiftCardTransactionState = GiftCardTransactionState(),
    val transactions: List<GiftCardTransactionModel> = emptyList(),
    val transactionHistoryOffset: Int = 0,
    val skipTransactionRefresh: Boolean = false,
    val isLockSwitchChecked: Boolean = false,
    val securityActions: List<GiftCardSecurityActionItem> = emptyList(),
    val statusInfo: GiftCardStatusInfoItem? = null,
    val expiredCardItem: GiftCardExpiredCardItem? = null,
    val redemptionStatusInfoItem: GiftCardRedemptionStatusInfoItem? = null,
    @ColorRes val backgroundColor: Int = R.color.base_background,
    val showLockCardDialog: Boolean = false,
    val showReportLostDialog: Boolean = false,
    val showRemoveCardDialog: Boolean = false
)
