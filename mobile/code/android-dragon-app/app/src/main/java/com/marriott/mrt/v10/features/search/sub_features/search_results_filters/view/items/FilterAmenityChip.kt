package com.marriott.mrt.v10.features.search.sub_features.search_results_filters.view.items

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalMinimumInteractiveComponentSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
internal fun FilterAmenityChip(
    label: String,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconResId: Int? = null,
) {
    val contentColor = when {
        !enabled -> colors.iconDisabled
        else -> colors.defaultText
    }
    val backgroundColor = when {
        !enabled -> colors.baseBackground
        else -> colors.actionTertiary
    }
    val borderColor = when {
        !enabled -> Color.Transparent
        selected -> colors.actionBorder
        else -> Color.Transparent
    }

    CompositionLocalProvider(LocalMinimumInteractiveComponentSize provides Dp.Unspecified) {
        Surface(
            onClick = onClick,
            enabled = enabled,
            modifier = modifier.semantics { role = Role.Checkbox },
            shape = RoundedCornerShape(generalDimens.border_radius_m),
            color = backgroundColor,
            border = BorderStroke(
                width = generalDimens.border_width_thin,
                color = borderColor,
            ),
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = generalDimens.chip_small_padding,
                    vertical = generalDimens.chip_icon_large_padding,
                ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (selected) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check_small_10),
                        contentDescription = null,
                        tint = contentColor,
                        modifier = Modifier
                            .padding(end = generalDimens.chip_icon_small_padding)
                            .size(generalDimens.chip_default_icon_size),
                    )
                } else {
                    if (isValidAmenityIcon(iconResId) && iconResId != null) {
                        Icon(
                            painter = painterResource(iconResId),
                            contentDescription = null,
                            tint = contentColor,
                            modifier = Modifier
                                .padding(end = generalDimens.chip_icon_small_padding)
                                .size(generalDimens.chip_default_icon_size),
                        )
                    }
                }
                Text(
                    text = label,
                    type = Text.Type.BUTTON,
                    textSize = Text.Size.SMALL,
                    colorType = Text.ColorType.CUSTOM(contentColor),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }

}

private fun isValidAmenityIcon(@DrawableRes iconResId: Int?): Boolean {
    return iconResId != null && iconResId != 0 && iconResId != Int.MIN_VALUE
}

@MrtPreview
@Composable
private fun FilterAmenityChipUnselectedPreview() {
    BonvoyTheme {
        FilterAmenityChip(
            label = "游泳池",
            iconResId = R.drawable.ic_pool_10,
            selected = false,
            enabled = true,
            onClick = {},
        )
    }
}

@MrtPreview
@Composable
private fun FilterAmenityChipSelectedPreview() {
    BonvoyTheme {
        FilterAmenityChip(
            label = "健身中心",
            iconResId = R.drawable.ic_fitness_10,
            selected = true,
            enabled = true,
            onClick = {},
        )
    }
}

@MrtPreview
@Composable
private fun FilterAmenityChipDisabledPreview() {
    BonvoyTheme {
        FilterAmenityChip(
            label = "全包",
            iconResId = R.drawable.ic_all_inclusive_10,
            selected = false,
            enabled = false,
            onClick = {},
        )
    }
}
