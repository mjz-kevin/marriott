package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Deprecated("use basic.Divider")
@Composable
fun Divider(
        modifier: Modifier = Modifier,
        height: Dp = BonvoyTheme.generalDimens.border_width_thin
) {
    Box(modifier.fillMaxWidth().height(height).background(BonvoyTheme.colors.divider))
}