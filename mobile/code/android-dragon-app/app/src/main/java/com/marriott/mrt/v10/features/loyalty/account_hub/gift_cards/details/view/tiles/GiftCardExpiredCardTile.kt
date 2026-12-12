package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.view.tiles

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.details.model.GiftCardExpiredCardItem

@Composable
fun GiftCardExpiredCardTile(expiredCard: GiftCardExpiredCardItem) {
    val textColor = colors.errorText

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(color = colors.contentBackground)
            .padding(
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge,
                top = generalDimens.space_large
            )
            .background(
                color = colors.baseBackground,
                shape = RoundedCornerShape(generalDimens.space_large)
            )
            .padding(generalDimens.space_large)
    ) {
        Text(
            text = stringResource(R.string.GIFT_CARD_LOCKED_WARNING_EXPIRED_INFO),
            type = Text.Type.BODY,
            textSize = Text.Size.MEDIUM,
            colorType = Text.ColorType.CUSTOM(textColor),
            modifier = Modifier.align(Alignment.CenterStart)
        )
        Text(
            text = expiredCard.expirationDate,
            type = Text.Type.BODY,
            textSize = Text.Size.MEDIUM,
            colorType = Text.ColorType.CUSTOM(textColor),
            modifier = Modifier.align(Alignment.CenterEnd)
        )
    }
}

@MrtPreview
@Composable
private fun GiftCardExpiredCardTilePreview() {
    BonvoyTheme {
        GiftCardExpiredCardTile(
            expiredCard = GiftCardExpiredCardItem(expirationDate = "12/31/2025")
        )
    }
}
