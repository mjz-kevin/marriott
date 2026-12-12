package com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.cobrand

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.constraintlayout.compose.ConstraintLayout
import androidx.constraintlayout.compose.Dimension
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoader
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.core.util.RewardLevelTypes.getCoBrandLoyaltyOfferComposeColor

@Composable
fun CoBrandLoyaltyOfferItemView(
        offer: CoBrandLoyaltyOfferItem,
        onClicked: (String?) -> Unit,
        modifier: Modifier = Modifier
) {
    var headerIsMultiline by remember { mutableStateOf(false) }

    ConstraintLayout(modifier) {
        val (card, image) = createRefs()
        Card(
                Card.Type.TYPE_1, onClick = { onClicked(offer.destinationUrl) },
                modifier = Modifier.constrainAs(card) {
                    linkTo(parent.start, parent.end, bias = 0.65f)
                    top.linkTo(parent.top)
                    bottom.linkTo(parent.bottom)
                    width = Dimension.percent(0.78f)
                    height = Dimension.ratio("10:3")
                }) {
            Row(
                    Modifier
                            .fillMaxWidth()
                            .fillMaxHeight(),
                    verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                        Modifier
                                .weight(1f)
                                .padding(horizontal = BonvoyTheme.generalDimens.space_large)
                                .padding(start = 52.dp),
                        verticalArrangement = Arrangement.Center
                ) {
                    Text(offer.headlineText, Text.Type.SUB_TITLE, Text.Size.MEDIUM, maxLines = 2) {
                        headerIsMultiline = it.lineCount > 1
                    }
                    offer.bodyText?.let {
                        Text(
                                it, Text.Type.BODY, Text.Size.X_SMALL,
                                colorType = Text.ColorType.ALTERNATE,
                                maxLines = if (headerIsMultiline) 1 else Integer.MAX_VALUE,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(top = BonvoyTheme.generalDimens.space_small)
                        )
                    }
                }
                if (offer.loyaltyVisibility) {
                    Box(
                            Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(.02f)
                                    .background(
                                            offer.memberLevel.getCoBrandLoyaltyOfferComposeColor()
                                    )
                    )
                }
            }
        }
        DynamicImage(offer.imageUrl, offer.imageAltTag, Modifier.constrainAs(image) {
            linkTo(parent.start, parent.end, bias = 0.1f)
            top.linkTo(parent.top)
            bottom.linkTo(parent.bottom)
            width = Dimension.value(79.dp)
            height = Dimension.value(50.dp)
        })
    }
}

@Composable
fun CoBrandLoyaltyOfferItemSkeletonView() {
    Card(
            Card.Type.TYPE_1, Modifier
            .fillMaxWidth()
            .padding(
                    top = BonvoyTheme.generalDimens.space_medium,
                    bottom = BonvoyTheme.generalDimens.space_large
            )
            .padding(horizontal = BonvoyTheme.generalDimens.space_xlarge)
    ) {
        Row() {
            SkeletonLoader(
                    Modifier
                            .padding(
                                    horizontal = BonvoyTheme.generalDimens.space_medium,
                                    vertical = BonvoyTheme.generalDimens.space_large
                            )
                            .size(70.dp, 50.dp)
                            .clip(RoundedCornerShape(15.dp))
            )
            Column(
                    Modifier
                            .weight(1f)
                            .align(Alignment.CenterVertically),
                    verticalArrangement = Arrangement.SpaceAround
            ) {
                SkeletonLoader(
                        Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(50))
                )
                SkeletonLoader(
                        Modifier
                                .padding(top = BonvoyTheme.generalDimens.space_medium)
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(RoundedCornerShape(50))

                )
            }
        }
    }
}

@Preview
@Composable
private fun CoBrandLoyaltyOfferItemViewPreview() {
    BonvoyTheme {
        Box(Modifier.width(370.dp)) {
            CoBrandLoyaltyOfferItemView(
                    CoBrandLoyaltyOfferItem(
                            "target",
                            null,
                            "",
                            "",
                            "",
                            "Marriott Bonvoy Credit Cards",
                            "Earn more points & enjoy automatic Silver, Gold, or Platinum Elite status",
                            "",
                            null,
                            null,
                            true,
                            0
                    ) {}, {}
            )
        }
    }
}

@Preview
@Composable
private fun CoBrandLoyaltyOfferItemSkeletonViewPreview() {
    BonvoyTheme {
        CoBrandLoyaltyOfferItemSkeletonView()
    }
}