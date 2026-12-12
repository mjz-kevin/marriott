package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.AImage
import com.marriott.mrt.bonvoy_components.composables.ImageSource
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.discovery.loyalty.model.TAG_TYPE_AUCTION
import com.marriott.mrt.v10.features.discovery.loyalty.model.TAG_TYPE_REDEMPTION
import com.marriott.mrt.v10.features.discovery.loyalty.model.TagType

private const val ICON_SIZE = 12

@Composable
fun LoyaltyTagOverlay(
    value: String,
    modifier: Modifier = Modifier,
    @TagType tagType: String? = null,
    leadingIconUrl: String? = null,
) {
    val (imageSource, tint) = when (tagType) {
        TAG_TYPE_REDEMPTION,
        TAG_TYPE_AUCTION -> ImageSource.ResId(R.drawable.ic_check_mark) to colors.iconDefaultInverse

        else -> leadingIconUrl?.let { ImageSource.parse(it) } to null
    }
    Row(
        modifier
            .background(
                StaticBonvoyColors.overlay_solid,
                RoundedCornerShape(generalDimens.border_radius_m)
            )
            .padding(generalDimens.space_medium),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_small),
    ) {
        imageSource?.let {
            AImage(
                imageSource = it,
                modifier = Modifier.size(ICON_SIZE.dp),
                contentScale = ContentScale.Crop,
                tint = tint,
            )
        }
        Text(
            text = value,
            type = Text.Type.BODY,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.CUSTOM(colors.defaultTextInverse)
        )
    }
}

@MrtPreview
@Composable
private fun LoyaltyTagOverlayPreview() {
    BonvoyTheme {
        LoyaltyTagOverlay("LoyaltyTagOverlay", tagType = TAG_TYPE_REDEMPTION)
    }
}
