package com.marriott.mrt.v10.features.home.view.searchhub.tooltip

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

private val CARET_DEFAULT_WIDTH = 20.dp
private val CARET_DEFAULT_HEIGHT = 12.dp
private val CARET_DEFAULT_COLOR = StaticBonvoyColors.card_background_dark

internal data class Caret(
    val width: Dp = CARET_DEFAULT_WIDTH,
    val height: Dp = CARET_DEFAULT_HEIGHT,
    val color: Color = CARET_DEFAULT_COLOR
)
