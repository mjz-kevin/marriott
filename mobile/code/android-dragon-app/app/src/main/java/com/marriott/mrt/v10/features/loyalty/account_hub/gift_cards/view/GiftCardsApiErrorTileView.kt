package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsApiError

/**
 * An error state composable for the Gift Cards Transaction History section.
 *
 * Displays a centered error message with a retry button. Shown when the transaction
 * history API call fails, giving the user the option to retry fetching their data.
 *
 * Migrated from: loyalty_list_item_gift_card_transaction_history_error_tile_10.xml
 *
 * @param item The [GiftCardsApiError] data class containing string resources and retry callback.
 * @param modifier Optional [Modifier] applied to the root layout.
 */
@Composable
internal fun GiftCardsApiErrorTileView(
    item: GiftCardsApiError,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_large),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        // Primary error message — "We're having trouble getting this information."
        Text(
            text = item.errorMessage,
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            colorType = Text.ColorType.ALTERNATE,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth(),
        )

        // Retry button — "Retry"
        Spacer(modifier = Modifier.height(generalDimens.space_large))
        SecondaryButton(
            label = item.buttonLabel,
            type = SecondaryButton.Type.SMALL,
            action = onRetry,
        )
    }
}

@MrtPreview
@Composable
private fun GiftCardsApiErrorTileViewPreview() {
    BonvoyTheme {
        GiftCardsApiErrorTileView(
            item = GiftCardsApiError(
                errorMessage = "我们获取此信息时遇到问题。请再试一次",
                buttonLabel = "重试",
            ),
            onRetry = {}
        )
    }
}
