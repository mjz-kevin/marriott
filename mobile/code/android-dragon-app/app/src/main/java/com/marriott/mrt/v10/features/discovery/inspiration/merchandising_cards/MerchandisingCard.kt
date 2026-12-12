package com.marriott.mrt.v10.features.discovery.inspiration.merchandising_cards

import android.os.Build
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Card
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyGradientColors
import com.marriott.mrt.core.extensions.nullIfEmpty
import com.marriott.mrt.v10.core.networking.dem.response.TargetTracking

@Composable
fun MerchandisingVerticalCardView(
        cardState: MerchandisingCardState,
        onCardClick: (data: MerchandisingCardState) -> Unit,
        modifier: Modifier = Modifier
) {
    Box(
            modifier = modifier
    ) {
        val ratio = 163f / 248
        val bottomRatio = 163f / 85 // 248 - 163 = 85
        val nudge = 2.dp
        Card(
                type = Card.Type.TYPE_4,
                modifier = Modifier
                        .padding(top = nudge, end = nudge)
                        .fillMaxWidth()
                        .aspectRatio(ratio)
        ) {
            Box(Modifier.fillMaxSize().clickable { onCardClick(cardState) }) {
                cardState.image.let {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        DynamicImage(
                                url = it,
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
                            url = it,
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                    )
                }

                Column(
                        modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .aspectRatio(bottomRatio)
                                .padding(generalDimens.space_demi_large)
                ) {
                    Text(
                            text = cardState.title,
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.SMALL,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                    )

                    Spacer(Modifier.weight(1f))

                    Row(
                            verticalAlignment = Alignment.CenterVertically
                    ) {
                        Image(
                                painter = painterResource(R.drawable.ic_visibility_on),
                                contentDescription = "",
                                colorFilter = ColorFilter.tint(StaticBonvoyColors.merchandising_card_view_number_item),
                                modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(generalDimens.space_small))
                        Text(
                                text = cardState.viewedCount,
                                type = Text.Type.BODY,
                                textSize = Text.Size.XX_SMALL,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.merchandising_card_view_number_item)
                        )
                    }
                }

                cardState.tag.nullIfEmpty()?.let {
                    TagOverlay(
                            tag = it,
                            modifier = Modifier.padding(top = generalDimens.space_large)
                    )
                }
            }
        }

        if (cardState.isNew) {
            NewItemIndicator(Modifier.align(alignment = Alignment.TopEnd))
        }
    }
}


@Composable
fun MerchandisingLayeredCardView(
        state: MerchandisingCardState,
        onCardClick: (data: MerchandisingCardState) -> Unit,
        modifier: Modifier = Modifier
) {
    Box(
            modifier = modifier
    ) {
        val ratio = 163f / 248
        val nudge = 2.dp
        Card(
                type = Card.Type.TYPE_4,
                modifier = Modifier
                        .padding(top = nudge, end = nudge)
                        .fillMaxWidth()
                        .aspectRatio(ratio)
        ) {
            Box(Modifier.fillMaxSize().clickable { onCardClick(state) }) {
                DynamicImage(
                        url = state.image,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                        modifier = Modifier
                                .fillMaxSize()
                )

                Column(
                        modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .background(Brush.verticalGradient(StaticBonvoyGradientColors.gradient_home))
                                .padding(generalDimens.space_large)
                ) {
                    Text(
                            text = state.subTitle,
                            type = Text.Type.BODY,
                            textSize = Text.Size.X_SMALL,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                            modifier = Modifier.testTag("merchCardSubtitle")
                    )
                    Spacer(Modifier.height(generalDimens.space_medium))
                    Text(
                            text = state.title,
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.SMALL,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                            modifier = Modifier.testTag("merchCardTitle")
                    )
                }

                state.tag.nullIfEmpty()?.let {
                    TagOverlay(
                            tag = it,
                            modifier = Modifier.padding(top = generalDimens.space_large)
                    )
                }
            }
        }

        if (state.isNew) {
            NewItemIndicator(Modifier.align(alignment = Alignment.TopEnd))
        }
    }
}


@Composable
fun MerchandisingNavigationCardView(
        state: MerchandisingCardState,
        onCardClick: (data: MerchandisingCardState) -> Unit,
        modifier: Modifier = Modifier
) {
    Box(
            modifier = modifier.clickable { onCardClick(state) }
    ) {
        val ratio = 1f
        Card(
                type = Card.Type.TYPE_4,
                modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(ratio)
        ) {
            Box(Modifier.fillMaxSize().clickable { onCardClick(state) }) {
                DynamicImage(
                        url = state.image,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                        modifier = Modifier
                                .fillMaxSize()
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
                            text = state.subTitle,
                            type = Text.Type.BODY,
                            textSize = Text.Size.X_SMALL,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                    )
                    Spacer(Modifier.height(generalDimens.space_medium))
                    Text(
                            text = state.title,
                            type = Text.Type.SUB_TITLE,
                            textSize = Text.Size.SMALL,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                    )
                }
            }
        }
    }
}

@Composable
private fun NewItemIndicator(modifier: Modifier = Modifier) {
    BadgeCard(
            modifier = modifier
                    .size(width = 44.dp, height = 20.dp),
            backgroundColor = BonvoyTheme.colors.indicatorNewItemBackgroundLight
    ) {
        Row(
                modifier = modifier
                        .fillMaxSize()
                        .padding(
                                horizontal = generalDimens.space_medium,
                        ),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                    painter = painterResource(R.drawable.ic_new_10),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(
                            BonvoyTheme.colors.iconActionSuccess
                    ),
                    modifier = Modifier
                            .padding(end = generalDimens.space_small)
                            .size(generalDimens.space_demi_large)
            )

            Text(
                    text = stringResource(R.string.NEW),
                    type = Text.Type.LABEL,
                    textSize = Text.Size.X_SMALL,
                    colorType = Text.ColorType.CUSTOM(BonvoyTheme.colors.iconActionSuccess),
                    textAlign = TextAlign.Center
            )
        }

    }
}

/**
 * A card layout with a transparent border
 */
@Composable
private fun BadgeCard(
        modifier: Modifier = Modifier,
        shape: Shape = RoundedCornerShape(50),
        backgroundColor: Color = BonvoyTheme.colors.cardBackground,
        borderColor: Color = Color(0x1A000000),
        borderWidth: Dp = 1.dp,
        content: @Composable ColumnScope.() -> Unit
) {
    Box(
            modifier = modifier
                    .border(
                            width = borderWidth,
                            color = borderColor,
                            shape = shape
                    )
    ) {
        Column(
                modifier = modifier
                        .padding(borderWidth)
                        .background(
                                color = backgroundColor,
                                shape = shape
                        )
        ) {
            content()
        }
    }
}

@Preview
@Composable
private fun MerchandisingVerticalCardViewPreview() {
    val sampleItem = MerchandisingCardState(
            tracking = TargetTracking(null, null, null),
            layoutHint = MerchandisingCardType.VERTICAL,
            tag = "限时",
            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
            title = "我是title, 我是 测试中 测试中 测试中 测试中 测试中 测试中 测试中 测试中",
            subTitle = "我是subtitle",
            destination = "/products/headphones",
            viewedCount = "37,000+",
            isNew = true
    )
    BonvoyTheme {
        Box(Modifier.requiredSize(width = 163.dp, height = 241.dp)) {
            MerchandisingVerticalCardView(sampleItem, {})
        }

    }
}

@Preview
@Composable
private fun MerchandisingLayeredCardViewPreview() {
    val sampleState = MerchandisingCardState(
            tracking = TargetTracking(null, null, null),
            layoutHint = MerchandisingCardType.LAYERED,
            tag = "限时",
            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
            title = "我是title, 我是 测试中 测试中 测试中 测试中 测试中 测试中",
            subTitle = "我是subtitle",
            destination = "/products/headphones",
            viewedCount = "12,000+",
            isNew = true
    )
    BonvoyTheme {
        Box(Modifier.requiredSize(width = 163.dp, height = 241.dp)) {
            MerchandisingLayeredCardView(sampleState, {})
        }

    }
}

@Preview
@Composable
private fun MerchandisingNavigationCardViewPreview() {
    val sampleState = MerchandisingCardState(
            tracking = TargetTracking(null, null, null),
            layoutHint = MerchandisingCardType.NAVIGATION,
            tag = null,
            image = "https://cache.marriott.com/content/dam/marriott-digital/bonvoy/global/en_us/photo/other/unlimited/assets/bonvoy-q12022glopro-mbappv122446-99240.jpg",
            title = "我是title, 我是 测试中 测试中 测试",
            subTitle = "我是subtitle",
            destination = "/products/headphones",
            viewedCount = "12,000+",
            isNew = true
    )
    BonvoyTheme {
        Box(Modifier.requiredSize(width = 163.dp, height = 163.dp)) {
            MerchandisingNavigationCardView(sampleState, {})
        }
    }
}