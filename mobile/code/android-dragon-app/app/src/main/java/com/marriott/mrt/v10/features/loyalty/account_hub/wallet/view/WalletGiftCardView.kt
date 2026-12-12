package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColor
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view.GiftCardView
import com.marriott.mrt.v10.features.loyalty.account_hub.gift_cards.view.mockGiftCardItem
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletDetailIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletGiftCardItem

@Composable
internal fun WalletGiftCardView(
    item: WalletGiftCardItem,
    processIntent: (WalletDetailIntent) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_large),
    ) {
        GiftCardView(
            item = item.giftCard,
            onClick = {
                processIntent(WalletDetailIntent.OnNavigateToGiftCardDetails(item))
            }
        )

        Card(
            type = Card.Type.TYPE_2,
            onClick = {
                processIntent(WalletDetailIntent.OnRedemptionGiftCardClick(item))
            },
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = generalDimens.space_large),
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_gift_card),
                    contentDescription = null,
                    tint = item.level.findRewardLevelComposeColor(),
                )

                Text(
                    text = stringResource(R.string.USE_GIFT_CARD),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun WalletGiftCardPreView() {
    BonvoyTheme {
        WalletGiftCardView(
            item = mockWalletGiftCardItem,
            processIntent = {},
        )
    }
}

internal val mockWalletGiftCardItem
    get() = WalletGiftCardItem(
        giftCard = mockGiftCardItem,
        level = RewardLevelTypes.RewardsLevels.GOLD,
    )
