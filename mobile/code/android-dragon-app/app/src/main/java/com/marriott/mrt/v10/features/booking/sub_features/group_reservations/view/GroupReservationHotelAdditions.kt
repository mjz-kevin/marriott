package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.view

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@Composable
fun GroupReservationGroupedHotelsHeaderView(
    modifier: Modifier = Modifier,
    text: String
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(58.dp)
            .padding(top = generalDimens.space_demi_xlarge, start = generalDimens.space_xlarge)
    ) {
        Text(
            text = text,
            type = Text.Type.SUB_TITLE,
            textSize = Text.Size.SMALL,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            colorType = Text.ColorType.DEFAULT,
            textAlign = TextAlign.Start
        )
    }
}

@Composable
fun GroupReservationHotelDividerView(
    modifier: Modifier = Modifier
) {
    Divider(height = generalDimens.space_large, modifier = modifier)
}
