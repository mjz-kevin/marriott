package com.marriott.mrt.bonvoy_components.indicator

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
internal fun CommonIndicator(
    modifier: Modifier = Modifier,
    thickness: Dp = BonvoyTheme.generalDimens.indicator_thickness,
    shape: Shape = RoundedCornerShape(0.dp),
    backgroundColor: Color = BonvoyTheme.colors.iconDecorative
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(thickness)
            .clip(shape = shape)
            .background(backgroundColor),
    )
}

@Composable
fun NavigationIndicator(modifier: Modifier = Modifier) {
    CommonIndicator(
        modifier = modifier,
        shape = RoundedCornerShape(
            bottomStart = BonvoyTheme.generalDimens.member_image_vector_size,
            bottomEnd = BonvoyTheme.generalDimens.member_image_vector_size,
        )
    )
}

@Composable
fun TabIndicator(modifier: Modifier = Modifier) {
    CommonIndicator(
        modifier = modifier,
        shape = RoundedCornerShape(
            topStart = BonvoyTheme.generalDimens.member_image_vector_size,
            topEnd = BonvoyTheme.generalDimens.member_image_vector_size,
        )
    )
}

@MrtPreview
@Composable
fun IndicatorPreview() {
    BonvoyTheme {
        Column {
            NavigationIndicator()
            TabIndicator()
        }
    }
}
