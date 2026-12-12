package com.marriott.mrt.bonvoy_components.composables

import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun ImagePagination(
        current: Int, max: Int, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null
) {
    Row(
            modifier = modifier.clickable(enabled = onClick != null) { onClick?.invoke() },
            verticalAlignment = Alignment.CenterVertically
    ) {
        Image(
                painterResource(
                        R.drawable.ic_photos_10
                ), null,
                modifier = Modifier
                        .padding(end = BonvoyTheme.generalDimens.space_small)
                        .size(20.dp)
                        .testTag("imageCountIcon"),
                colorFilter = ColorFilter.tint(BonvoyTheme.colors.defaultTextInverse)
        )
        Text(
                "$current/$max", Text.Type.OVERLINE, Text.Size.MEDIUM,
                colorType = Text.ColorType.CUSTOM(BonvoyTheme.colors.defaultTextInverse),
                modifier = Modifier.testTag("imageCounter")
        )
    }
}