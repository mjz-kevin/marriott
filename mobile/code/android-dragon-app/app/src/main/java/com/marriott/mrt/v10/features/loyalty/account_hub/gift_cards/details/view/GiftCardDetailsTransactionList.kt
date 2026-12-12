package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.colorResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardTransactionHistory
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardDetailsIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.viewmodel.GiftCardTransactionState
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsApiError
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view.GiftCardsApiErrorTileView

private const val TRANSACTION_HEADER_HEIGHT = 60

/**
 * A multimode transaction history tile composable for the Gift Cards details page.
 *
 * Supports three display modes depending on which fields are populated:
 * 1. **Transaction row** — shows date, store name, and transaction amount.
 * 2. **End message** — shows a centered "end of transactions" message.
 * 3. **Action button** — shows a centered "View More" or "Retry" button.
 *
 * Migrated from: loyalty_list_item_gift_card_transaction_history_tile_10.xml
 *
 * @param state The [GiftCardTransactionState] data class.
 */
internal fun LazyListScope.giftCardDetailsTransactionList(
    state: GiftCardTransactionState,
    processIntent: (GiftCardDetailsIntent) -> Unit
) {
    // show skeleton
    if (state.isLoading) {
        item(contentType = "transaction_loading") {
            GiftCardDetailsTransactionSkeleton()
        }
        return
    }

    // hide transaction section
    if (!state.isTransactionSectionVisible) {
        return
    }

    val isShowEndMessage = state.endOfTransactionsMessage.isNullOrEmpty().not()
    val isShowViewMore = state.buttonLabel.isNullOrEmpty().not() && state.transactionList.isNotEmpty()
    val isShowRetry = state.apiError != null && state.transactionList.isEmpty()

    item(contentType = "transaction_header") {
        TransactionHeader(state, processIntent)
    }

    when {
        isShowRetry -> {
            item(contentType = "retry_view") {
                RetryView(state, processIntent)
            }
        }

        state.isTransactionListVisible -> {
            giftCardDetailsTransactionItems(
                state = state,
                isShowViewMore = isShowViewMore,
                isShowEndMessage = isShowEndMessage,
                processIntent = processIntent,
            )
        }
    }
}

private fun LazyListScope.giftCardDetailsTransactionItems(
    state: GiftCardTransactionState,
    isShowViewMore: Boolean,
    isShowEndMessage: Boolean,
    processIntent: (GiftCardDetailsIntent) -> Unit,
) {
    itemsIndexed(
        items = state.transactionList
    ) { index, item ->
        GiftCardsTransactionHistoryTileView(
            item = item,
            modifier = Modifier.padding(horizontal = generalDimens.space_xlarge)
        )
        if (index != state.transactionList.lastIndex) {
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = generalDimens.border_width_thin,
                color = colors.divider,
            )
        }
    }

    if (isShowViewMore) {
        item(contentType = "view_more") {
            ViewMore(state, processIntent)
        }
    }

    if (isShowEndMessage) {
        item(contentType = "end_message") {
            Text(
                text = state.endOfTransactionsMessage.orEmpty(),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                colorType = Text.ColorType.ALTERNATE,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = generalDimens.space_large,
                        bottom = generalDimens.space_demi_xlarge
                    ),
            )
        }
    }
}

@Composable
private fun TransactionHeader(
    state: GiftCardTransactionState,
    processIntent: (GiftCardDetailsIntent) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(TRANSACTION_HEADER_HEIGHT.dp)
            .padding(horizontal = generalDimens.space_xlarge),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = stringResource(R.string.DIGITAL_WALLET_GIFT_CARD_TRANSACTION_HISTORY_TITLE),
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.MEDIUM,
            colorType = Text.ColorType.ALTERNATE
        )

        val visibilityResId = if (state.isTransactionListVisible) {
            R.drawable.ic_visibility_off
        } else {
            R.drawable.ic_visibility_on
        }
        IconButton(
            onClick = {
                processIntent(GiftCardDetailsIntent.OnToggleTransactionList(!state.isTransactionListVisible))
            },
        ) {
            Icon(
                painter = painterResource(visibilityResId),
                contentDescription = null,
                tint = colorResource(R.color.neutral_40),
            )
        }
    }
}

@Composable
private fun RetryView(
    state: GiftCardTransactionState,
    processIntent: (GiftCardDetailsIntent) -> Unit
) {
    GiftCardsApiErrorTileView(
        item = GiftCardsApiError(
            errorMessage = state.apiError?.errorMessage.orEmpty(),
            buttonLabel = state.apiError?.buttonLabel.orEmpty(),
        ),
        onRetry = {
            processIntent(GiftCardDetailsIntent.OnRetryTransactionHistoryClick)
        }
    )
}

@Composable
private fun ViewMore(
    state: GiftCardTransactionState,
    processIntent: (GiftCardDetailsIntent) -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                top = generalDimens.space_large,
                bottom = generalDimens.space_demi_xlarge
            ),
        contentAlignment = Alignment.Center
    ) {
        SecondaryButton(
            label = state.buttonLabel,
            type = SecondaryButton.Type.SMALL,
            action = {
                processIntent(GiftCardDetailsIntent.OnViewMoreTransactionHistoryClick)
            }
        )
    }
}

@MrtPreview
@Composable
private fun GiftCardDetailsTransactionListPreview() {
    BonvoyTheme {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            giftCardDetailsTransactionList(
                state = GiftCardTransactionState(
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
                        ),
                        GiftCardTransactionHistory(
                            transactionDate = "MARCH 31, 2026",
                            transactionStoreName = "JW Marriott",
                            transactionAmount = "+$150.00"
                        )
                    ),
                    endOfTransactionsMessage = "",
                    buttonLabel = "查看更多"
                ),
                processIntent = {}
            )
        }

    }
}

@MrtPreview
@Composable
private fun GiftCardDetailsTransactionListEndMessagePreview() {
    BonvoyTheme {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            giftCardDetailsTransactionList(
                state = GiftCardTransactionState(
                    transactionList = listOf(
                        GiftCardTransactionHistory(
                            transactionDate = "MARCH 31, 2026",
                            transactionStoreName = "Marriott Marquis New York",
                            transactionAmount = "+$150.00"
                        ),
                    ),
                    endOfTransactionsMessage = "以上是全部交易记录。没有更多记录可加载。",
                    buttonLabel = ""
                ),
                processIntent = {}
            )
        }
    }
}

@MrtPreview
@Composable
private fun GiftCardDetailsTransactionListRetryPreview() {
    BonvoyTheme {
        LazyColumn(modifier = Modifier.fillMaxSize()) {
            giftCardDetailsTransactionList(
                state = GiftCardTransactionState(
                    transactionList = emptyList(),
                    apiError = GiftCardsApiError(
                        errorMessage = "我们获取此信息时遇到问题，请再试一次",
                        buttonLabel = "重试"
                    )
                ),
                processIntent = {}
            )
        }
    }
}
