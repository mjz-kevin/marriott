package com.marriott.mrt.bonvoy_components.chip

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyTextStyles

/**
 * A select filter chip component for dropdown selection scenarios.
 *
 * Select filter chips are used for dropdown-like selections and display a count badge
 * indicating the number of selected items.
 *
 * @param modifier The [Modifier] to be applied to this chip.
 * @param label The text to be displayed inside the chip.
 * @param onClick The callback to be invoked when the chip is clicked.
 * @param selected Controls the selected state of the chip. When `true`, a border
 * is drawn around the chip.
 * @param labelStyle The [TextStyle] to be applied to the label.
 * @param badgeText Optional text for a badge to the left of the label indicating count.
 * @param chevronContentDescription Optional content description for the chevron icon.
 */
@Composable
fun MSelectFilterChip(
    modifier: Modifier = Modifier,
    label: String,
    onClick: (() -> Unit)? = null,
    selected: Boolean = false,
    labelStyle: TextStyle = LocalBonvoyTextStyles.current.textButtonSmall,
    badgeText: String? = null,
    chevronContentDescription: String? = null
) {
    val colors = LocalBonvoyColors.current
    val dimensions = LocalBonvoyGeneralDimens.current

    val backgroundColor = if (selected) colors.actionTertiary else colors.contentBackground
    val borderColor = if (selected) colors.actionBorder else colors.borderDefault
    val startPadding =
        if (badgeText != null) dimensions.chip_icon_small_padding else dimensions.chip_small_padding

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
                end = dimensions.chip_icon_large_padding,
            ),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            badgeText?.let {
                SelectFilterBadge(
                    modifier = Modifier.padding(end = dimensions.chip_icon_small_padding),
                    text = it
                )
            }

            Text(
                text = label,
                style = labelStyle,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, false)
            )

            Icon(
                painter = painterResource(R.drawable.ic_dropdown_down),
                contentDescription = chevronContentDescription,
                tint = colors.iconAction,
                modifier = Modifier
                    .padding(
                        start = dimensions.chip_icon_xsmall_padding,
                    )
                    .size(dimensions.chip_large_icon_size)
            )
        }
    }
}

@Composable
private fun SelectFilterBadge(
    modifier: Modifier = Modifier,
    text: String,
) {
    Surface(
        shape = CircleShape,
        color = colors.actionBackground,
        modifier = modifier.padding(start = 4.dp)
    ) {
        Text(
            text = text,
            style = textStyles.textBodySmall.copy(color = colors.actionButtonGroup),
            modifier = Modifier
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Preview
@Composable
private fun PreviewFilterChip() {
    BonvoyTheme {
        val dimens = LocalBonvoyGeneralDimens.current

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimens.space_medium),
            verticalArrangement = Arrangement.spacedBy(dimens.space_medium)
        ) {
            MSelectFilterChip(
                label = "Selected",
                selected = true,
                onClick = { /* do something */ },
            )

            MSelectFilterChip(
                label = "Unselected",
                selected = false,
                onClick = { /* do something */ },
            )

            MSelectFilterChip(
                label = "Selected with Badge",
                selected = true,
                badgeText = "5",
                onClick = { /* do something */ },
            )

            MSelectFilterChip(
                label = "Unselected with Badge",
                selected = false,
                badgeText = "14",
                onClick = { /* do something */ },
            )
        }
    }
}
