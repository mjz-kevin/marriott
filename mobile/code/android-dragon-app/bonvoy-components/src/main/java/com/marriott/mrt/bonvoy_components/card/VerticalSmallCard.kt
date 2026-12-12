package com.marriott.mrt.bonvoy_components.card

import android.os.Build
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.extension.shadow02
import com.marriott.mrt.bonvoy_components.tag.MTagOverlay
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

@Composable
fun VerticalSmallCard(
    modifier: Modifier = Modifier,
    imageUrl: String,
    overline: String,
    title: String,
    tagText: String? = null,
    @DrawableRes tagIcon: Int? = null,
    action: (() -> Unit)? = null
) {
    Card(
        type = Card.Type.TYPE_4,
        modifier = modifier.shadow02(borderRadius = generalDimens.border_radius_lg),
        onClick = action
    ) {
        Box(Modifier.fillMaxSize()) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                DynamicImage(
                    url = imageUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .blur(25.dp)
                )
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(BonvoyTheme.colors.overlayBlur)
                )
            } else {
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .aspectRatio(1f)
                        .background(StaticBonvoyColors.card_background_dark)
                )
            }
            DynamicImage(
                url = imageUrl,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .aspectRatio(1f)
            )
            if (!tagText.isNullOrEmpty()) {
                MTagOverlay(
                    modifier = Modifier.padding(BonvoyTheme.generalDimens.space_large),
                    value = tagText,
                    leadingIcon = tagIcon,
                    isFullCornerRadius = true
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.BottomCenter)
                    .padding(generalDimens.space_large)
            ) {
                Text(
                    text = overline,
                    type = Text.Type.OVERLINE,
                    textSize = Text.Size.X_SMALL,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                )
                Spacer(Modifier.height(generalDimens.space_medium))
                Text(
                    text = title,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.SMALL,
                    minLines = 2,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                )
            }
        }
    }
}

@MrtPreview
@Composable
fun VerticalSmallCardPreview(modifier: Modifier = Modifier) {
    BonvoyTheme {
        VerticalSmallCard(
            modifier = modifier.size(171.dp, 259.dp),
            imageUrl = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
            overline = "畅享旅行，陆空皆可",
            title = "使用积分支付航空出行和汽车租赁费用",
            tagText = "标签",
            tagIcon = R.drawable.ic_tag,
            action = {}
        )
    }
}
