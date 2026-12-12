package com.marriott.mrt.v10.features.discovery.loyalty.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyStaticTextStyles
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.discovery.loyalty.model.CountdownUnit
import com.marriott.mrt.v10.features.discovery.loyalty.model.TimeUnitItem
import java.util.Locale

@Composable
fun CountdownCard(modifier: Modifier = Modifier, timeUnitItem: TimeUnitItem) {
    Box(
        modifier = modifier
            .background(
                color = StaticBonvoyColors.overlay_solid,
                shape = RoundedCornerShape(BonvoyTheme.generalDimens.border_radius_xs)
            )
    ) {
        val unitResId = when (timeUnitItem.unit) {
            CountdownUnit.DAYS -> R.string.TIME_UNIT_DAY
            CountdownUnit.HOURS -> R.string.TIME_UNIT_HOUR
            CountdownUnit.MINUTES -> R.string.TIME_UNIT_MINUTE
        }
        androidx.compose.material3.Text(
            modifier = Modifier
                .padding(
                    horizontal = BonvoyTheme.generalDimens.space_demi_large,
                    vertical = BonvoyTheme.generalDimens.space_small
                )
                .align(Alignment.Center),
            textAlign = TextAlign.Center,
            text = String.format(Locale.ROOT, "%02d", timeUnitItem.value),
            style = BonvoyStaticTextStyles.textNumericMediumBold(color = BonvoyTheme.colors.defaultTextInverse)
        )
        Text(
            modifier = Modifier
                .padding(
                    BonvoyTheme.generalDimens.space_small
                )
                .align(Alignment.BottomEnd),
            text = stringResource(unitResId),
            type = Text.Type.LABEL,
            textSize = Text.Size.X_SMALL,
            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.transparent_20),
        )
    }
}

@SuppressWarnings("MagicNumber")
@MrtPreview
@Composable
fun CountdownCardPreview() {
    val timeUnitItems = listOf(
        TimeUnitItem(99, CountdownUnit.DAYS),
        TimeUnitItem(99, CountdownUnit.HOURS),
        TimeUnitItem(99, CountdownUnit.MINUTES),
    )
    BonvoyTheme {
        LazyRow(horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_small)) {
            items(timeUnitItems) {
                CountdownCard(timeUnitItem = it)
            }
        }
    }
}
