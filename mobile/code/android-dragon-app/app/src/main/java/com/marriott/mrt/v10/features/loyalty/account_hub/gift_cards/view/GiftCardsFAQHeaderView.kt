package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import android.content.res.Resources
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsFAQHeader
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model.GiftCardsIntent

/**
 * A generic header tile composable for the Gift Cards FAQ section.
 * Renders a label text with an optional trailing icon in a clickable row.
 *
 * @param item The [GiftCardsFAQHeader] data class containing label, margins, icon, and click action.
 * @param modifier Optional [Modifier] applied to the root layout.
 */
@Composable
internal fun GiftCardsFAQHeaderView(
    item: GiftCardsFAQHeader,
    modifier: Modifier = Modifier,
    processIntent: (GiftCardsIntent) -> Unit
) {
    val isEmptyFAQ by remember(item.endIconResId) { derivedStateOf { item.endIconResId != 0 } }

    Row(
        modifier = modifier
            .background(color = colors.contentBackground)
            .fillMaxWidth()
            .clickable {
                if (isEmptyFAQ) {
                    processIntent(GiftCardsIntent.OnFAQHeaderClick)
                }
            }
            .padding(horizontal = generalDimens.space_xlarge),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = item.label,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.LARGE,
            modifier = Modifier
                .weight(1f)
                .padding(vertical = generalDimens.space_demi_xlarge)
        )

        if (item.endIconResId != Resources.ID_NULL) {
            Icon(
                painter = painterResource(item.endIconResId),
                contentDescription = null,
                modifier = Modifier
                    .size(24.dp),
                tint = colors.iconDefault,
            )
        }
    }
}

@MrtPreview
@Composable
private fun GiftCardsFAQHeaderViewPreview() {
    BonvoyTheme {
        GiftCardsFAQHeaderView(
            item = GiftCardsFAQHeader(
                label = "常见问题",
                endIconResId = R.drawable.ic_arrow_right_10
            ),
            processIntent = {}
        )
    }
}
