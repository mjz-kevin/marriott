package com.marriott.mrt.bonvoy_components.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.AImage
import com.marriott.mrt.bonvoy_components.composables.ImageSource
import com.marriott.mrt.bonvoy_components.composables.SkeletonLength
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderBase
import com.marriott.mrt.bonvoy_components.composables.SkeletonLoaderText
import com.marriott.mrt.bonvoy_components.composables.SkeletonSize
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

private const val SIZE_IMAGE = 109

/**
 * o-card-horizontalStandard
 */
@Composable
fun HorizontalStandard(
    leadingImage: String,
    title: String,
    body: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(generalDimens.border_radius_card_default))
            .background(
                color = colors.cardBackground,
            )
            .border(
                width = generalDimens.border_width_thin,
                color = colors.cardBorderDefault,
                shape = RoundedCornerShape(generalDimens.border_radius_card_default)
            )
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(modifier = Modifier.size(SIZE_IMAGE.dp)) {
            AImage(
                imageSource = ImageSource.Url(leadingImage),
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(SIZE_IMAGE.dp),
            )
            // TODO add tag overlay and wishlist overlay
        }
        Column(
            modifier = Modifier.padding(horizontal = generalDimens.space_large),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
        ) {
            Text(
                text = title,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.MEDIUM,
                maxLines = 2,
            )
            if (!body.isNullOrEmpty()) {
                Text(
                    text = body,
                    type = Text.Type.LABEL,
                    textSize = Text.Size.SMALL,
                    colorType = Text.ColorType.DEFAULT,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
fun HorizontalStandardSkeleton(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(generalDimens.border_radius_card_default))
            .background(color = colors.cardBackground)
            .border(
                width = generalDimens.border_width_thin,
                color = colors.cardBorderDefault,
                shape = RoundedCornerShape(generalDimens.border_radius_card_default)
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SkeletonLoaderBase(modifier = Modifier.size(SIZE_IMAGE.dp))
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(generalDimens.space_large),
            verticalArrangement = Arrangement.spacedBy(generalDimens.space_medium)
        ) {
            SkeletonLoaderText(
                size = SkeletonSize.MEDIUM,
                length = SkeletonLength.FULL,
            )
            SkeletonLoaderText(
                size = SkeletonSize.SMALL,
                length = SkeletonLength.HALF,
            )
        }
    }
}

@MrtPreview
@Composable
private fun HorizontalStandardPreview() {
    BonvoyTheme {
        Box(modifier = Modifier.background(colors.contentBackground)) {
            HorizontalStandard(
                modifier = Modifier.fillMaxWidth(),
                leadingImage = "",
                title = "Subtitle SmallSubtitle SmallSubtitle SmallSubtitle SmallSubtitle Small",
                body = "Quick Action BodyQuick Action BodyQuick Action BodyQuick Action BodyQuick Action Body",
            )
        }
    }
}

@MrtPreview
@Composable
private fun HorizontalStandardSkeletonPreview() {
    BonvoyTheme {
        Box(modifier = Modifier.background(colors.contentBackground)) {
            HorizontalStandardSkeleton(
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}
