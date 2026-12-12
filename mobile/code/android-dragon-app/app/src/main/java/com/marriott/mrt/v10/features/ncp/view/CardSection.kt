package com.marriott.mrt.v10.features.ncp.view

import android.content.res.Configuration.UI_MODE_NIGHT_NO
import android.content.res.Configuration.UI_MODE_NIGHT_YES
import android.graphics.BlurMaskFilter
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.composables.LabelOverlay
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking
import com.marriott.mrt.v10.features.ncp.CardContent
import com.marriott.mrt.v10.features.ncp.CardContent.Companion.TYPE_BANNER_CARD
import com.marriott.mrt.v10.features.ncp.CardContent.Companion.TYPE_GRID_CARD
import com.marriott.mrt.v10.features.ncp.CardTile

@Composable
fun CardSection(
        contentData: CardContent,
        onCardClick: (data: CardTile) -> Unit,
        onCardImpression: (data: CardTile) -> Unit
) {
    Column(modifier = Modifier) {
        contentData.sectionName.nullIfEmpty()?.let {
            Text(
                    text = it,
                    modifier = Modifier.padding(horizontal = generalDimens.space_large),
                    type = Text.Type.OVERLINE,
                    textSize = Text.Size.SMALL,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    colorType = Text.ColorType.DEFAULT
            )
        }
        VerticalGrid(
                items = contentData.cards,
                columns = if (contentData.type == TYPE_GRID_CARD) 2 else 1,
                contentPadding = generalDimens.space_large,
                horizontalSpacing = generalDimens.space_large,
                verticalSpacing = generalDimens.space_large
        ) {
            when (contentData.type) {
                TYPE_BANNER_CARD -> BannerCard(it, onCardClick, onCardImpression)
                TYPE_GRID_CARD -> GridCard(it, onCardClick, onCardImpression)
            }
        }
    }
}

/**
 * embryonic form of o-card-layeredStandard
 */
@Deprecated("replace with LayeredStandardCard")
@Composable
private fun BannerCard(
        data: CardTile,
        onBannerItemClick: (data: CardTile) -> Unit,
        onBannerItemImpression: (data: CardTile) -> Unit
) {
    LaunchedEffect(Unit) {
        onBannerItemImpression(data)
    }
    Box(
            modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(311 / 156f)
                    .background(
                            color = colors.contentBackground,
                            shape = RoundedCornerShape(generalDimens.space_large)
                    )
                    .clip(RoundedCornerShape(generalDimens.space_large))
                    .clickable { onBannerItemClick(data) }
    ) {
        DynamicImage(
                url = data.image.orEmpty(), modifier = Modifier.fillMaxSize(), contentDescription = "",
                loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30), contentScale = ContentScale.Crop
        )

        Column(
                modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                                Brush.verticalGradient(
                                        listOf(
                                                Color(0x00000000),
                                                Color(0x8C000000),
                                                Color(0x8C000000)
                                        )
                                )
                        )
                        .padding(generalDimens.space_large)
        ) {
            Text(
                    text = data.headline.orEmpty(),
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.LARGE,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse)
            )
            data.body.nullIfEmpty()?.let {
                Spacer(modifier = Modifier.height(generalDimens.space_small))
                Text(
                        text = data.body.orEmpty(),
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse)
                )
            }
        }

        data.label.nullIfEmpty()?.let {
            LabelOverlay(
                    text = it,
                    modifier = Modifier
                            .padding(
                                    start = generalDimens.space_large, top = generalDimens.space_large
                            )
                            .testTag("viewedLabel")
            )
        }
    }
}

/**
 * embryonic form of o-card-verticalSmall
 */
@Composable
private fun GridCard(
        data: CardTile,
        onGridItemClick: (data: CardTile) -> Unit,
        onGridItemImpression: (data: CardTile) -> Unit
) {
    LaunchedEffect(Unit) {
        onGridItemImpression(data)
    }
    Box(
            modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(163.5f / 188f)
                    .shadow(
                            offsetX = 0.dp,
                            offsetY = 4.dp,
                            blurRadius = 20.dp,
                            borderRadius = generalDimens.space_large,
                            spread = 0.dp,
                            color = colors.shadow02
                    )
                    .background(colors.contentBackground, RoundedCornerShape(generalDimens.space_large))
                    .clip(RoundedCornerShape(generalDimens.space_large))
                    .clickable { onGridItemClick(data) }
    ) {
        DynamicImage(
                url = data.image.orEmpty(), modifier = Modifier.fillMaxSize(), contentDescription = "",
                loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30), contentScale = ContentScale.Crop
        )
        Box(
                modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(colors.cardBackground)
                        .drawLefRightBottomBorder()
                        .padding(generalDimens.space_large),
                contentAlignment = Alignment.Center
        ) {
            Text(
                    text = data.headline.orEmpty(),
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Start,
                    type = Text.Type.SUB_TITLE,
                    maxLines = 2,
                    minLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textSize = Text.Size.SMALL
            )
        }
    }
}

/**
 * Draw left, right and bottom border with rounded corners
 */
@Composable
fun Modifier.drawLefRightBottomBorder(
        cornerRadius: Dp = generalDimens.space_large,
        borderWidth: Dp = 1.dp,
        borderColor: Color = colors.cardBorderDefault
): Modifier = this.drawBehind {

    val cornerRadiusPx = cornerRadius.toPx()
    val borderWidthPx = borderWidth.toPx()

    val path = Path().apply {
        // Starting point: upper left corner
        moveTo(0f, 0f)

        // Left border
        lineTo(0f, size.height - cornerRadiusPx)
        // Left bottom corner
        arcTo(
                rect = Rect(
                        left = 0f,
                        top = size.height - 2 * cornerRadiusPx,
                        right = 2 * cornerRadiusPx,
                        bottom = size.height
                ),
                startAngleDegrees = 180f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
        )

        // Bottom border
        lineTo(size.width - cornerRadiusPx, size.height)
        // Right bottom corner
        arcTo(
                rect = Rect(
                        left = size.width - 2 * cornerRadiusPx,
                        top = size.height - 2 * cornerRadiusPx,
                        right = size.width,
                        bottom = size.height
                ),
                startAngleDegrees = 90f,
                sweepAngleDegrees = -90f,
                forceMoveTo = false
        )

        // Right border
        lineTo(size.width, 0f)
    }

    drawPath(
            path = path,
            color = borderColor,
            style = Stroke(width = borderWidthPx)
    )
}

/**
 * @param color The color of the shadow (default: black)
 * @param borderRadius The radius for rounded corners of the shadow (default: 0.dp, meaning sharp corners)
 * @param blurRadius The blur radius of the shadow (controls how soft the shadow edges are, default: 0.dp)
 * @param offsetY The vertical offset of the shadow (positive = shadow below the element, default: 0.dp)
 * @param offsetX The horizontal offset of the shadow (positive = shadow to the right of the element, default: 0.dp)
 * @param spread The spread size of the shadow (expands or contracts the shadow area, default: 0.dp)
 */
@Deprecated("use same function in com.marriott.mrt.bonvoy_components.extension")
@Composable
fun Modifier.shadow(
        color: Color = Color.Black,
        borderRadius: Dp = 0.dp,
        blurRadius: Dp = 0.dp,
        offsetY: Dp = 0.dp,
        offsetX: Dp = 0.dp,
        spread: Dp = 0f.dp,
        modifier: Modifier = Modifier
) = this.then(
        modifier.drawBehind {
            this.drawIntoCanvas {
                val paint = Paint()
                val frameworkPaint = paint.asFrameworkPaint()
                val spreadPixel = spread.toPx()
                val leftPixel = 0f - spreadPixel + offsetX.toPx()
                val topPixel = 0f - spreadPixel + offsetY.toPx()
                val rightPixel = size.width + spreadPixel + offsetX.toPx()
                val bottomPixel = size.height + spreadPixel + offsetY.toPx()

                if (blurRadius != 0.dp) {
                    frameworkPaint.maskFilter =
                            (BlurMaskFilter(blurRadius.toPx(), BlurMaskFilter.Blur.NORMAL))
                }

                frameworkPaint.color = color.toArgb()
                it.drawRoundRect(
                        left = leftPixel,
                        top = topPixel,
                        right = rightPixel,
                        bottom = bottomPixel,
                        radiusX = borderRadius.toPx(),
                        radiusY = borderRadius.toPx(),
                        paint
                )
            }
        }
)

@Preview(heightDp = 1000, uiMode = UI_MODE_NIGHT_NO)
@Composable
fun ContentPreview() {
    ContentPreviewWrap()
}

@Preview(heightDp = 1000, uiMode = UI_MODE_NIGHT_YES)
@Composable
fun ContentDarkPreview() {
    ContentPreviewWrap()
}

@Composable
private fun ContentPreviewWrap() {
    val list = listOf(
            CardContent(
                    type = TYPE_BANNER_CARD,
                    sectionName = "banner section",
                    cards = (0..1).map {
                        CardTile(
                                image = "https://cache.marriott.com.cn/content/dam/marriott-renditions/UKYRZ/ukyrz-exterior-0016-hor-wide.jpg",
                                headline = "卡片标题 $it",
                                body = "文字描述 $it",
                                label = "文字标签 $it",
                                destination = "/summer-sale",
                                tracking = TargetTracking(
                                        analyticsName = "summer_sale_banner",
                                        analyticsCategory = "promotion",
                                        metaTags = "summer,sale,discount"
                                )
                        )
                    }), CardContent(
            type = TYPE_GRID_CARD,
            sectionName = "grid section",
            cards = (0..3).map {
                CardTile(
                        image = "https://cache.marriott.com.cn/content/dam/marriott-renditions/UKYRZ/ukyrz-exterior-0016-hor-wide.jpg",
                        headline = "上海静安瑞吉酒店 $it",
                        destination = "/products/headphones",
                        tracking = TargetTracking(
                                analyticsName = "summer_sale_banner",
                                analyticsCategory = "promotion",
                                metaTags = "summer,sale,discount"
                        )
                )
            })
    )
    BonvoyTheme {
        Box(modifier = Modifier.background(color = colors.contentBackground)) {
            LazyColumn {
                items(list.size) {
                    CardSection(list[it], {}, {})
                }
            }
        }
    }
}