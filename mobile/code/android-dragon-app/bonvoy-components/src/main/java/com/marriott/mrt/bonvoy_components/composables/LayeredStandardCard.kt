package com.marriott.mrt.bonvoy_components.composables

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyGradientColors
import com.marriott.mrt.core.extensions.nullIfEmpty

/**
 * o-card-layeredStandard
 */
@Composable
fun LayeredStandardCard(
    state: LayeredStandardCardState,
    style: LayeredStandardCardStyle,
    events: LayeredStandardCardEvents,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(Unit) {
        events.onItemImpression()
    }
    Box(
        modifier = modifier
            .background(
                color = colors.contentBackground,
                shape = RoundedCornerShape(generalDimens.space_large)
            )
            .clip(RoundedCornerShape(generalDimens.space_large))
            .clickable(onClick = events.onItemClick),
    ) {
        DynamicImage(
            url = style.backgroundImage,
            modifier = Modifier.fillMaxSize(),
            contentDescription = "",
            loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
            contentScale = ContentScale.Crop,
        )

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Brush.verticalGradient(StaticBonvoyGradientColors.gradient_home)),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(generalDimens.space_large),
            ) {
                state.overlineCopy.nullIfEmpty()?.let {
                    Text(
                        text = it,
                        type = Text.Type.OVERLINE,
                        textSize = Text.Size.MEDIUM,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                    )
                    Spacer(modifier = Modifier.height(generalDimens.space_medium))
                }
                state.headlineCopy.nullIfEmpty()?.let {
                    Text(
                        text = state.headlineCopy,
                        type = Text.Type.SUB_TITLE,
                        textSize = Text.Size.LARGE,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                    )
                }
                state.bodyCopy.nullIfEmpty()?.let {
                    Spacer(modifier = Modifier.height(generalDimens.space_small))
                    Text(
                        text = it,
                        type = Text.Type.BODY,
                        textSize = Text.Size.SMALL,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
                    )
                }
                Buttons(
                    leftButtonCopy = state.leftButtonCopy,
                    rightButtonCopy = state.rightButtonCopy,
                    onLeftButtonClick = events.onLeftButtonClick,
                    onRightButtonClick = events.onRightButtonClick,
                )
            }
            LoyaltyStrip(state.loyaltyStrip, style.loyaltyBackgroundResId)
        }

        state.label.nullIfEmpty()?.let {
            LabelOverlay(
                text = it,
                iconStart = state.labelIcon,
                modifier = Modifier
                    .padding(
                        start = generalDimens.space_large, top = generalDimens.space_large
                    )
                    .testTag("viewedLabel"),
            )
        }
    }
}

@Composable
private fun LoyaltyStrip(
    loyaltyStrip: String? = null,
    @DrawableRes loyaltyBackgroundResId: Int? = null,
) {
    if (!loyaltyStrip.isNullOrEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(40.dp),
            contentAlignment = Alignment.Center,
        ) {
            if (loyaltyBackgroundResId != null) {
                Image(
                    painter = painterResource(id = loyaltyBackgroundResId),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop,
                )
            }
            Text(
                text = loyaltyStrip,
                type = Text.Type.BODY,
                textSize = Text.Size.X_SMALL,
                colorType = Text.ColorType.CUSTOM(colors.defaultTextInverse),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun Buttons(
    leftButtonCopy: String? = null,
    rightButtonCopy: String? = null,
    onLeftButtonClick: (() -> Unit)? = null,
    onRightButtonClick: (() -> Unit)? = null,
) {
    if (!leftButtonCopy.isNullOrEmpty() || !rightButtonCopy.isNullOrEmpty()) {
        Spacer(modifier = Modifier.height(generalDimens.space_large))
        Row(horizontalArrangement = Arrangement.spacedBy(generalDimens.space_demi_large)) {
            if (!leftButtonCopy.isNullOrEmpty()) {
                CustomSecondaryButton(
                    type = SecondaryButton.Type.SMALL,
                    label = leftButtonCopy,
                    borderColor = StaticBonvoyColors.base_20,
                    textColor = StaticBonvoyColors.default_text_inverse,
                    borderWidth = generalDimens.border_width_thin,
                    modifier = Modifier
                        .height(generalDimens.space_xlarge)
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 2.dp),
                ) {
                    onLeftButtonClick?.invoke()
                }
            }
            if (!rightButtonCopy.isNullOrEmpty()) {
                CustomPrimaryButton(
                    type = PrimaryButton.Type.SMALL,
                    label = rightButtonCopy,
                    backgroundColor = StaticBonvoyColors.action_background_inverse,
                    textColor = StaticBonvoyColors.default_text_light,
                    modifier = Modifier
                        .height(generalDimens.space_xlarge)
                        .weight(1f),
                    contentPadding = PaddingValues(bottom = 2.dp),
                ) {
                    onRightButtonClick?.invoke()
                }
            }
        }
    }
}

data class LayeredStandardCardEvents(
    val onItemClick: () -> Unit = {},
    val onItemImpression: () -> Unit = {},
    val onLeftButtonClick: (() -> Unit)? = null,
    val onRightButtonClick: (() -> Unit)? = null,
)

data class LayeredStandardCardState(
    val headlineCopy: String,
    val overlineCopy: String? = null,
    val bodyCopy: String? = null,
    val leftButtonCopy: String? = null,
    val rightButtonCopy: String? = null,
    val label: String? = null,
    val labelIcon: Painter? = null,
    val loyaltyStrip: String? = null,
)

data class LayeredStandardCardStyle(
    val backgroundImage: String,
    @param:DrawableRes val loyaltyBackgroundResId: Int? = null,
)

@MrtPreview
@Composable
fun LayeredStandardCardPreview() {
    BonvoyTheme {
        LayeredStandardCard(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f),
            state = LayeredStandardCardState(
                headlineCopy = "卡片标题",
                overlineCopy = "小标题",
                bodyCopy = "文字描述",
                leftButtonCopy = "查询详情",
                rightButtonCopy = "立即预订",
                label = "卡片标签",
                loyaltyStrip = "会员专属价格",
            ),
            style = LayeredStandardCardStyle(
                backgroundImage = "",
                loyaltyBackgroundResId = R.drawable.bg_loyalty_gradients_gold,
            ),
            events = LayeredStandardCardEvents(),
        )
    }
}