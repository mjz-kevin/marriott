package com.marriott.mrt.v10.features.discovery.inspiration.daily_poster.drawer

import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset

@Composable
inline fun DraggableBox(
        modifier: Modifier = Modifier,
        contentAlignment: Alignment = Alignment.TopStart,
        orientation: Orientation,
        crossinline onDragStarted: (Offset) -> Unit,
        crossinline onDragStopped: (Float) -> Unit,
        crossinline onDrag: (Float) -> Unit,
        content: @Composable BoxScope.() -> Unit
) {
    val state = rememberDraggableState { delta ->
        onDrag(delta)
    }
    Box(
            contentAlignment = contentAlignment,
            modifier = modifier
                    .draggable(
                            state = state,
                            orientation = orientation,
                            onDragStarted = { offset ->
                                onDragStarted(offset)
                            },
                            onDragStopped = { velocity ->
                                onDragStopped(velocity)
                            }
                    )
    ) {
        content()
    }
}