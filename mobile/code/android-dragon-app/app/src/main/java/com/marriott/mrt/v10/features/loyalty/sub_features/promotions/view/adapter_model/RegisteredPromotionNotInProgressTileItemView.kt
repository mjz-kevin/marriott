package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun RegisteredPromotionNotInProgressTileItemView(
        tile: RegisteredPromotionNotInProgressItem,
        onPromotionNotInProgressButtonDetailCLicked: (String) -> Unit,
        modifier: Modifier = Modifier.padding(horizontal = generalDimens.space_xlarge)
) {
    var parentHeight by remember { mutableIntStateOf(0) }
    var parentPosition by remember { mutableIntStateOf(0) }
    Column(modifier.fillMaxSize()) {
        Card(
                type = Card.Type.TYPE_1,
                modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { layoutCoordinates ->
                            // Calculate the position of the Box
                            val globalPosition = layoutCoordinates.localToRoot(Offset.Zero)
                            val size = layoutCoordinates.size
                            parentHeight = size.height
                            parentPosition = globalPosition.y.toInt()
                        },
                onClick = {
                    onPromotionNotInProgressButtonDetailCLicked(tile.promotionId)
                }
        ) {
            Column(
                    Modifier
                            .padding(generalDimens.space_demi_xlarge)
                            .fillMaxWidth()
            ) {
                tile.promotionHeader?.let {
                    Text(
                            text = tile.promotionHeader, type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.LARGE,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                    .heightIn(min = 60.dp)
                    )
                }
                tile.endDate?.let {
                    Text(
                            text = tile.endDate, type = Text.Type.BODY, textSize = Text.Size.SMALL,
                            modifier = Modifier
                                    .padding(top = generalDimens.space_medium)
                    )
                }
                if (!tile.isTasteOfGoldPromotion && tile.promotionPointsEarnedTitle != null) {
                    Text(
                            text = stringResource(tile.promotionPointsEarnedTitle),
                            type = Text.Type.OVERLINE,
                            textSize = Text.Size.LARGE,
                            modifier = Modifier.padding(top = generalDimens.space_large)
                    )
                    tile.promotionPointsEarned?.let {
                        Text(
                                text = tile.promotionPointsEarned,
                                type = Text.Type.NUMERIC,
                                textSize = Text.Size.SMALL,
                                modifier = Modifier.padding(top = generalDimens.space_small)
                        )
                    }
                }
                if (!tile.isTasteOfGoldPromotion) {
                    Text(
                            text = stringResource(id = R.string.PROMOTIONS_ELITE_NIGHTS_CREDIT),
                            type = Text.Type.OVERLINE,
                            textSize = Text.Size.LARGE,
                            modifier = Modifier.padding(
                                    top = generalDimens.space_large
                            )
                    )
                    Text(
                            text = tile.hurdleAchievedString,
                            type = Text.Type.NUMERIC,
                            textSize = Text.Size.SMALL,
                            modifier = Modifier.padding(top = generalDimens.space_small)
                    )
                }
            }
        }
    }
}

@MrtPreview
@Composable
fun RegisteredPromotionNotInProgressTileItemViewPreview() {
    BonvoyTheme {
        Column(Modifier.padding(20.dp)) {
            RegisteredPromotionNotInProgressTileItemView(
                    tile = RegisteredPromotionNotInProgressItem(
                            promotionId = "123",
                            promotionImageUrl = "",
                            promotionHeader = "Unlock More: Get 2,000 bonus points, then get even more.",
                            promotionPointsEarned = "4000",
                            endDate = "Earn until 12/31/19",
                            hurdleAchievedString = "4000",
                            isTasteOfGoldPromotion = false,
                            promotionPointsEarnedTitle = R.string.BONUS_POINTS_EARNED,
                            isGlobalPromotion = true,
                            isLastItem = false
                    ), {}
            )
        }
    }
}