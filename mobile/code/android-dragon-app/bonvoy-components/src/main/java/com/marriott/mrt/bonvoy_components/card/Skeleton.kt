package com.marriott.mrt.bonvoy_components.card

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.semantics.clearAndSetSemantics
import com.google.android.material.math.MathUtils.lerp
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyColors
import com.marriott.mrt.bonvoy_components.theme.LocalBonvoyGeneralDimens
import kotlin.math.cos
import kotlin.math.sin

private const val shimmerWidthFraction = .5f
private const val shimmerDurationMillis = 750
private const val shimmerDelayMillis = 2000
private const val shimmerAngleDegrees = 340f
private const val startComponentFraction = .5f
private const val endComponentFraction = 1.5f

/**
 * Displays a placeholder skeleton UI with a shimmering animation.
 * Typically used to indicate loading content. The underlying surface clears semantics.
 *
 * @param modifier Modifier for layout adjustments.
 * @param shape Defines the outline shape of the skeleton.
 * @param backgroundColor The solid background color onto which the shimmer effect is drawn.
 */
@Composable
fun Skeleton(
        modifier: Modifier = Modifier,
        shape: Shape = RoundedCornerShape(
                LocalBonvoyGeneralDimens.current.border_radius_card_default
        ),
        backgroundColor: Color = LocalBonvoyColors.current.cardBorderDefault,
) {
    Surface(
            modifier = modifier.clearAndSetSemantics {},
            shape = shape,
            color = backgroundColor,
    ) {
        Box(
                modifier = Modifier
                        .fillMaxSize()
                        .shimmerBackground(
                                shape = shape,
                                shimmerColor = LocalBonvoyColors.current.shimmerColor,
                                shimmerWidthFraction = shimmerWidthFraction,
                                shimmerDurationMillis = shimmerDurationMillis,
                                delayMillis = shimmerDelayMillis,
                                shimmerAngleDegrees = shimmerAngleDegrees
                        )
        )
    }
}

/**
 * Applies an animated shimmer effect over the content of the modified element,
 * clipped to the specified shape.
 *
 * @param shape Shape used to clip the shimmer effect.
 * @param shimmerColor Color of the animated shimmer highlight band.
 * @param shimmerWidthFraction Width of the shimmer band as a fraction of the component's width.
 * @param shimmerDurationMillis Duration of one shimmer pass in milliseconds.
 * @param shimmerAngleDegrees Angle of the shimmer gradient and its diagonal movement.
 * @param delayMillis Delay between the end of one shimmer animation cycle and the start of the next.
 * @return A Modifier instance that draws the shimmer effect.
 */
fun Modifier.shimmerBackground(
        shape: Shape,
        shimmerColor: Color,
        shimmerWidthFraction: Float,
        shimmerDurationMillis: Int,
        shimmerAngleDegrees: Float,
        delayMillis: Int,
): Modifier = composed {
    val transition = rememberInfiniteTransition(label = "shimmerTransition")
    val totalDuration = shimmerDurationMillis + delayMillis

    // Animation progress: 0f (start) to 1f (end of shimmer pass) over shimmerDurationMillis,
    // then stays at 1f during the delayMillis pause.
    val progress by transition.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                    animation = keyframes {
                        durationMillis = totalDuration
                        0f at 0 using LinearEasing // Start shimmer
                        1f at shimmerDurationMillis using LinearEasing // End shimmer
                        1f at totalDuration // Hold during delay
                    },
                    repeatMode = RepeatMode.Restart
            ),
            label = "shimmerProgress"
    )

    this
            .clip(shape)
            .drawWithContent {
                // Draw the original content first
                drawContent()

                val componentWidth = size.width
                val componentHeight = size.height

                // Avoid calculations if component has no size
                if (componentWidth <= 0f || componentHeight <= 0f) return@drawWithContent

                val shimmerBandWidthPx = componentWidth * shimmerWidthFraction

                // Calculate the shimmer band's start and end position based on progress
                // The path extends beyond the component bounds to ensure smooth entry/exit
                val startX = -componentWidth * startComponentFraction
                val startY = -componentHeight * startComponentFraction
                val endX = componentWidth * endComponentFraction
                val endY = componentHeight * endComponentFraction

                val currentX = lerp(startX, endX, progress)
                val currentY = lerp(startY, endY, progress)

                // Calculate gradient offsets based on angle and band width
                val angleRad = Math
                        .toRadians(shimmerAngleDegrees.toDouble())
                        .toFloat()
                val dx = cos(angleRad) * shimmerBandWidthPx / 2f
                val dy = sin(angleRad) * shimmerBandWidthPx / 2f

                val gradientStartX = currentX - dx
                val gradientStartY = currentY - dy
                val gradientEndX = currentX + dx
                val gradientEndY = currentY + dy

                // Define the linear gradient for the shimmer band
                val shimmerGradient = Brush.linearGradient(
                        colors = listOf(
                                Color.Transparent,
                                shimmerColor,
                                Color.Transparent
                        ),
                        start = Offset(gradientStartX, gradientStartY),
                        end = Offset(gradientEndX, gradientEndY)
                )
                // Draw the shimmer gradient rectangle over the content
                // clipRect ensures it doesn't draw outside the component bounds
                clipRect {
                    drawRect(
                            brush = shimmerGradient,
                            size = size
                    )
                }
            }
}
