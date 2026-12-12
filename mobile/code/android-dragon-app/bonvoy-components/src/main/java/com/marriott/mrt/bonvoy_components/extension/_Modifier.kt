package com.marriott.mrt.bonvoy_components.extension

import android.graphics.BlurMaskFilter
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.toRect
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Paint
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawOutline
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChange
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.Velocity
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.colors
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors
import kotlinx.coroutines.coroutineScope

@Composable
fun Modifier.applyIf(
    condition: Boolean,
    elseBlock: @Composable (Modifier.() -> Modifier)? = null,
    block: @Composable Modifier.() -> Modifier
): Modifier {
    return if (condition) {
        block(this)
    } else if (elseBlock != null) {
        elseBlock(this)
    } else {
        this
    }
}

fun Modifier.isVisible(onVisibilityChanged: (Boolean) -> Unit) = composed {
    var isVisible by remember { mutableStateOf(false) }

    LaunchedEffect(isVisible) { onVisibilityChanged.invoke(isVisible) }

    this.onGloballyPositioned { layoutCoordinates ->
        isVisible = layoutCoordinates.parentLayoutCoordinates?.let {
            val parentBounds = it.boundsInWindow()
            val childBounds = layoutCoordinates.boundsInWindow()
            parentBounds.overlaps(childBounds)
        } ?: false
    }
}

fun Modifier.negativeHorizontalPadding(padding: Dp) = this.layout { measurable, constraints ->
    val placeable =
        measurable.measure(constraints.copy(maxWidth = constraints.maxWidth + 2 * padding.roundToPx()))
    layout(placeable.width, placeable.height) {
        placeable.place(0, 0)
    }
}

fun Modifier.noRippleClickable(onClick: () -> Unit): Modifier = composed {
    clickable(
        interactionSource = remember { MutableInteractionSource() },
        indication = null,
        onClick = onClick,
    )
}

private val DROP_SHADOW_COLOR = Color.Black.copy(alpha = 0.07f)

/**
 * Adds a drop shadow effect to the modified component.
 *
 * This modifier draws a shadow behind the component using the specified shape, color, and blur parameters.
 * The shadow can be offset in both X and Y directions to create depth effects.  This was created
 * because the built-in shadow modifier in Jetpack Compose does not support offsets.
 *
 * @param shape The shape of the shadow. This should match the shape of the component being modified.
 * @param color The color of the shadow. Defaults to black with 7% opacity.
 * @param offsetX The horizontal offset of the shadow. Positive values shift the shadow to the right. Defaults to 0.dp.
 * @param offsetY The vertical offset of the shadow. Positive values shift the shadow downward. Defaults to 4.dp.
 * @param blur The blur radius of the shadow. Larger values create a softer shadow. Defaults to 4.dp.
 * @return A [Modifier] with the drop shadow effect applied.
 */
fun Modifier.dropShadow(
    shape: Shape,
    color: Color = DROP_SHADOW_COLOR,
    offsetX: Dp = 0.dp,
    offsetY: Dp = 4.dp,
    blur: Dp = 4.dp,
) = this.drawBehind {
    val shadowColor = color.toArgb()
    val transparentColor = color.copy(alpha = 0f).toArgb()

    drawIntoCanvas { canvas ->
        val paint = Paint()
        val frameworkPaint = paint.asFrameworkPaint()
        frameworkPaint.color = transparentColor

        frameworkPaint.setShadowLayer(
            blur.toPx(),
            offsetX.toPx(),
            offsetY.toPx(),
            shadowColor
        )

        val outline = shape.createOutline(size, layoutDirection, this)
        canvas.drawOutline(
            outline = outline,
            paint = paint
        )
    }
}

/**
 * Takes in a modifier and makes the composable clickable if the onClick pass in is not null
 *
 * This allows reusable components to be flexible on whether or not to add clickable functionality
 * and reduces usages of this specific code block around the codebase
 *
 * @param onClick nullable callback passed into the clickable modifier
 *
 * @return a [Modifier] with clickable applied if onClick is not null
 */
fun Modifier.clickableIfNotNull(
    onClick: (() -> Unit)?
): Modifier = if (onClick != null) {
    this.clickable(onClick = onClick)
} else {
    this
}

fun Modifier.interceptAllTouch(): Modifier =
    pointerInput(Unit) {
        coroutineScope {
            detectTapGestures()
        }
    }

/**
 * @param color The color of the shadow (default: black)
 * @param borderRadius The radius for rounded corners of the shadow (default: 0.dp, meaning sharp corners)
 * @param blurRadius The blur radius of the shadow (controls how soft the shadow edges are, default: 0.dp)
 * @param offsetY The vertical offset of the shadow (positive = shadow below the element, default: 0.dp)
 * @param offsetX The horizontal offset of the shadow (positive = shadow to the right of the element, default: 0.dp)
 * @param spread The spread size of the shadow (expands or contracts the shadow area, default: 0.dp)
 */
fun Modifier.shadow(
    color: Color = Color.Black,
    borderRadius: Dp = 0.dp,
    blurRadius: Dp = 0.dp,
    offsetY: Dp = 0.dp,
    offsetX: Dp = 0.dp,
    spread: Dp = 0f.dp,
) = composed {
    val density = LocalDensity.current

    val paint = remember(blurRadius, color) {
        Paint().apply {
            asFrameworkPaint().apply {
                if (blurRadius != 0.dp) {
                    this.maskFilter = with(density) {
                        (BlurMaskFilter(blurRadius.toPx(), BlurMaskFilter.Blur.NORMAL))
                    }
                    this.color = color.toArgb()
                }
            }
        }
    }

    drawBehind {
        drawIntoCanvas {
            val spreadPixel = spread.toPx()
            val leftPixel = 0f - spreadPixel + offsetX.toPx()
            val topPixel = 0f - spreadPixel + offsetY.toPx()
            val rightPixel = size.width + spreadPixel + offsetX.toPx()
            val bottomPixel = size.height + spreadPixel + offsetY.toPx()

            it.drawRoundRect(
                left = leftPixel,
                top = topPixel,
                right = rightPixel,
                bottom = bottomPixel,
                radiusX = borderRadius.toPx(),
                radiusY = borderRadius.toPx(),
                paint = paint,
            )
        }
    }
}

fun Modifier.shadow02(
    borderRadius: Dp = 0.dp,
    color: Color? = null
) = composed {
    shadow(
        offsetY = 4.dp,
        blurRadius = 20.dp,
        borderRadius = borderRadius,
        color = color ?: colors.shadow02,
    )
}

fun Modifier.reduceHeight(reduceHeight: Dp) =
    layout { measurable, constraints ->
        val placeable = measurable.measure(constraints)

        layout(placeable.width, placeable.height - reduceHeight.roundToPx()) {
            placeable.placeRelative(0, 0)
        }
    }

fun Modifier.blendMode(mode: BlendMode) =
    drawWithCache {
        val paint = Paint().apply { blendMode = mode }

        onDrawWithContent {
            drawIntoCanvas { canvas ->
                canvas.saveLayer(size.toRect(), paint)
                drawContent()
                canvas.restore()
            }
        }
    }

/**
 * Dashed rounded border, with native dashPathEffect
 * @param dashColor dash color
 * @param strokeWidth control thickness of dashed border
 * @param dashLength length of each dash
 * @param gapLength gap between dashes
 * @param cornerRadius radius of corner
 * @param cap control how would each end of every dash looks like：Round=round，Butt=flat
 */
@Composable
fun Modifier.dashedRoundBorder(
    dashColor: Color = StaticBonvoyColors.neutral_30,
    strokeWidth: Dp = 1.dp,
    dashLength: Dp = 2.dp,
    gapLength: Dp = 6.dp,
    cornerRadius: Dp = BonvoyTheme.generalDimens.border_radius_xs,
    cap: StrokeCap = StrokeCap.Butt
): Modifier {
    val density = LocalDensity.current
    return this.drawBehind {
        val strokeW = density.run { strokeWidth.toPx() }
        val dashPx = density.run { dashLength.toPx() }
        val gapPx = density.run { gapLength.toPx() }
        val radiusPx = density.run { cornerRadius.toPx() }

        // dash & gap loop
        val dashEffect = PathEffect.dashPathEffect(
            intervals = floatArrayOf(dashPx, gapPx),
            phase = 0f // need animation: change it
        )

        drawRoundRect(
            color = dashColor,
            cornerRadius = CornerRadius(radiusPx),
            style = Stroke(
                width = strokeW,
                pathEffect = dashEffect,
                cap = cap
            )
        )
    }
}

/**
 * Consume the remaining horizontal scroll to prevent
 * it from being passed to parent components such as HorizontalPager.
 */
private object HorizontalNestedScrollConsumer : NestedScrollConnection {
    override fun onPostScroll(
        consumed: Offset,
        available: Offset,
        source: NestedScrollSource,
    ): Offset = Offset(available.x, 0f)

    override suspend fun onPostFling(
        consumed: Velocity,
        available: Velocity,
    ): Velocity = Velocity(available.x, 0f)
}

fun Modifier.consumeHorizontalNestedScroll(): Modifier =
    nestedScroll(HorizontalNestedScrollConsumer)

fun Modifier.consumePointerChangesWhen(enabled: Boolean): Modifier =
    pointerInput(enabled) {
        if (!enabled) return@pointerInput
        awaitPointerEventScope {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Main)
                event.changes.forEach { change ->
                    if (change.pressed && change.positionChange() != Offset.Zero) {
                        change.consume()
                    }
                }
            }
        }
    }
