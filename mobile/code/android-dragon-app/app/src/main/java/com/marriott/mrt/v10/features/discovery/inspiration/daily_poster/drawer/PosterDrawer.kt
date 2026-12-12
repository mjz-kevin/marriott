package com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.drawer

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.painter.ColorPainter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.dynamic_image.DynamicImage
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import com.marriott.mrt.v10.features.ncp.view.drawLefRightBottomBorder

// Constants meaning in dp
const val POSTER_DRAWER_ANCHORED_HEIGHT = 40
const val POSTER_DRAWER_DRAWABLE_HEIGHT = 200
const val POSTER_DRAWER_TRIGGER_THRESHOLD = 80
const val POSTER_DRAWER_TOTAL_HEIGHT = POSTER_DRAWER_ANCHORED_HEIGHT + POSTER_DRAWER_DRAWABLE_HEIGHT

@Composable
fun PosterDrawerUnresizable(
        url: String,
        checked: Boolean,
        onTriggerPoster: () -> Unit,
        modifier: Modifier = Modifier
) {
    Box(
            modifier = modifier
                    .clip(
                            RoundedCornerShape(
                                    bottomStart = BonvoyTheme.generalDimens.border_radius_lg,
                                    bottomEnd = BonvoyTheme.generalDimens.border_radius_lg
                            )
                    )
                    .fillMaxWidth()
                    .height(POSTER_DRAWER_TOTAL_HEIGHT.dp)
                    .clickable {
                        onTriggerPoster()
                    }
    ) {
        // blur: works on Build.VERSION.SDK_INT >= Build.VERSION_CODES.S, otherwise ignored
        DynamicImage(
                url = url,
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                modifier = Modifier
                        .fillMaxSize()
                        .blur(
                                25.dp, BlurredEdgeTreatment(RoundedCornerShape(bottomStart = 5.dp, bottomEnd = 5.dp))
                        ),
                alignment = Alignment.BottomCenter
        )
        Box(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.overlayBlur)
                        .drawLefRightBottomBorder(
                                BonvoyTheme.generalDimens.border_radius_lg, 2.dp
                        )
        ) {
            val instructionDrawable = if (checked) R.drawable.ic_checked_poster_drawer else R.drawable.ic_arrow_drop_down_poster_drawer
            val instructionText =
                    if (checked) R.string.DAILY_POSTER_CHECKED_INFO else R.string.DAILY_POSTER_INSTRUCTION
            PosterInstruction(
                    instructionDrawable = instructionDrawable,
                    instructionText = instructionText,
                    Modifier
                            .align(alignment = Alignment.BottomCenter)
                            .padding(bottom = BonvoyTheme.generalDimens.space_medium)
            )
        }
    }
}

@Composable
fun PosterDrawer(
        url: String, checked: Boolean, onTriggerPoster: () -> Unit, modifier: Modifier = Modifier
) {
    val minDelta = 0f
    val maxDelta = 200f * LocalDensity.current.density
    val thresholdDelta = 80f * LocalDensity.current.density
    val initDrawerHeightInDp = 56.dp

    var totalDraggedDeltaInPx by remember { mutableFloatStateOf(0f) }

    var isDragging by remember { mutableStateOf(false) }
    val anim = remember(isDragging) { Animatable(totalDraggedDeltaInPx) }
    LaunchedEffect(isDragging) {
        if (!isDragging) anim.animateTo(targetValue = 0f, animationSpec = tween(100))
    }
    if (!isDragging) totalDraggedDeltaInPx = anim.value

    val totalDraggedDeltaInDp = with(LocalDensity.current) { totalDraggedDeltaInPx.toDp() }

    DraggableBox(
            orientation = Orientation.Vertical,
            modifier = modifier
                    .clip(
                            RoundedCornerShape(
                                    bottomStart = BonvoyTheme.generalDimens.border_radius_lg,
                                    bottomEnd = BonvoyTheme.generalDimens.border_radius_lg
                            )
                    )
                    .fillMaxWidth()
                    .height(initDrawerHeightInDp + totalDraggedDeltaInDp)
                    .clickable {
                        onTriggerPoster()
                    },
            onDragStarted = {
                isDragging = true
            },
            onDragStopped = {
                if (totalDraggedDeltaInPx >= thresholdDelta) {
                    onTriggerPoster()
                }
                isDragging = false
            },
            onDrag = { delta ->
                totalDraggedDeltaInPx = (delta + totalDraggedDeltaInPx).coerceIn(minDelta, maxDelta)
            },
    ) {
        // blur: works on Build.VERSION.SDK_INT >= Build.VERSION_CODES.S, otherwise ignored
        DynamicImage(
                url = url,
                contentDescription = null,
                contentScale = ContentScale.FillWidth,
                loadingPainter = ColorPainter(StaticBonvoyColors.neutral_30),
                modifier = Modifier
                        .fillMaxSize()
                        .blur(
                                25.dp, BlurredEdgeTreatment(RoundedCornerShape(bottomStart = 5.dp, bottomEnd = 5.dp))
                        ),
                alignment = Alignment.BottomCenter
        )
        Box(
                Modifier
                        .fillMaxSize()
                        .background(BonvoyTheme.colors.overlayBlur)
                        .drawLefRightBottomBorder(
                                BonvoyTheme.generalDimens.border_radius_lg, 2.dp
                        )
        ) {
            val instructionDrawable = if (checked) R.drawable.ic_check_small_10 else R.drawable.ic_arrow_down
            val instructionText = if (checked) R.string.DAILY_POSTER_CHECKED_INFO else R.string.DAILY_POSTER_INSTRUCTION
            PosterInstruction(
                    instructionDrawable = instructionDrawable,
                    instructionText = instructionText,
                    Modifier
                            .align(alignment = Alignment.BottomCenter)
                            .padding(bottom = BonvoyTheme.generalDimens.space_medium)
            )
        }
    }
}

@Composable
private fun PosterInstruction(
        @DrawableRes instructionDrawable: Int, @StringRes instructionText: Int, modifier: Modifier = Modifier
) {
    Column(
            modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
                text = stringResource(instructionText),
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.SMALL,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.default_text_inverse),
        )
        Spacer(Modifier.height(BonvoyTheme.generalDimens.space_medium))
        Box(Modifier.size(BonvoyTheme.generalDimens.space_demi_xlarge)) {
            Image(
                    painter = painterResource(instructionDrawable),
                    contentDescription = null,
                    colorFilter = ColorFilter.tint(StaticBonvoyColors.default_text_inverse),
                    modifier = Modifier
                            .wrapContentSize()
                            .align(alignment = Alignment.Center)
            )
        }
    }
}

@Preview
@Composable
private fun PosterDrawerPreview() {
    BonvoyTheme {
        PosterDrawer(
                "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
                false,
                {}
        )
    }
}

@Preview
@Composable
private fun PosterDrawerUnresizablePreview() {
    BonvoyTheme {
        PosterDrawerUnresizable(
                "https://cache.marriott.com/content/dam/marriott-digital/hvmb/us-canada/en_us/banners/photos/unlimited/assets/pdt-CottageLake-2097811317-304392526585588.jpg",
                false,
                {}
        )
    }
}
