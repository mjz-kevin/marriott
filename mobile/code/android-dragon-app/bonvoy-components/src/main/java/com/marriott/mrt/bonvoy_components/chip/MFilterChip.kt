package com.marriott.mrt.bonvoy_components.chip

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles

private const val TextMaxLines = 1

/**
 * A filter chip component for filtering content.
 *
 * Filter chips are used to filter content based on a specific attribute or value.
 * They typically contain related descriptive text with an optional leading icon.
 *
 * @param modifier The [Modifier] to be applied to this chip.
 * @param label The text to be displayed inside the chip.
 * @param onClick The callback to be invoked when the chip is clicked.
 * @param selected Controls the selected state of the chip. When `true`, a border
 * is drawn around the chip.
 * @param labelStyle The [TextStyle] to be applied to the label.
 */
@Composable
fun MFilterChip(
    modifier: Modifier = Modifier,
    label: String,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    labelStyle: TextStyle = LocalBonvoyTextStyles.current.textButtonSmall
) {
    val colors = LocalBonvoyColors.current
    val dimensions = LocalBonvoyGeneralDimens.current

    val backgroundColor = if (selected) colors.actionTertiary else colors.contentBackground
    val borderColor = if (selected) colors.actionBorder else colors.borderDefault
    val startPadding =
        if (selected) dimensions.chip_icon_large_padding else dimensions.chip_small_padding

    Surface(
        onClick = { onClick?.invoke() },
        modifier = modifier.height(dimensions.selection_chip_height),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(
            dimensions.border_radius_m
        ),
        color = backgroundColor,
        contentColor = colors.contentBackground,
        border = BorderStroke(width = dimensions.border_width_thin, color = borderColor)
    ) {
        Row(
            modifier = Modifier.padding(
                start = startPadding,
                end = dimensions.chip_small_padding,
            ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (selected) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_mark),
                    contentDescription = null,
                    tint = colors.iconDefault,
                    modifier = Modifier
                        .padding(end = dimensions.chip_icon_small_padding)
                        .size(dimensions.chip_default_icon_size)
                )
            }

            Text(
                text = label,
                style = labelStyle,
                maxLines = TextMaxLines,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, false)
            )
        }
    }
}

@Preview
@Composable
private fun PreviewFilterChip() {
    BonvoyTheme {
        val dimens = LocalBonvoyGeneralDimens.current

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.space_medium),
            horizontalArrangement = Arrangement.spacedBy(dimens.space_medium)
        ) {
            MFilterChip(
                label = "Selected",
                selected = true,
                onClick = { /* do something */ },
            )

            MFilterChip(
                label = "Unselected",
                selected = false,
                onClick = { /* do something */ },
            )
        }
    }
}
