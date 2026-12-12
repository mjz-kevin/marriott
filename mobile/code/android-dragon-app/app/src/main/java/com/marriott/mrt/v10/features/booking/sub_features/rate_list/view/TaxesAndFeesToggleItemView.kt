package com.marriott.mrt.v10.features.booking.sub_features.rate_list.view

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Switch
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun TaxesAndFeesToggleItemView(
    isFullPrice: Boolean?,
    modifier: Modifier = Modifier,
    onToggleChanged: () -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_large)
            .clip(
                RoundedCornerShape(generalDimens.border_radius_lg)
            )
            .background(color = BonvoyTheme.colors.actionTertiary)
            .applyIf(isFullPrice != null) {
                clickable(onClick = onToggleChanged)
            }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
                .padding(horizontal = generalDimens.space_large),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                modifier = Modifier
                    .padding(end = generalDimens.space_medium)
                    .weight(1f),
                text = stringResource(R.string.FULL_PRICE_DISPLAY_TOGGLE_LABEL_FULL_TEXT),
                type = Text.Type.BUTTON,
                textSize = Text.Size.SMALL,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                colorType = Text.ColorType.DEFAULT
            )
            isFullPrice?.let { fullPrice ->
                Switch(
                    checked = fullPrice,
                    useLegacySwitch = true
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun TaxesAndFeesToggleItemPreview() {
    BonvoyTheme {
        Column(Modifier.fillMaxWidth()) {
            TaxesAndFeesToggleItemView(true) {}
            HorizontalDivider()
            TaxesAndFeesToggleItemView(null) {}
        }
    }
}
