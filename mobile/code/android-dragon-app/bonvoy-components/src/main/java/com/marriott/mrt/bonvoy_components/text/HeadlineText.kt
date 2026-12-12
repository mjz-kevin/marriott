package com.marriott.mrt.bonvoy_components.text

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

private const val HEADLINE_TEXT_SHADOW_BLUR_RADIUS = 14f
private const val HEADLINE_TEXT_SHADOW_OFFSET_Y = 4f

@Composable
fun HeadlineText(
    text: String,
    textSize: Text.Size = Text.Size.X_LARGE,
    textAlign: TextAlign = TextAlign.Start,
    testTag: String = "headlineText",
) {
    Text(
        text = text,
        type = Text.Type.SUB_TITLE,
        textSize = textSize,
        colorType = Text.ColorType.CUSTOM(StaticBonvoyColors.base_20),
        textAlign = textAlign,
        shadow = Shadow(
            color = BonvoyTheme.colors.shadow03,
            offset = Offset(0f, HEADLINE_TEXT_SHADOW_OFFSET_Y),
            blurRadius = HEADLINE_TEXT_SHADOW_BLUR_RADIUS
        ),
        modifier = Modifier.testTag(testTag)
    )
}
