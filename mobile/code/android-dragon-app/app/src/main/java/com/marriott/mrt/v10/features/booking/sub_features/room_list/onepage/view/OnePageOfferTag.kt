package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun OnePageOfferTag() {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(generalDimens.border_radius_xs))
            .background(colors.iconActionAlt.copy(alpha = 0.1f)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_tag_10),
            contentDescription = null,
            modifier = Modifier
                .padding(generalDimens.space_small)
                .size(generalDimens.space_demi_large),
            tint = colors.iconActionAlt
        )
        Text(
            text = stringResource(R.string.RLM_MBOP_OFFER_PRICE_LABEL),
            type = Text.Type.LABEL,
            textSize = Text.Size.X_SMALL,
            modifier = Modifier.padding(
                top = generalDimens.space_small,
                bottom = generalDimens.space_small,
                end = generalDimens.space_small
            ),
            colorType = Text.ColorType.CUSTOM(colors.iconActionAlt),
            maxLines = 1
        )
    }
}

@MrtPreview
@Composable
private fun OnePageOfferTagPreview() {
    BonvoyTheme {
        OnePageOfferTag()
    }
}
