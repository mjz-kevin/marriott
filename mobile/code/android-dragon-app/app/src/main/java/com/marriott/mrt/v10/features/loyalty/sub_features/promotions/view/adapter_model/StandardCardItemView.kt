package com.marriott.mrt.v10.features.loyalty.sub_features.promotions.view.adapter_model

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.LabelOverlay
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.StandardCardItem

@Composable
fun StandardCardItemView(
        item: StandardCardItem, modifier: Modifier = Modifier
) {
    var parentHeight by remember { mutableIntStateOf(0) }
    var parentPosition by remember { mutableIntStateOf(0) }
    Column(modifier.fillMaxSize()) {
        Card(
                type = Card.Type.TYPE_4,
                modifier = Modifier
                        .fillMaxWidth()
                        .onGloballyPositioned { layoutCoordinates ->
                            val globalPosition = layoutCoordinates.localToRoot(Offset.Zero)
                            val size = layoutCoordinates.size
                            parentHeight = size.height
                            parentPosition = globalPosition.y.toInt()
                        },
                onClick = {
                    item.getItemActionCallback().onItemClicked()
                }
        ) {
            Box(Modifier.fillMaxSize()) {
                item.imageUrl?.let {
                    DynamicImage(
                            url = item.imageUrl,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                    )
                }
                Box(
                        Modifier
                                .fillMaxSize()
                                .background(
                                        Brush.verticalGradient(
                                                colors = listOf(
                                                        Color(0x00000000),
                                                        Color(0x8a000000)
                                                )
                                        )
                                )
                )
                Box(
                        Modifier
                                .fillMaxSize()
                                .padding(horizontal = generalDimens.space_demi_xlarge)
                ) {
                    if (item.getOfferTagText() != 0) {
                        val iconResId = item.getOfferTagIcon()
                        LabelOverlay(
                                text = stringResource(item.getOfferTagText()),
                                iconStart = if (iconResId != 0 && iconResId != Int.MIN_VALUE) painterResource(
                                        id = iconResId
                                ) else null,
                                modifier = Modifier.padding(top = generalDimens.space_demi_xlarge)
                        )
                    }
                    Column(Modifier.align(Alignment.BottomStart)) {
                        Text(
                                text = item.headlineText,
                                type = Text.Type.SUB_TITLE,
                                textSize = Text.Size.X_LARGE,
                                colorType = Text.ColorType.CUSTOM(
                                        StaticBonvoyColors.default_text_dark
                                ),
                                modifier = Modifier
                                        .padding(bottom = generalDimens.space_medium)
                                        .testTag("standardPromoTitle")
                        )
                        if (item.bodyText.isNullOrEmpty().not()) {
                            Text(
                                    text = item.bodyText,
                                    type = Text.Type.BODY,
                                    textSize = Text.Size.SMALL,
                                    colorType = Text.ColorType.CUSTOM(
                                            StaticBonvoyColors.default_text_dark
                                    ),
                                    modifier = Modifier
                                            .padding(bottom = generalDimens.space_demi_xlarge)
                                            .testTag("standardPromoSubTitle")
                            )
                        } else {
                            Spacer(Modifier.height(generalDimens.space_large))
                        }
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun StandardCardItemViewPreview() {
    BonvoyTheme {
        StandardCardItemView(
                item = StandardCardItem(
                        "blah", "headline", "body", "", "", "", 0, 3, "desc", true, "", "",
                        "memberExclusive",
                        false, 2, null, {}
                ),
                modifier = Modifier
                        .fillMaxWidth()
                        .height(400.dp)
        )
    }
}