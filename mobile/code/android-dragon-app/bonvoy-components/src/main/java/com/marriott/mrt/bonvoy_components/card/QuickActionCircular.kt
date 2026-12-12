package com.marriott.mrt.bonvoy_components.card

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.composables.AImage
import com.marriott.mrt.bonvoy_components.composables.ImageSource
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.extension.shadow02
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

private const val SIZE = 64
private const val SIZE_IMAGE = 48
private const val SIZE_ICON = 24

@Composable
fun QuickActionCircular(
    leadingImage: String,
    title: String,
    body: String?,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    onClick: () -> Unit = {},
) {
    QuickActionCircular(
        imageSource = ImageSource.parse(leadingImage),
        title = title,
        body = body,
        modifier = modifier,
        tint = tint,
        onClick = onClick,
    )
}

@Composable
fun QuickActionCircular(
    @DrawableRes leadingIcon: Int,
    title: String,
    body: String?,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    onClick: () -> Unit = {},
) {
    QuickActionCircular(
        imageSource = ImageSource.ResId(leadingIcon),
        title = title,
        body = body,
        modifier = modifier,
        tint = tint,
        onClick = onClick,
    )
}

/**
 * o-card-quickActionCircular
 */
@Composable
private fun QuickActionCircular(
    imageSource: ImageSource,
    title: String,
    body: String?,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    onClick: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.spacedBy(generalDimens.space_medium),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(SIZE.dp)
                .shadow02(borderRadius = (SIZE / 2).dp)
                .background(colors.cardBackground, shape = CircleShape)
                .border(
                    width = generalDimens.border_width_thin,
                    color = colors.cardBorderDefault,
                    shape = CircleShape
                ),
            contentAlignment = Alignment.Center,
        ) {
            AImage(
                imageSource = imageSource,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(if (tint == null) SIZE_IMAGE.dp else SIZE_ICON.dp)
                    .applyIf(tint == null) {
                        clip(CircleShape)
                    },
                tint = tint,
            )
        }
        Column(
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_small)
        ) {
            Text(
                text = title,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
            )
            if (!body.isNullOrEmpty()) {
                Text(
                    text = body,
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.ALTERNATE,
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun QuickActionCircularPreview() {
    BonvoyTheme {
        Column(modifier = Modifier.background(colors.contentBackground)) {
            QuickActionCircular(
                leadingIcon = R.drawable.ic_check_mark,
                title = "Subtitle Small",
                body = "Quick Action Body",
                tint = null,
            )
            QuickActionCircular(
                leadingIcon = R.drawable.ic_check_mark,
                title = "Subtitle Small",
                body = "Quick Action Body",
                tint = StaticBonvoyColors.accent_10,
            )
        }
    }
}
