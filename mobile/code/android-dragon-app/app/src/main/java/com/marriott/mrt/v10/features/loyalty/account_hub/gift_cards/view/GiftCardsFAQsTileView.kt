package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsFAQsTileItem
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model.GiftCardsIntent

/**
 * A clickable FAQ tile composable with expand/collapse behavior for the Gift Cards FAQ section.
 *
 * Renders a question row with a plus/minus toggle icon. Tapping the row reveals or hides the
 * answer text with an animation, and optionally shows a bottom divider.
 *
 * Migrated from: loyalty_list_item_gift_card_faq_tile_10.xml
 *
 * @param item The [GiftCardsFAQsTileItem] data class containing question, answer, divider visibility, and click action.
 * @param modifier Optional [Modifier] applied to the root layout.
 */
@Composable
internal fun GiftCardsFAQsTileView(
    item: GiftCardsFAQsTileItem,
    modifier: Modifier = Modifier,
    processIntent: (GiftCardsIntent) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(color = colors.contentBackground)
            .padding(horizontal = generalDimens.space_xlarge),
    ) {
        // Question row — clickable to expand/collapse
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable {
                    expanded = !expanded
                    if (expanded) {
                        processIntent(GiftCardsIntent.OnFAQTileClick(item.question))
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = item.question,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                modifier = Modifier.weight(1f),
            )
            val endIconId = if (expanded) R.drawable.ic_button_minus_10 else R.drawable.ic_button_plus_10
            Icon(
                painter = painterResource(endIconId),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
                tint = colors.iconDefault,
            )
        }

        // Answer text — animated expand/collapse
        AnimatedVisibility(
            visible = expanded,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            Text(
                text = item.answer,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = generalDimens.space_demi_large)
                    .focusable(true),
            )
        }

        // Bottom divider — only shown if showDivider is true
        if (item.showDivider) {
            Spacer(modifier = Modifier.height(generalDimens.space_large))
            HorizontalDivider(
                modifier = Modifier.fillMaxWidth(),
                thickness = generalDimens.border_width_thin,
                color = colors.divider,
            )
            Spacer(modifier = Modifier.height(generalDimens.space_large))
        }
    }
}

@MrtPreview
@Composable
private fun GiftCardsFAQsTileCollapsedPreview() {
    BonvoyTheme {
        GiftCardsFAQsTileView(
            item = GiftCardsFAQsTileItem(
                question = "When can I use my Marriott GiftCard / eGiftCard?",
                answer = "Gift cards can be redeemed while on property at any participating Marriott hotels. To redeem your gift card, present the card details to a hotel associate.",
                showDivider = true,
            ),
            processIntent = {}
        )
    }
}
