package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.extension.applyIf
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import kotlin.math.cos
import kotlin.math.sin

/**
 * Creates a SkeletonLoader using a generic [Box] with Marriott-themed background
 * and the [skeletonLoaderBrush] to produce the shimmer effect. The understanding is
 * that the entire [SkeletonLoader] composable is hidden (or removed from view)
 *
 * @param modifier optional [Modifier]
 * @param showLoading whether the skeleton loader should be shown
 */
@Composable
fun SkeletonLoader(modifier: Modifier = Modifier, cornerRadius: Dp? = null, showLoading: Boolean = true) {
    SkeletonLoaderBase(modifier, if (cornerRadius == null) null else RoundedCornerShape(cornerRadius), showLoading)
}

@Composable
fun SkeletonLoaderBase(modifier: Modifier = Modifier, shape: Shape? = null, showLoading: Boolean = true) {
    if (showLoading) {
        Box(
                modifier = modifier
                        .applyIf(shape != null) {
                            clip(shape!!)
                        }
                        .background(colors.skeletonBackground)
                        .background(brush = skeletonLoaderBrush())
        )
    }
}

/**
 * Utility method to create a text-specific [SkeletonLoader] with specific dimensions allowed and
 * fully rounded corners
 *
 * @param modifier optional [Modifier]
 * @param size a [SkeletonSize] enum to signify text size, affects the height of the loader
 * @param length a [SkeletonLength] enum to signify the length of the loader, as a fraction of the
 * constrained width
 * @param showLoading whether the skeleton loader should be shown
 */
@Composable
fun SkeletonLoaderText(
        modifier: Modifier = Modifier, size: SkeletonSize = SkeletonSize.MEDIUM,
        length: SkeletonLength = SkeletonLength.FULL, showLoading: Boolean = true
) {
    SkeletonLoader(
            modifier = modifier
                    .clip(RoundedCornerShape(100))
                    .height(size.height)
                    .fillMaxWidth(length.fraction),
            showLoading = showLoading
    )
}

/**
 * Utility method to create a custom component [SkeletonLoader] which only requires a specific
 * rounded corner size.
 *
 * @param modifier optional [Modifier]
 * @param showLoading whether the skeleton loader should be shown
 */
@Composable
fun SkeletonLoaderCustom(modifier: Modifier = Modifier, showLoading: Boolean = true) {
    SkeletonLoader(modifier = modifier, cornerRadius = generalDimens.border_radius_m, showLoading = showLoading)
}

enum class SkeletonSize(val height: Dp) {
    LARGE(24.dp),
    MEDIUM(12.dp),
    SMALL(8.dp)
}

enum class SkeletonLength(val fraction: Float) {
    EIGHTH(.125f),
    QUARTER(.25f),
    HALF(.5f),
    THREE_QUARTERS(.75f),
    FULL(1f),
    NONE(0f)
}

/**
 * Returns a Marriott-themed gradient [Brush] that can be applied
 * to any background. Primarily used in part with the [SkeletonLoader]
 * to produce the full loading effect.
 */
@Composable
fun skeletonLoaderBrush(): Brush {
    val shimmerColors = listOf(
            colors.skeletonShimmer.copy(alpha = 0f),
            colors.skeletonShimmer.copy(
                    alpha = if (BonvoyTheme.darkTheme) .4f else .76f
            ),
            colors.skeletonShimmer.copy(alpha = 0f)
    )

    /**
     * The values below took some trial and error to arrive at since the dimensions in figma
     * did not translate directly. The basic approach is a linear gradient, but the values
     * have been modified to account for animating before and after the bounds of the container.
     * Additional buffer was needed so the edge of the gradient could not be seen when the
     * containing box was very tall as the gradient itself extends to match the container's
     * height.
     *
     */
    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    val screenWidth = LocalContext.current.resources.displayMetrics.widthPixels.toFloat()
    val shimmerWidthBuffer =
            LocalContext.current.resources.displayMetrics.heightPixels.toFloat()
    val shimmerWidth = with(LocalDensity.current) { 184.dp.toPx() }
    val shimmerHeight = with(LocalDensity.current) { 360.dp.toPx() }

    val translateAnimation = transition.animateFloat(
            initialValue = -shimmerWidthBuffer,
            targetValue = screenWidth,
            animationSpec = infiniteRepeatable(
                    animation = tween(
                            durationMillis = ((screenWidth + (shimmerWidth * 2)) / 2.2f).toInt(),
                            delayMillis = 1500, easing = LinearEasing
                    ), repeatMode = RepeatMode.Restart
            ), label = "shimmer"
    )

    val (startOffset, endOffset) = calculateGradientOffsets(screenWidth, shimmerHeight, translateAnimation.value
    )
    return Brush.linearGradient(
            colors = shimmerColors,
            start = startOffset,
            end = endOffset
    )
}

/**
 * Given an angle and a desired size, calculate the start and end offset to apply to a
 * LinearGradient, modified by an animationModifier to account for moving the gradient
 * horizontally
 *
 * @param width the width of the desired shimmer effect which affects the sharpness
 * @param height the height
 */
private fun calculateGradientOffsets(width: Float, height: Float, animationModifier: Float = 0f
): Pair<Offset, Offset> {
    val angleRadians = Math.toRadians(-26.43)

    val x = cos(angleRadians)
    val y = sin(angleRadians)

    val start = Offset(animationModifier, 0f)
    val end = Offset(animationModifier + (x * width).toFloat(), (y * height).toFloat())


    return Pair(start, end)
}

@Preview
@Composable
internal fun SkeletonLoaderPreviewLight() {
    BonvoyTheme {
        Column(
                modifier = Modifier
                        .fillMaxWidth()
                        .background(color = colors.contentBackground)
                        .verticalScroll(rememberScrollState())
        ) {
            SkeletonLoaderPreview()
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun SkeletonLoaderPreviewDark() {
    SkeletonLoaderPreviewLight()
}

@Composable
internal fun SkeletonLoaderPreview() {
    var showShimmer by remember { mutableStateOf(true) }

    Column(modifier = Modifier.fillMaxSize()) {
        PrimaryButton(label = "Toggle Skeleton Loader", type=PrimaryButton.Type.SMALL, modifier = Modifier.padding(bottom = 10.dp)) { showShimmer = !showShimmer }
        Text(text = "Large Text, 5 Lengths", type = Text.Type.LABEL, textSize = Text.Size.SMALL)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.LARGE, length = SkeletonLength.FULL, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.LARGE, length = SkeletonLength.THREE_QUARTERS, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.LARGE, length = SkeletonLength.HALF, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.LARGE, length = SkeletonLength.QUARTER, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.LARGE, length = SkeletonLength.EIGHTH, showShimmer)
        Text(text = "Medium Text, 5 Lengths", type = Text.Type.LABEL, textSize = Text.Size.SMALL)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.MEDIUM, length = SkeletonLength.FULL, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.MEDIUM, length = SkeletonLength.THREE_QUARTERS, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.MEDIUM, length = SkeletonLength.HALF, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.MEDIUM, length = SkeletonLength.QUARTER, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.MEDIUM, length = SkeletonLength.EIGHTH, showShimmer)
        Text(text = "Small Text, 5 Lengths", type = Text.Type.LABEL, textSize = Text.Size.SMALL)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.SMALL, length = SkeletonLength.FULL, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.SMALL, length = SkeletonLength.THREE_QUARTERS, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.SMALL, length = SkeletonLength.HALF, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.SMALL, length = SkeletonLength.QUARTER, showShimmer)
        SkeletonLoaderText(Modifier.padding(bottom=4.dp), size = SkeletonSize.SMALL, length = SkeletonLength.EIGHTH, showShimmer)
        Text(text = "Custom Component", type = Text.Type.LABEL, textSize = Text.Size.SMALL)
        SkeletonLoaderCustom(Modifier.size(360.dp, 200.dp), showShimmer)
        Text(text = "General Fill", type = Text.Type.LABEL, textSize = Text.Size.SMALL)
        SkeletonLoader(Modifier.size(200.dp, 200.dp), null, showShimmer)
        SkeletonLoader(Modifier.size(20.dp, 20.dp), 10.dp, showShimmer)
    }
}