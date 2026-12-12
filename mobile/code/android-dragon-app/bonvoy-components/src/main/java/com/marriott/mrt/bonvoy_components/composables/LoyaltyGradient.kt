package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.animation.core.EaseInOut
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.theme.RawLoyaltyColors
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

enum class LoyaltyTier {
    MEMBER,
    SILVER,
    GOLD,
    PLATINUM,
    TITANIUM,
    AMBASSADOR,
}

/**
 * Aspect ratios supported by the Loyalty Gradient component.
 * The angle values come directly from the Figma spec in loyalty-gradient.md.
 */
enum class LoyaltyGradientRatio(
    val aspectRatio: Float,
    val backgroundAngleDeg: Float,
    val lightStripWidth: Float,
    val lightStripHeight: Float,
    val lightStripTopOffset: Float,
    val lightStripRightOffset: Float,
    val darkStripeWidth: Float,
    val darkStripeHeight: Float,
    val darkStripeLeftOffset: Float,
    val darkStripeTopOffset: Float,
) {
    /** 1:1 square */
    RATIO_1_1(
        aspectRatio = 1f,
        backgroundAngleDeg = 63.83f,
        lightStripWidth = 205f,
        lightStripHeight = 330f,
        lightStripTopOffset = -63.85f,
        lightStripRightOffset = -59.35f,
        darkStripeWidth = 210f,
        darkStripeHeight = 420f,
        darkStripeLeftOffset = 57.74f,
        darkStripeTopOffset = -82.26f,
    ),

    /** 1:2.5 portrait */
    RATIO_1_2_5(
        aspectRatio = 0.4f,
        backgroundAngleDeg = 78.88f,
        lightStripWidth = 205f,
        lightStripHeight = 330f,
        lightStripTopOffset = -63.85f,
        lightStripRightOffset = -59.35f,
        darkStripeWidth = 210f,
        darkStripeHeight = 420f,
        darkStripeLeftOffset = 57.74f,
        darkStripeTopOffset = -82.26f,
    ),

    /** 2:1 landscape */
    RATIO_2_1(
        aspectRatio = 2f,
        backgroundAngleDeg = 45.5f,
        lightStripWidth = 181f,
        lightStripHeight = 265f,
        lightStripTopOffset = -59.82f,
        lightStripRightOffset = -38.82f,
        darkStripeWidth = 190f,
        darkStripeHeight = 300f,
        darkStripeLeftOffset = 48.24f,
        darkStripeTopOffset = -86.76f,
    ),

    /** 4:1 wide banner */
    RATIO_4_1(
        aspectRatio = 4f,
        backgroundAngleDeg = 26.85f,
        lightStripWidth = 100f,
        lightStripHeight = 150f,
        lightStripTopOffset = -41.61f,
        lightStripRightOffset = -16.61f,
        darkStripeWidth = 158f,
        darkStripeHeight = 220f,
        darkStripeLeftOffset = 105f,
        darkStripeTopOffset = -100f,
    ),
}

private data class TierColors(
    val dark: Color,
    val mid: Color,
    val highlight: Color,
    val hasBorderStroke: Boolean,
)

private fun LoyaltyTier.tierColors(): TierColors = when (this) {
    LoyaltyTier.MEMBER -> TierColors(
        dark = RawLoyaltyColors.member_dark,
        mid = RawLoyaltyColors.member_middle,
        highlight = RawLoyaltyColors.member_light,
        hasBorderStroke = false,
    )
    LoyaltyTier.SILVER -> TierColors(
        dark = RawLoyaltyColors.silver_dark,
        mid = RawLoyaltyColors.silver_middle,
        highlight = RawLoyaltyColors.silver_light,
        hasBorderStroke = true,
    )
    LoyaltyTier.GOLD -> TierColors(
        dark = RawLoyaltyColors.gold_dark,
        mid = RawLoyaltyColors.gold_middle,
        highlight = RawLoyaltyColors.gold_light,
        hasBorderStroke = true,
    )
    LoyaltyTier.PLATINUM -> TierColors(
        dark = RawLoyaltyColors.platinum_dark,
        mid = RawLoyaltyColors.platinum_middle,
        highlight = RawLoyaltyColors.platinum_light,
        hasBorderStroke = true,
    )
    LoyaltyTier.TITANIUM -> TierColors(
        dark = RawLoyaltyColors.titanium_dark,
        mid = RawLoyaltyColors.titanium_middle,
        highlight = RawLoyaltyColors.titanium_light,
        hasBorderStroke = true,
    )
    LoyaltyTier.AMBASSADOR -> TierColors(
        dark = RawLoyaltyColors.ambassador_dark,
        mid = RawLoyaltyColors.ambassador_middle,
        highlight = RawLoyaltyColors.ambassador_light,
        hasBorderStroke = true,
    )
}

// Total idle-motion loop duration in milliseconds.
private const val IDLE_LOOP_DURATION_MS = 3750

// Alpha keyframe timestamps (ms within the loop).
private const val STATE_2_MS = 750
private const val STATE_3_MS = 1500
private const val DEFAULT_RETURN_MS = 2250

// Border start-color alpha values per spec.
private const val ALPHA_DIM = 0.3f
private const val ALPHA_FULL = 1.0f

// Figma reference canvas width (dp) used to define all strip offset values.
private const val FIGMA_REFERENCE_WIDTH_DP = 402f
private const val DEGREES_IN_HALF_CIRCLE = 180f
private const val GRADIENT_MID_STOP = 0.52f

/**
 * Loyalty Gradient component matching the Figma spec (node 3166:1931).
 *
 * Three-layer composition:
 *   1. Background: 3-stop linear gradient at the aspect-ratio-specific angle.
 *   2. Light strip: Rotated 135° rectangle, highlight color at 70% → transparent.
 *   3. Dark stripe: Rotated -45° rectangle, mid color → transparent.
 *
 * All layers are clipped to the component bounds. For non-Member tiers the strip
 * borders animate with an idle-motion pulse: dark border brightens first (at 750ms),
 * then the light border brightens (at 1500ms), then both hold dim until the loop
 * restarts at 3750ms.
 *
 * Strip positions are specified in Figma dp on a 402dp-wide reference canvas and
 * are scaled proportionally to the actual rendered width so the visual layout
 * remains consistent regardless of device width or container size.
 */
@Composable
fun LoyaltyGradient(
    tier: LoyaltyTier,
    modifier: Modifier = Modifier,
    ratio: LoyaltyGradientRatio = LoyaltyGradientRatio.RATIO_1_1,
    content: @Composable BoxScope.() -> Unit = {},
) {
    val colors = tier.tierColors()

    val darkBorderAlpha: Float
    val lightBorderAlpha: Float

    if (colors.hasBorderStroke) {
        val transition = rememberInfiniteTransition(label = "loyaltyGradientBorderPulse")

        // Dark border: dim → full at 750ms → dim at 1500ms → hold dim until 3750ms
        val animatedDarkAlpha by transition.animateFloat(
            initialValue = ALPHA_DIM,
            targetValue = ALPHA_DIM,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = IDLE_LOOP_DURATION_MS
                    ALPHA_DIM at 0 using EaseInOut
                    ALPHA_FULL at STATE_2_MS using EaseInOut
                    ALPHA_DIM at STATE_3_MS using EaseInOut
                    ALPHA_DIM at IDLE_LOOP_DURATION_MS using EaseInOut
                },
                repeatMode = RepeatMode.Restart,
            ),
            label = "darkBorderAlpha",
        )

        // Light border: dim → hold dim at 750ms → full at 1500ms → dim at 2250ms → hold dim until 3750ms
        val animatedLightAlpha by transition.animateFloat(
            initialValue = ALPHA_DIM,
            targetValue = ALPHA_DIM,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = IDLE_LOOP_DURATION_MS
                    ALPHA_DIM at 0 using EaseInOut
                    ALPHA_DIM at STATE_2_MS using EaseInOut
                    ALPHA_FULL at STATE_3_MS using EaseInOut
                    ALPHA_DIM at DEFAULT_RETURN_MS using EaseInOut
                    ALPHA_DIM at IDLE_LOOP_DURATION_MS using EaseInOut
                },
                repeatMode = RepeatMode.Restart,
            ),
            label = "lightBorderAlpha",
        )

        darkBorderAlpha = animatedDarkAlpha
        lightBorderAlpha = animatedLightAlpha
    } else {
        darkBorderAlpha = ALPHA_DIM
        lightBorderAlpha = ALPHA_DIM
    }

    Box(
        modifier = modifier.drawWithContent {
            clipRect {
                drawBackground(colors, ratio)
                drawLightStrip(colors, ratio, lightBorderAlpha)
                drawDarkStripe(colors, ratio, darkBorderAlpha)
            }
            drawContent()
        },
        content = content,
    )
}

/**
 * Layer 1: background gradient using the 3-stop tier token and the ratio-specific angle.
 *
 * The spec angle is a CSS `linear-gradient` angle (0° = upward, 90° = rightward, clockwise).
 * The gradient flows from dark (0%) at the bottom-left toward highlight (100%) at the top-right.
 * In Y-down canvas coordinates the "to" direction vector is (sin θ, −cos θ), so the dark start
 * sits in the opposite direction at (−sin θ, +cos θ) from the centre. Start and end are offset
 * symmetrically so every corner of the component lies within the [0%, 100%] interval.
 */
private fun DrawScope.drawBackground(colors: TierColors, ratio: LoyaltyGradientRatio) {
    val theta = ratio.backgroundAngleDeg * (PI / DEGREES_IN_HALF_CIRCLE).toFloat()
    val sinT = sin(theta)
    val cosT = cos(theta)
    // Gradient line half-length: ensures all four corners fall within the start→end range.
    val halfLen = (abs(size.width * sinT) + abs(size.height * cosT)) / 2f
    val cx = size.width / 2f
    val cy = size.height / 2f
    // Dark (0%) is at the bottom-left; highlight (100%) is at the top-right.
    // The "to" direction is (sinT, −cosT); the start is in the opposite direction.
    val start = Offset(cx - halfLen * sinT, cy + halfLen * cosT)
    val end = Offset(cx + halfLen * sinT, cy - halfLen * cosT)
    drawRect(
        brush = Brush.linearGradient(
            colorStops = arrayOf(
                0.00f to colors.dark,
                GRADIENT_MID_STOP to colors.mid,
                1.00f to colors.highlight,
            ),
            start = start,
            end = end,
        ),
        size = size,
    )
}

/**
 * Layer 2: light strip — rotated 135°, positioned at top-right.
 * Fill: highlight at 70% opacity fading to transparent (top-to-bottom in unrotated space).
 * Stroke: white [borderAlpha] → transparent, drawn in unrotated space before rotation
 * (skipped for Member). The [borderAlpha] is animated externally by the idle-motion pulse.
 *
 * All dp offset values from the spec are defined on a 402dp reference canvas and are
 * scaled proportionally to the actual rendered width so the strip positions stay
 * consistent at any device or container size.
 */
private fun DrawScope.drawLightStrip(
    colors: TierColors,
    ratio: LoyaltyGradientRatio,
    borderAlpha: Float,
) {
    val density = this.density
    val scale = size.width / (FIGMA_REFERENCE_WIDTH_DP * density)
    val stripW = ratio.lightStripWidth * density * scale
    val stripH = ratio.lightStripHeight * density * scale
    // Anchor: top-right of the component, then offset by the spec values (scaled to actual width)
    val pivotX = size.width - ratio.lightStripRightOffset * density * scale - stripW / 2f
    val pivotY = ratio.lightStripTopOffset * density * scale + stripH / 2f
    val topLeft = Offset(pivotX - stripW / 2f, pivotY - stripH / 2f)
    val rectSize = Size(stripW, stripH)
    val borderBrush = Brush.linearGradient(
        colorStops = arrayOf(
            0f to Color.White.copy(alpha = borderAlpha),
            1f to Color.White.copy(alpha = 0f),
        ),
        start = topLeft,
        end = Offset(topLeft.x, topLeft.y + stripH),
    )

    withTransform({
        rotate(degrees = 135f, pivot = Offset(pivotX, pivotY))
    }) {
        drawRect(
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0f to colors.highlight.copy(alpha = 0.70f),
                    1f to colors.highlight.copy(alpha = 0f),
                ),
                start = topLeft,
                end = Offset(topLeft.x, topLeft.y + stripH),
            ),
            topLeft = topLeft,
            size = rectSize,
        )
        if (colors.hasBorderStroke) {
            drawRect(
                brush = borderBrush,
                topLeft = topLeft,
                size = rectSize,
                style = Stroke(width = density),
            )
        }
    }
}

/**
 * Layer 3: dark stripe — rotated -45°, positioned at bottom-left.
 * Fill: mid color fading to transparent (top-to-bottom in unrotated space).
 * Stroke: white [borderAlpha] → transparent, drawn in unrotated space before rotation
 * (skipped for Member). The [borderAlpha] is animated externally by the idle-motion pulse.
 *
 * All dp offset values from the spec are defined on a 402dp reference canvas and are
 * scaled proportionally to the actual rendered width so the stripe positions stay
 * consistent at any device or container size.
 */
private fun DrawScope.drawDarkStripe(
    colors: TierColors,
    ratio: LoyaltyGradientRatio,
    borderAlpha: Float,
) {
    val density = this.density
    val scale = size.width / (FIGMA_REFERENCE_WIDTH_DP * density)
    val stripeW = ratio.darkStripeWidth * density * scale
    val stripeH = ratio.darkStripeHeight * density * scale
    val pivotX = ratio.darkStripeLeftOffset * density * scale + stripeW / 2f
    val pivotY = ratio.darkStripeTopOffset * density * scale + stripeH / 2f
    val topLeft = Offset(pivotX - stripeW / 2f, pivotY - stripeH / 2f)
    val rectSize = Size(stripeW, stripeH)
    val borderBrush = Brush.linearGradient(
        colorStops = arrayOf(
            0f to Color.White.copy(alpha = borderAlpha),
            1f to Color.White.copy(alpha = 0f),
        ),
        start = topLeft,
        end = Offset(topLeft.x, topLeft.y + stripeH),
    )

    withTransform({
        rotate(degrees = -45f, pivot = Offset(pivotX, pivotY))
    }) {
        drawRect(
            brush = Brush.linearGradient(
                colorStops = arrayOf(
                    0f to colors.mid.copy(alpha = 1f),
                    1f to colors.mid.copy(alpha = 0f),
                ),
                start = topLeft,
                end = Offset(topLeft.x, topLeft.y + stripeH),
            ),
            topLeft = topLeft,
            size = rectSize,
        )
        if (colors.hasBorderStroke) {
            drawRect(
                brush = borderBrush,
                topLeft = topLeft,
                size = rectSize,
                style = Stroke(width = density),
            )
        }
    }
}

@Preview(name = "Silver 2:1", showBackground = true)
@Composable
private fun LoyaltyGradientSilver2Preview() {
    LoyaltyGradient(
        tier = LoyaltyTier.SILVER,
        ratio = LoyaltyGradientRatio.RATIO_2_1,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(2f),
    )
}

@Preview(name = "Silver 1:1", showBackground = true)
@Composable
private fun LoyaltyGradientSilverPreview() {
    LoyaltyGradient(
        tier = LoyaltyTier.SILVER,
        ratio = LoyaltyGradientRatio.RATIO_1_1,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
    )
}

@Preview(name = "Member 1:1", showBackground = true)
@Composable
private fun LoyaltyGradientMemberPreview() {
    LoyaltyGradient(
        tier = LoyaltyTier.MEMBER,
        ratio = LoyaltyGradientRatio.RATIO_1_1,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
    )
}

@Preview(name = "Gold 1:1", showBackground = true)
@Composable
private fun LoyaltyGradientGoldPreview() {
    LoyaltyGradient(
        tier = LoyaltyTier.GOLD,
        ratio = LoyaltyGradientRatio.RATIO_1_1,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
    )
}

@Preview(name = "Platinum 1:1", showBackground = true)
@Composable
private fun LoyaltyGradientPlatinumPreview() {
    LoyaltyGradient(
        tier = LoyaltyTier.PLATINUM,
        ratio = LoyaltyGradientRatio.RATIO_1_1,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
    )
}

@Preview(name = "Titanium 1:1", showBackground = true)
@Composable
private fun LoyaltyGradientTitaniumPreview() {
    LoyaltyGradient(
        tier = LoyaltyTier.TITANIUM,
        ratio = LoyaltyGradientRatio.RATIO_1_1,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
    )
}

@Preview(name = "Ambassador 1:1", showBackground = true)
@Composable
private fun LoyaltyGradientAmbassadorPreview() {
    LoyaltyGradient(
        tier = LoyaltyTier.AMBASSADOR,
        ratio = LoyaltyGradientRatio.RATIO_1_1,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
    )
}

@Preview(name = "Silver 1:2.5 portrait", showBackground = true)
@Composable
private fun LoyaltyGradientSilverPortraitPreview() {
    LoyaltyGradient(
        tier = LoyaltyTier.SILVER,
        ratio = LoyaltyGradientRatio.RATIO_1_2_5,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(LoyaltyGradientRatio.RATIO_1_2_5.aspectRatio),
    )
}

@Preview(name = "Silver 4:1 banner", showBackground = true)
@Composable
private fun LoyaltyGradientSilverBannerPreview() {
    LoyaltyGradient(
        tier = LoyaltyTier.SILVER,
        ratio = LoyaltyGradientRatio.RATIO_4_1,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(LoyaltyGradientRatio.RATIO_4_1.aspectRatio),
    )
}
