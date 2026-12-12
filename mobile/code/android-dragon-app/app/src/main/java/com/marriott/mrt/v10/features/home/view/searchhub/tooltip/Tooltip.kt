package com.marriott.mrt.v10.features.home.view.searchhub.tooltip

import android.graphics.Rect
import android.view.View
import androidx.compose.animation.core.MutableTransitionState
import androidx.compose.animation.core.Transition
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.rememberTransition
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.sizeIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import kotlin.math.roundToInt

/**
 * How to use it?
 * Just need to put the composable that need to show a coach top in anchor parameter.
 * And design your own tip content in the content parameter.
 * caretRecommendedHorizontalOffset: is only a recommended value, since it the anchor is too close
 * to the edge of the screen, there may be not enough space for the caret to be positioned aligning
 * against the anchor. In order for the caret to be positioned at the right spot, in such extreme
 * cases, the horizontal padding may be adjusted. Also, we will always keep the caret visible on
 * the screen, so if the anchor is too close to the edge of the screen, there may be not enough space
 * for the caret to algin exactly against the center of anchor.
 * coachTipStretchingSideMargin: since we will move the whole popup with an offset, so we might move
 * it too close to the edge of the screen, in this case there is a limit set up, so there is always
 * a margin on the stretching side of the popup.
 *
 * Note: onAnchorMoved callback will be called multiple times if the anchor's position keeps changing.
 * The boolean parameter: true means the center of anchor is in the visible window, false otherwise.
 */

@Composable
fun Tooltip(
    anchor: @Composable () -> Unit,
    isShowingTip: Boolean = false,
    caretRecommendedHorizontalOffset: Dp = 16.dp,
    tooltipVerticalOffset: Dp = 12.dp,
    tooltipStretchingSideMargin: Dp = 16.dp,
    onAnchorMoved: (Boolean) -> Unit = {},
    content: @Composable () -> Unit = {}
) {
    AnimatedTooltip(
        anchor,
        isShowingTip,
        caretRecommendedHorizontalOffset,
        tooltipVerticalOffset,
        tooltipStretchingSideMargin,
        onAnchorMoved,
        content
    )
}

@Composable
private fun AnimatedTooltip(
    anchor: @Composable () -> Unit,
    isShowingTip: Boolean = false,
    caretRecommendedHorizontalOffset: Dp = 16.dp,
    tooltipVerticalOffset: Dp = 12.dp,
    tooltipStretchingSideMargin: Dp = 16.dp,
    onAnchorMoved: (Boolean) -> Unit = {},
    content: @Composable () -> Unit = {}
) {
    val transitionState = remember { MutableTransitionState(false) }
    val transition = rememberTransition(transitionState)
    LaunchedEffect(isShowingTip) {
        // need to change the state at the end of composition, so put it here
        transitionState.targetState = isShowingTip
    }

    val properties = remember {
        PopupProperties(
            focusable = false,
            dismissOnBackPress = false,
            dismissOnClickOutside = true,
            clippingEnabled = false,
            usePlatformDefaultWidth = true
        )
    }

    val bgColor = BonvoyTheme.colors.messageBackground
    val caret = remember { Caret(color = bgColor) }

    val view = LocalView.current.rootView
    var popupPosConfig by remember { mutableStateOf(PopupPositionConfig()) }

    val caretWidthPx = with(LocalDensity.current) {
        caret.width.roundToPx()
    }
    val caretRecommendedHorizontalOffsetPx = with(LocalDensity.current) {
        caretRecommendedHorizontalOffset.roundToPx()
    }
    val caretVerticalOffsetPx = with(LocalDensity.current) {
        tooltipVerticalOffset.roundToPx()
    }
    val coachTipStretchingSideMarginPx =
        with(LocalDensity.current) { tooltipStretchingSideMargin.roundToPx() }

    Box(modifier = Modifier.onGloballyPositioned { layoutCoord ->
        popupPosConfig = calculatePositionConfig(
            view, layoutCoord, caretWidthPx,
            caretRecommendedHorizontalOffsetPx, caretVerticalOffsetPx,
            coachTipStretchingSideMarginPx
        )
    }) {
        anchor()
        if (transition.currentState || transition.targetState) {
            onAnchorMoved(popupPosConfig.anchorVisible)
            // Cannot put a Box here to get layoutCoordinates, size would be 0, since this is a popup.
            Popup(
                alignment = popupPosConfig.alignment,
                offset = popupPosConfig.offset,
                properties = properties,
                onDismissRequest = null,
                content = {
                    ContentWrapper(
                        popupPosConfig,
                        caret,
                        caretRecommendedHorizontalOffset,
                        content,
                        bgColor,
                        Modifier.animateTooltip(transition)
                    )
                }
            )
        }
    }
}

private fun Modifier.animateTooltip(transition: Transition<Boolean>): Modifier = composed {
    val translationY by transition.animateFloat {
        if (it) 0f else with(LocalDensity.current) { 4.dp.toPx() }
    }
    val alpha by transition.animateFloat { if (it) 1f else 0f }
    graphicsLayer(translationY = translationY, alpha = alpha)
}

/**
 * Wrap content composable into a Tooltip.
 */
@Composable
private fun ContentWrapper(
    popupPosConfig: PopupPositionConfig,
    caret: Caret,
    caretRecommendedHorizontalOffset: Dp,
    content: @Composable (() -> Unit),
    bgColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.sizeIn(
            maxWidth =
                if (popupPosConfig.maxWidth == -1) Dp.Unspecified
                else with(LocalDensity.current) { popupPosConfig.maxWidth.toDp() })
    ) {
        // Position the caret
        var caretFinalPadding = 0.dp
        if (popupPosConfig.alignment == Alignment.TopStart) {
            caretFinalPadding = max(
                caretRecommendedHorizontalOffset +
                        with(LocalDensity.current) {
                            popupPosConfig.caretHorizontalAdjustment.toDp()
                        },
                0.dp
            )
            Triangle(
                caret.width, caret.height, caret.color,
                Modifier
                    .padding(start = caretFinalPadding)
                    .align(Alignment.Start)
            )
        } else if (popupPosConfig.alignment == Alignment.TopEnd) {
            caretFinalPadding = max(
                caretRecommendedHorizontalOffset +
                        with(LocalDensity.current) {
                            popupPosConfig.caretHorizontalAdjustment.toDp()
                        },
                0.dp
            )
            Triangle(
                caret.width, caret.height, caret.color,
                Modifier
                    .padding(end = caretFinalPadding)
                    .align(Alignment.End)
            )
        }
        // Put the user's content here
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(color = bgColor)
        ) {
            content()
        }
    }
}

private data class PopupPositionConfig(
    val alignment: Alignment = Alignment.TopStart,
    val offset: IntOffset = IntOffset(0, 0),
    val maxWidth: Int = -1,
    val caretHorizontalAdjustment: Int = -1, //it could be negative value
    val anchorVisible: Boolean = true // means the center of anchor is inside the visible window
)

private fun calculatePositionConfig(
    rootView: View,
    anchorLayoutCoordinates: LayoutCoordinates,
    caretWidthPx: Int,
    caretRecommendedHorizontalOffsetPx: Int,
    caretVerticalOffsetPx: Int,
    coachTipStretchingSideMarginPx: Int
): PopupPositionConfig {
    val visibleWindowRect = Rect()
    // available space for contents to be visible
    rootView.getWindowVisibleDisplayFrame(visibleWindowRect)
    val anchorRectBounds = anchorLayoutCoordinates.boundsInWindow()

    /**
     * Here TopStart/TopEnd is chosen, because we don't know the size of the popup. But we know the size of anchor composable.
     * so we can just move down the popup by the height of the anchor composable.
     */
    val alignment =
        if (anchorRectBounds.right + anchorRectBounds.left <= visibleWindowRect.right + visibleWindowRect.left) {
            // on the left half side of screen
            Alignment.TopStart
        } else {
            // on the right side
            Alignment.TopEnd
        }

    var popupMaxWidth = -1
    var popupOffsetX = 0f
    var popupOffsetY = 0f
    var caretHorizontalAdjustment = 0f
    if (alignment == Alignment.TopStart) {
        popupOffsetX =
            anchorRectBounds.width / 2 - caretWidthPx / 2 - caretRecommendedHorizontalOffsetPx
        popupMaxWidth =
            (visibleWindowRect.right - popupOffsetX - anchorRectBounds.left - coachTipStretchingSideMarginPx).roundToInt()
        //Since we use an offsetX here, it could move the popup out of screen, so we need to set a limit
        if (-popupOffsetX > anchorRectBounds.left) {
            //set a limit, so the popup would not move out of the screen, but the caret must be moved accordingly
            caretHorizontalAdjustment = anchorRectBounds.left + popupOffsetX
            popupOffsetX = -anchorRectBounds.left
        }
    } else {
        popupOffsetX =
            -anchorRectBounds.width / 2 + caretWidthPx / 2 + caretRecommendedHorizontalOffsetPx
        popupMaxWidth =
            (anchorRectBounds.right + popupOffsetX - coachTipStretchingSideMarginPx).roundToInt()
        //Since we use an offsetX here, it could move the popup out of screen, so we need to set a limit
        if (popupOffsetX > visibleWindowRect.right - anchorRectBounds.right) {
            //set a limit, so the popup would not move out of the screen, but the caret must be moved accordingly
            caretHorizontalAdjustment =
                (visibleWindowRect.right - anchorRectBounds.right) - popupOffsetX
            popupOffsetX = visibleWindowRect.right - anchorRectBounds.right
        }
    }
    popupOffsetY = anchorRectBounds.height + caretVerticalOffsetPx

    // check if the anchor is visible
    val anchorVisible =
        (anchorRectBounds.left + anchorRectBounds.right).roundToInt() / 2 in (visibleWindowRect.left..visibleWindowRect.right) &&
                (anchorRectBounds.top + anchorRectBounds.bottom).roundToInt() / 2 in (visibleWindowRect.top..visibleWindowRect.bottom)

    return PopupPositionConfig(
        alignment,
        IntOffset(popupOffsetX.roundToInt(), popupOffsetY.roundToInt()),
        popupMaxWidth,
        caretHorizontalAdjustment.roundToInt(),
        anchorVisible
    )
}