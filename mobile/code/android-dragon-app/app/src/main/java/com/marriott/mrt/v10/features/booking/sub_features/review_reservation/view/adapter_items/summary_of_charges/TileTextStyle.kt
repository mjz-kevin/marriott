package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.summary_of_charges

import androidx.annotation.StyleRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

internal data class TileTextStyle(
    val type: Text.Type,
    val size: Text.Size,
    val colorType: Text.ColorType,
)

internal fun textStyleFromRes(@StyleRes styleRes: Int): TileTextStyle = when (styleRes) {
    R.style.Text_Label_XSmall_Alternate -> TileTextStyle(
        Text.Type.LABEL,
        Text.Size.X_SMALL,
        Text.ColorType.ALTERNATE,
    )
    R.style.Text_Body_XSmall -> TileTextStyle(
        Text.Type.BODY,
        Text.Size.X_SMALL,
        Text.ColorType.DEFAULT,
    )
    R.style.Text_Body_Small -> TileTextStyle(
        Text.Type.BODY,
        Text.Size.SMALL,
        Text.ColorType.DEFAULT,
    )
    R.style.Text_Body_XSmall_Alternate -> TileTextStyle(
        Text.Type.BODY,
        Text.Size.X_SMALL,
        Text.ColorType.ALTERNATE,
    )
    else -> TileTextStyle(
        Text.Type.LABEL,
        Text.Size.SMALL,
        Text.ColorType.ALTERNATE,
    )
}

@Composable
internal fun LabelValueRow(
    label: String,
    value: String,
    type: Text.Type,
    size: Text.Size,
    colorType: Text.ColorType,
    modifier: Modifier = Modifier,
    valueTextDecoration: TextDecoration? = null,
    topPadding: Boolean = false,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = if (topPadding) generalDimens.border_radius_xxs else generalDimens.space_medium),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = label,
            type = type,
            textSize = size,
            colorType = colorType,
            maxLines = 2,
            modifier = Modifier
                .weight(1f)
                .padding(end = generalDimens.space_large),
        )
        Text(
            text = value,
            type = type,
            textSize = size,
            colorType = colorType,
            textDecoration = valueTextDecoration,
            textAlign = TextAlign.End,
        )
    }
}

@Composable
internal fun BoldDivider() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_large)
            .height(generalDimens.border_width_thin)
            .background(BonvoyTheme.colors.iconDefault),
    )
}
