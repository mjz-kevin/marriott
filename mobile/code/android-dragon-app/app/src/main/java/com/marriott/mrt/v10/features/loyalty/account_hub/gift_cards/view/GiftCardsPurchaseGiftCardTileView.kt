package com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.model.GiftCardsPurchaseGiftCard
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view_model.GiftCardsIntent

internal const val PURCHASE_GIFT_CARD_HEIGHT = 109
internal const val PURCHASE_GIFT_CARD_IMAGE_RATIO = 0.34f

/**
 * A horizontal standard card tile composable for the Gift Cards purchase section.
 * Renders a property-style card with an image, offer badge, wishlist heart, title, and subtitle.
 *
 * Migrated from: list_item_horizontal_standard_card_item_tile_10.xml
 *
 * @param item The [GiftCardsPurchaseGiftCard] data class containing card data and callbacks.
 * @param modifier Optional [Modifier] applied to the root layout.
 */
@Composable
internal fun GiftCardsPurchaseGiftCardTileView(
    item: GiftCardsPurchaseGiftCard,
    modifier: Modifier = Modifier,
    processIntent: (GiftCardsIntent) -> Unit
) {
    Card(
        type = Card.Type.TYPE_1,
        onClick = { processIntent(GiftCardsIntent.OnPurchaseGiftCardClick) },
        modifier = modifier
            .background(color = colors.contentBackground)
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_xlarge)
            .padding(top = generalDimens.space_large, bottom = generalDimens.space_demi_xlarge)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(PURCHASE_GIFT_CARD_HEIGHT.dp),
        ) {
            Image(
                painter = painterResource(R.drawable.ic_purchase_gift_card),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
                modifier = Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(PURCHASE_GIFT_CARD_IMAGE_RATIO),
            )

            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(
                        horizontal = generalDimens.space_large,
                    ),
                verticalArrangement = Arrangement.Center,
            ) {
                if (item.title != null) {
                    Text(
                        text = item.title,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.MEDIUM,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                if (item.subTitle != null) {
                    Spacer(modifier = Modifier.height(generalDimens.space_small))
                    Text(
                        text = item.subTitle,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.ALTERNATE,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun GiftCardsPurchaseGiftCardTileViewPreview() {
    BonvoyTheme {
        GiftCardsPurchaseGiftCardTileView(
            item = GiftCardsPurchaseGiftCard(
                title = "购买万豪礼品卡",
                subTitle = "使用礼品卡以享受酒店住宿、美食体验。购买需前往海外第三方网站并注册账号。",
            ),
            processIntent = {}
        )
    }
}
