package com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

@Composable
fun TagOverlay(
        tag: String,
        modifier: Modifier = Modifier,
        iconStart: Painter? = null,
        iconContentDescription: String? = null,
        iconPadding: Dp = BonvoyTheme.generalDimens.space_small,
) {
    Row(
            modifier = modifier
                    .clip(
                            RoundedCornerShape(
                                    topEnd = BonvoyTheme.generalDimens.border_radius_m,
                                    bottomEnd = BonvoyTheme.generalDimens.border_radius_m
                            )
                    )
                    .background(StaticBonvoyColors.overlay_solid)
                    .padding(BonvoyTheme.generalDimens.space_medium)
                    .sizeIn(minWidth = 32.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
    ) {
        iconStart?.let {
            Image(
                    it,
                    iconContentDescription,
                    colorFilter = ColorFilter.tint(
                            StaticBonvoyColors.base_20
                    ),
                    modifier = Modifier
                            .padding(end = iconPadding)
                            .size(BonvoyTheme.generalDimens.space_demi_large)
            )
        }
        Text(
                tag,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.base_20)
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TagBlurOverlayPreview(){
    BonvoyTheme{
        TagOverlay("优惠")
    }
}