package com.marriott.mrt.v10.features.loyalty.account_hub.wallet.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.LoyaltyGradient
import com.marriott.mrt.bonvoy_components.composables.LoyaltyGradientRatio
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.blendMode
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.util.RewardLevelTypes
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColor
import com.marriott.mrt.v10.core.util.RewardLevelTypes.levelName
import com.marriott.mrt.v10.core.util.toLoyaltyTier
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletDetailIntent
import com.marriott.mrt.v10.features.loyalty.account_hub.wallet.model.WalletMemberCardItem
import java.text.NumberFormat
import java.util.Locale

internal const val CARD_RATIO = 338 / 212f

// Figma card 338×212; connector at top=80, end=95, size=260×110
private const val TITANIUM_AMBASSADOR_BG_PADDING_TOP_RATIO = 0.38f
private const val TITANIUM_AMBASSADOR_BG_PADDING_END_RATIO = 0.28f
private const val TITANIUM_AMBASSADOR_BG_WIDTH_RATIO = 0.77f
private const val TITANIUM_AMBASSADOR_BG_HEIGHT_RATIO = 0.52f

@Composable
internal fun WalletMemberCardView(
    item: WalletMemberCardItem,
    processIntent: (WalletDetailIntent) -> Unit,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(generalDimens.space_large),
    ) {
        Card(
            type = Card.Type.TYPE_2,
            onClick = {
                processIntent(WalletDetailIntent.OnMemberCardClick)
            },
        ) {
            WalletMemberCard(item = item)
        }

        Card(
            type = Card.Type.TYPE_2,
            onClick = {
                processIntent(WalletDetailIntent.OnShowQrCodeClick)
            }
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(all = generalDimens.space_large),
                horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_qr_code),
                    contentDescription = null,
                    tint = item.level.findRewardLevelComposeColor(),
                )

                Text(
                    text = stringResource(R.string.SHOW_MEMBER_QR_CODE),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                )
            }
        }
    }
}

@Composable
private fun WalletMemberCard(
    item: WalletMemberCardItem,
) {
    LoyaltyGradient(
        tier = remember(item.level) { item.level.toLoyaltyTier() },
        ratio = LoyaltyGradientRatio.RATIO_1_1,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(CARD_RATIO),
    ) {
        BoxWithConstraints(modifier = Modifier.matchParentSize()) {
            if (
                item.level == RewardLevelTypes.RewardsLevels.TITANIUM ||
                item.level == RewardLevelTypes.RewardsLevels.AMBASSADOR
            ) {
                Image(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(
                            top = this.maxHeight * TITANIUM_AMBASSADOR_BG_PADDING_TOP_RATIO,
                            end = this.maxWidth * TITANIUM_AMBASSADOR_BG_PADDING_END_RATIO,
                        )
                        .size(
                            width = this.maxWidth * TITANIUM_AMBASSADOR_BG_WIDTH_RATIO,
                            height = this.maxHeight * TITANIUM_AMBASSADOR_BG_HEIGHT_RATIO,
                        )
                        .blendMode(BlendMode.Overlay),
                    painter = painterResource(R.drawable.bg_wallet_member_card_titanium_ambassador),
                    contentDescription = null
                )
            }

            Column(
                modifier = Modifier
                    .matchParentSize()
                    .padding(generalDimens.space_demi_xlarge),
            ) {
                val translucentWhite = remember { Color.White.copy(alpha = 0.75f) }

                Image(
                    modifier = Modifier.blendMode(BlendMode.Overlay),
                    painter = painterResource(R.drawable.marriott_bonvoy_brand_logo_member_card_temp),
                    contentDescription = null,
                )

                Row(
                    modifier = Modifier
                        .padding(top = generalDimens.space_demi_large)
                        .fillMaxWidth()
                        .weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
                ) {
                    val numberFormat = remember { NumberFormat.getInstance(Locale.getDefault()) }
                    val formattedPoints = remember(key1 = item.points) {
                        numberFormat.format(item.points)
                    }

                    Text(
                        modifier = Modifier.alignByBaseline(),
                        text = formattedPoints,
                        type = Text.Type.NUMERIC,
                        textSize = Text.Size.SMALL,
                        colorType = Text.ColorType.CUSTOM(Color.White),
                    )

                    Text(
                        modifier = Modifier.alignByBaseline(),
                        text = R.string.REWARDS_POINTS,
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.CUSTOM(translucentWhite),
                    )
                }

                Text(
                    text = item.cardNumber,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.MEDIUM,
                    colorType = Text.ColorType.CUSTOM(Color.White),
                )

                Row(
                    modifier = Modifier
                        .padding(top = 2.dp)
                        .fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Text(
                        modifier = Modifier.alignByBaseline(),
                        text = item.userName,
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.CUSTOM(translucentWhite),
                    )

                    Text(
                        modifier = Modifier.alignByBaseline(),
                        text = item.level.levelName,
                        type = Text.Type.LABEL,
                        textSize = Text.Size.X_SMALL,
                        colorType = Text.ColorType.CUSTOM(translucentWhite),
                    )
                }
            }
        }
    }
}

@MrtPreview
@Composable
private fun WalletMemberCardPreView() {
    BonvoyTheme {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 24.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(24.dp),
        ) {
            RewardLevelTypes.RewardsLevels.entries.reversed().forEach {
                WalletMemberCardView(
                    item = mockWalletMemberCardItem.copy(
                        level = it
                    ),
                    processIntent = {},
                )
            }
        }
    }
}

internal val mockWalletMemberCardItem
    get() = WalletMemberCardItem(
        cardNumber = "526832100",
        points = 98762800,
        userName = "FirstName LastName",
        level = RewardLevelTypes.RewardsLevels.GOLD,
    )
