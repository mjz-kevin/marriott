package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.paint
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import com.marriott.mrt.bonvoy_components.extension.clickableIfNotNull
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.view.CARD_RATIO

@Composable
fun StackGiftCardView(
    item: GiftCardItem,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    val bgShape = RoundedCornerShape(size = generalDimens.border_radius_card_default)

    Box(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(ratio = CARD_RATIO)
            .clip(bgShape)
            .paint(
                painter = item.status.giftCardBackgroundPainter(),
                contentScale = ContentScale.Crop,
                alignment = Alignment.Center,
            )
            .border(
                width = generalDimens.border_width_thin,
                color = if (BonvoyTheme.darkTheme) {
                    Color.Black.copy(alpha = 0.1f)
                } else {
                    Color.White.copy(alpha = 0.2f)
                },
                shape = bgShape,
            )
            .clickableIfNotNull(onClick = onClick)
            .padding(generalDimens.space_large),
    ) {
        CardTop(
            item = item,
            showStatusTag = true,
            isHorizontalBalance = true,
        )

        CardBottomEnd(
            modifier = Modifier.align(Alignment.BottomEnd),
            item = item,
        )
    }
}
