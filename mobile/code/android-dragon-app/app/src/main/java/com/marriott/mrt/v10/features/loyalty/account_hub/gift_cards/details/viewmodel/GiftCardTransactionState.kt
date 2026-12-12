package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel

import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardTransactionHistory
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsApiError

/**
 * Represents Gift Cards Transaction History
 *
 * @property isTransactionSectionVisible whether the transaction history section (header + list area) is visible
 * @property isTransactionListVisible whether the transaction list items are visible; the header remains visible when the section is shown
 * @property transactionList transaction list data
 * @property endOfTransactionsMessage text indicating end of transactions
 * @property buttonLabel string resource id for applicable scenarios (View More/Retry)
 * @property apiError error for fetching transactions have error
 */
data class GiftCardTransactionState(
    val isTransactionSectionVisible: Boolean = true,
    val isTransactionListVisible: Boolean = true,
    val transactionList: List<GiftCardTransactionHistory> = emptyList(),
    val endOfTransactionsMessage: String? = null,
    val buttonLabel: String? = null,
    val apiError: GiftCardsApiError? = null,
    val isLoading: Boolean = false
)
