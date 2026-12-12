package com.marriott.mrt.bonvoy_components.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.composables.AImage
import com.marriott.mrt.bonvoy_components.composables.ImageSource
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.extension.shadow02
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

@Composable
fun MiniCard(
    modifier: Modifier = Modifier,
    imageSource: ImageSource,
    backgroundColor: Color = BonvoyTheme.colors.accentWhite,
    iconTintColor: Color,
    title: String? = null,
    body: String? = null,
    action: (() -> Unit)? = null
) {
    val shape = RoundedCornerShape(generalDimens.border_radius_m)
    Box(
        modifier = modifier
            .shadow02(borderRadius = generalDimens.border_radius_m)
            .clip(shape)
            .clickable(onClick = {
                action?.invoke()
            })
            .background(color = backgroundColor, shape = shape)
            .border(
                width = generalDimens.border_width_thin,
                color = colors.cardBorderDefault,
                shape = shape
            )
    ) {
        AImage(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(generalDimens.space_demi_large)
                .size(40.dp),
            imageSource = imageSource,
            tint = iconTintColor
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(generalDimens.space_demi_large)
        ) {
            title?.let {
                Text(
                    text = it,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.SMALL,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    colorType = Text.ColorType.DEFAULT,
                )
            }
            body?.let {
                Spacer(Modifier.height(generalDimens.space_small))
                Text(
                    text = it,
                    type = Text.Type.BODY,
                    textSize = Text.Size.X_SMALL,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    colorType = Text.ColorType.ALTERNATE,
                )
            }
        }
    }
}

@MrtPreview
@Composable
private fun MiniCardPreview() {
    BonvoyTheme {
        Column {
            MiniCard(
                modifier = Modifier.size(151.dp, 100.dp),
                imageSource = ImageSource.ResId(R.drawable.ic_clock),
                backgroundColor = BonvoyTheme.colors.accentMediumCoral,
                iconTintColor = StaticBonvoyColors.base_10.copy(alpha = 0.2f),
                title = "卡片标题",
                body = "描述文字"
            )
            MiniCard(
                modifier = Modifier.size(151.dp, 100.dp),
                imageSource = ImageSource.ResId(R.drawable.ic_clock),
                backgroundColor = BonvoyTheme.colors.accentMediumCoral,
                iconTintColor = StaticBonvoyColors.base_10.copy(alpha = 0.2f),
                title = "卡片标题",
                body = null
            )
        }
    }
}
