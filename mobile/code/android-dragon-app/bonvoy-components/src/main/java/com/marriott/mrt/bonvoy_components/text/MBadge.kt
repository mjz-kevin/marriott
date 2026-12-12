package com.marriott.mrt.bonvoy_components.text

import androidx.annotation.DrawableRes
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles

/**
 * A composable that displays a small, circular badge with text.
 *
 * Badges are typically used to indicate a status, a notification count, or a short label
 * in a visually distinct circular format.
 *
 * @param modifier Optional [Modifier] to be applied to the badge.
 * @param text The [String] content to be displayed within the badge.
 * Due to the circular shape and small size, this should ideally be very short (e.g., a number or a single character).
 */
@Composable
fun MBadge(
    text: String,
    modifier: Modifier = Modifier,
    textColor: Color? = null,
    backgroundColor: Color? = null,
    @DrawableRes leftIcon: Int? = null,
    borderColor: Color? = mBadgeBorderColorDefault,
) {
    val badgeTextColor = textColor ?: colors.attentionText
    val backgroundColor = backgroundColor ?: colors.bonvoyWhite

    Row(
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .applyIf(borderColor != null) {
                border(
                    border = BorderStroke(
                        width = 1.dp,
                        color = Color.Black.copy(alpha = 0.1f)
                    ),
                    shape = CircleShape
                ).padding(1.dp)
            }
            .background(color = backgroundColor, CircleShape)
            .padding(horizontal = generalDimens.space_medium)

    ) {
        leftIcon?.let {
            Icon(
                painter = painterResource(leftIcon),
                contentDescription = null,
                tint = badgeTextColor,
                modifier = Modifier.size(12.dp)
            )
        }
        Text(
            text = text,
            style = textStyles.textLabelXSmall.copy(color = badgeTextColor),
            textAlign = TextAlign.Center
        )
    }
}

val mBadgeBorderColorDefault
    get() = Color.Black.copy(alpha = 0.1f)

@Preview(showBackground = true)
@Composable
private fun MBadgePreview() {
    BonvoyTheme {
        MBadge(
            text = "新",
            textColor = colors.successText
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun MBadgeIconPreview() {
    BonvoyTheme {
        MBadge(
            text = "即将过期",
            textColor = colors.attentionText
        )
    }
}
