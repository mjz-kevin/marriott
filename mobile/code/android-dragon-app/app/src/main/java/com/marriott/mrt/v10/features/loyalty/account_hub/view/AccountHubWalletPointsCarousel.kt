package com.marriott.mrt.v10.features.loyalty.account_hub.view

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.core.util.RewardLevelTypes.RewardsLevels
import com.marriott.mrt.v10.core.util.RewardLevelTypes.findRewardLevelComposeColor

@Composable
internal fun PointsLinkCardsLazyRow(
    modifier: Modifier,
    rewardsLevel: RewardsLevels,
    processIntent: (AccountHubWalletViewIntent) -> Unit,
) {
    val items = remember(::pointsLinkCardsList)

    LazyRow(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = generalDimens.space_xlarge),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_large),
    ) {
        items(
            items = items,
            key = PointsLinkCardItem::type,
        ) { item ->
            PointsLinkCard(
                cardItem = item,
                iconTint = rewardsLevel.findRewardLevelComposeColor(),
                processIntent = processIntent,
            )
        }
    }
}

private fun pointsLinkCardsList() =
    listOf(
        PointsLinkCardItem(
            type = PointsLinkCardItemType.REDEEM,
            titleRes = R.string.ACCOUNT_POINTS_CENTRAL_REDEEM_POINTS,
            subTitleRes = R.string.REDEEM_POINTS_SUBTITLE,
            iconRes = R.drawable.ic_gift_10,
        ),
        PointsLinkCardItem(
            type = PointsLinkCardItemType.EARN,
            titleRes = R.string.ACCOUNT_POINTS_CENTRAL_EARN_POINTS,
            subTitleRes = R.string.EARN_POINTS_SUBTITLE,
            iconRes = R.drawable.ic_earn_points_tile_icon,
        ),
        PointsLinkCardItem(
            type = PointsLinkCardItemType.BUY,
            titleRes = R.string.EARN_REDEEM_BUY_POINTS_TITLE,
            subTitleRes = R.string.BUY_POINTS_SUBTITLE,
            iconRes = R.drawable.ic_buy_gift_points_10,
        ),
        PointsLinkCardItem(
            type = PointsLinkCardItemType.GIFT,
            titleRes = R.string.EARN_REDEEM_GIFT_POINTS_TITLE,
            subTitleRes = R.string.GIFT_POINTS_SUBTITLE,
            iconRes = R.drawable.ic_gift_points_10,
        )
    )

private data class PointsLinkCardItem(
    val type: PointsLinkCardItemType,
    @param:StringRes val titleRes: Int,
    @param:StringRes val subTitleRes: Int,
    @param:DrawableRes val iconRes: Int,
)

enum class PointsLinkCardItemType {
    REDEEM, EARN, BUY, GIFT,
}

@Composable
private fun PointsLinkCard(
    cardItem: PointsLinkCardItem,
    iconTint: Color,
    processIntent: (AccountHubWalletViewIntent) -> Unit,
) {
    Card(
        modifier = Modifier.width(151.dp),
        type = Card.Type.TYPE_2,
        customShape = RoundedCornerShape(generalDimens.border_radius_m),
        onClick = {
            processIntent(AccountHubWalletViewIntent.OnPointsCarouselItemClicked(cardItem.type))
        }
    ) {
        Box {
            Icon(
                modifier = Modifier
                    .padding(all = generalDimens.space_demi_large)
                    .size(40.dp)
                    .align(Alignment.TopEnd),
                painter = painterResource(id = cardItem.iconRes),
                contentDescription = null,
                tint = iconTint.copy(alpha = 0.5f),
            )

            Column(
                modifier = Modifier
                    .padding(top = 36.dp)
                    .fillMaxWidth()
                    .padding(all = generalDimens.space_demi_large),
                verticalArrangement = Arrangement.spacedBy(generalDimens.space_small),
            ) {
                Text(
                    text = stringResource(cardItem.titleRes),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.SMALL,
                )

                Text(
                    text = stringResource(cardItem.subTitleRes),
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun PointsLinkCardsLazyRowPreview() {
    BonvoyTheme {
        Column(modifier = Modifier.fillMaxSize()) {
            RewardsLevels.entries.forEach { level ->
                PointsLinkCardsLazyRow(
                    modifier = Modifier.fillMaxWidth(),
                    rewardsLevel = level,
                    processIntent = {},
                )
            }
        }
    }
}
