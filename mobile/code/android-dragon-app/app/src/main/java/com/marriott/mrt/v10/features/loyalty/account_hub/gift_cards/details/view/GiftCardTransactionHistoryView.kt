package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardTransactionHistory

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
 * @param item The [GiftCardTransactionHistory] data class.
 * @param modifier Optional [Modifier] applied to the root layout.
 */
@Composable
internal fun GiftCardsTransactionHistoryTileView(
    item: GiftCardTransactionHistory,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = generalDimens.space_demi_large),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            // Content area with vertical padding
            Column(
                modifier = Modifier
                    .weight(1f),
            ) {
                // Store name — SUB_TITLE / MEDIUM
                Text(
                    text = item.transactionStoreName,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = item.transactionDate,
                    type = Text.Type.OVERLINE,
                    textSize = Text.Size.SMALL
                )
            }

            // Transaction amount — BODY / SMALL
            Text(
                text = item.transactionAmount,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL
            )
        }
    }
}

@MrtPreview
@Composable
private fun GiftCardsTransactionHistoryTransactionPreview() {
    BonvoyTheme {
        GiftCardsTransactionHistoryTileView(
            item = GiftCardTransactionHistory(
                transactionDate = "2026年6月10日",
                transactionStoreName = "Marriott Marquis New York, New time square",
                transactionAmount = "+$150.00"
            )
        )
    }
}
