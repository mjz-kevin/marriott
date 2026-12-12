package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun PastPromotionTileItemView(
        tile: PastPromotionItem, onPastPromotionClicked: (String) -> Unit, modifier: Modifier = Modifier
) {
    var parentHeight by remember { mutableIntStateOf(0) }
    var parentPosition by remember { mutableIntStateOf(0) }
    Column(
            modifier
                    .fillMaxSize()
                    .padding(horizontal = generalDimens.space_xlarge)) {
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
                onClick = { onPastPromotionClicked(tile.promotionId) }
        ) {
            Column(
                    Modifier
                            .padding(generalDimens.space_demi_xlarge)
                            .fillMaxWidth()
            ) {
                tile.promotionHeader?.let {
                    Text(
                            text = tile.promotionHeader, type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.LARGE
                    )
                }
                Text(
                        text = tile.promotionBody, type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        modifier = Modifier.padding(top = generalDimens.space_medium)
                )
            }
        }
    }
}

@MrtPreview
@Composable
fun PastPromotionTileItemViewPreview() {
    BonvoyTheme {
        Column(Modifier.padding(20.dp)) {
            PastPromotionTileItemView(
                    tile = PastPromotionItem(
                            promotionId = "123",
                            promotionImageUrl = "",
                            promotionHeader = "Unlock More: Get 2,000 bonus points, then get even more.",
                            promotionBody = "2,000 Points Earned"
                    ), {}
            )
        }
    }
}