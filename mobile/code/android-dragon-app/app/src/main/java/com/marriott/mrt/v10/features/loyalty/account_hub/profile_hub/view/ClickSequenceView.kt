package com.marriott.mrt.v10.features.loyalty.account_hub.profile_hub.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.node.ModifierNodeElement
import androidx.compose.ui.node.PointerInputModifierNode
import androidx.compose.ui.platform.InspectorInfo
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.zIndex
import com.marriott.components.click_sequence.ClickSequenceView.ClickType
import java.util.concurrent.ArrayBlockingQueue

val clickSequence = arrayOf(
        ClickType.CLICK_LEFT,
        ClickType.CLICK_RIGHT,
        ClickType.CLICK_LEFT,
        ClickType.CLICK_LEFT,
        ClickType.CLICK_RIGHT,
        ClickType.CLICK_RIGHT,
        ClickType.LONG_CLICK_LEFT,
        ClickType.LONG_CLICK_RIGHT
)

@Composable
fun ClickSequenceView(
        modifier: Modifier = Modifier,
        onCompletion: () -> Unit,
        content: @Composable () -> Unit
) {
    val userClicks: ArrayBlockingQueue<ClickType> =
            ArrayBlockingQueue(clickSequence.size, true)

    fun checkClickSequence() {
        if (clickSequence.contentEquals(userClicks.toArray(arrayOf<ClickType>()))) {
            onCompletion()
        }
    }

    fun trackClick(clickType: ClickType) {
        // remove the oldest click if the queue is full
        if (userClicks.remainingCapacity() == 0) {
            userClicks.poll()
        }
        // add newest click and check if sequence has been completed
        userClicks.add(clickType)
        checkClickSequence()
    }

    Box(
            modifier
                    .fillMaxSize()
                    .background(Color.Transparent)) {
        content()
        Row(
                Modifier
                        .fillMaxSize()
                        .zIndex(1f)
                        .onPointerEvent() // Needed to allow clicks to register in content and overlay boxes
        ) {
            Box(
                    Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .onPointerEvent(clickCallback = {
                                trackClick(ClickType.CLICK_LEFT)
                            }, longClickCallback = { trackClick(ClickType.LONG_CLICK_LEFT) }))
            Box(
                    Modifier
                            .fillMaxHeight()
                            .weight(1f)
                            .onPointerEvent(clickCallback = {
                                trackClick(ClickType.CLICK_RIGHT)
                            }, longClickCallback = { trackClick(ClickType.LONG_CLICK_RIGHT) }))
        }
    }
}

/**
 * Modifier extension to provide a custom combined clickable that uses a
 * [SiblingSharedPointerInputElement]
 *
 * @param clickCallback optional handler for clicks
 * @param longClickCallback optional handler for long clicks (not long press)
 */
fun Modifier.onPointerEvent(
        clickCallback: ((PointerEvent) -> Unit)? = null,
        longClickCallback: ((PointerEvent) -> Unit)? = null
) = this then SiblingSharedPointerInputElement(clickCallback, longClickCallback)

/**
 * Custom [ModifierNodeElement] that handles input via a [SiblingSharedPointerEventNode]
 *
 * @param clickCallback optional handler for clicks
 * @param longClickCallback optional handler for long clicks (not long press)
 */
data class SiblingSharedPointerInputElement(
        val clickCallback: ((PointerEvent) -> Unit)?,
        val longClickCallback: ((PointerEvent) -> Unit)?
) :
    ModifierNodeElement<SiblingSharedPointerEventNode>() {
    override fun create() = SiblingSharedPointerEventNode(clickCallback, longClickCallback)

    override fun update(node: SiblingSharedPointerEventNode) {
        node.clickCallback = clickCallback
        node.longClickCallback = longClickCallback
    }

    override fun InspectorInfo.inspectableProperties() {
        name = "onPointerEvent"
        properties["clickCallback"] = clickCallback
        properties["longClickCallback"] = longClickCallback
    }
}

/**
 * Custom [PointerInputModifierNode] that overrides the default [sharePointerInputWithSiblings]
 * to return true. This allows clicks to propogate to siblings of this node to also be processed.
 * Implemented to support clicks and longClicks
 *
 * @param clickCallback optional callback when a click is detected
 * @param longClickCallback optional callback when a long click (not long press) is detected
 */
class SiblingSharedPointerEventNode(
        var clickCallback: ((PointerEvent) -> Unit)?,
        var longClickCallback: ((PointerEvent) -> Unit)?
) : PointerInputModifierNode, Modifier.Node() {

    private val longPressTimeout = android.view.ViewConfiguration.getLongPressTimeout()
    private var startTime: Long? = null

    override fun onPointerEvent(
            pointerEvent: PointerEvent,
            pass: PointerEventPass,
            bounds: IntSize
    ) {
        if (clickCallback != null || longClickCallback != null) {
            if (pass == PointerEventPass.Initial) {
                if (pointerEvent.type == PointerEventType.Press) {
                    startTime = System.currentTimeMillis()
                } else if (pointerEvent.type == PointerEventType.Release) {
                    startTime?.let {
                        if (System.currentTimeMillis() - it >= longPressTimeout) {
                            longClickCallback?.invoke(pointerEvent)
                        } else {
                            clickCallback?.invoke(pointerEvent)
                        }
                        startTime = null
                    }
                }
            }
        }
    }

    override fun sharePointerInputWithSiblings(): Boolean {
        return true
    }

    override fun onCancelPointerInput() {
        startTime = null
    }
}