package com.marriott.mrt.v10.features.home.view.searchhub.tooltip

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.max

@Composable
fun Triangle(width: Dp, height: Dp, color: Color = Color.Black, modifier: Modifier = Modifier) {
    val wPx = with(LocalDensity.current) {
        width.toPx()
    }
    val hPx = with(LocalDensity.current) {
        height.toPx()
    }
    val path = remember(width, height, color) {
        Path().apply {
            moveTo(wPx / 2.0f, 0f)
            lineTo(wPx, hPx)
            lineTo(0f, hPx)
            close()
        }
    }
    // Dp to px, px to dp, there will be resolution loss, which is visible on screen. This is a way around.
    val w = max(0.dp, width - 1.dp)
    val h = max(0.dp, height - 1.dp)
    Canvas(
        modifier = modifier.size(w, h)
    ) {
        drawPath(path, color)
    }
}
