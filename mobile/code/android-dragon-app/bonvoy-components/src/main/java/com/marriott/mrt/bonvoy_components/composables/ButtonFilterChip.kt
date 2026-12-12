package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme


@Composable
fun ButtonFilterChip(
        text: String,
        checked: Boolean,
        onClick: () -> Unit
) {
    Box(Modifier
                .padding(
                        horizontal = BonvoyTheme.generalDimens.space_small,
                        vertical = BonvoyTheme.generalDimens.space_medium
                )
                .shadow(elevation = 3.dp, RoundedCornerShape(50))
                .background(
                        if (checked) {
                            BonvoyTheme.colors.actionBackground
                        } else {
                            BonvoyTheme.colors.contentBackground
                        }, RoundedCornerShape(50)
                )
                .clickable {
                    onClick()
                }

                .padding(
                        horizontal = BonvoyTheme.generalDimens.space_large,
                        vertical = BonvoyTheme.generalDimens.space_medium
                )
    ) {
        Text(
                text,
                Text.Type.BUTTON,
                Text.Size.SMALL,
                colorType = if (checked) Text.ColorType.INVERSE else Text.ColorType.DEFAULT
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Preview
@Composable
private fun ButtonFilterChipPreview() {
    BonvoyTheme {
        FlowRow(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            ButtonFilterChip(text = "Some Text 1", checked = false) {}
            ButtonFilterChip(text = "Some Text 2", checked = true) {}
            ButtonFilterChip(text = "Some Text 3", checked = false) {}
            ButtonFilterChip(text = "Some Text 4", checked = true) {}
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ButtonFilterChipPreviewDark() {
    BonvoyTheme {
        FlowRow(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            ButtonFilterChip(text = "Some Text 1", checked = false) {}
            ButtonFilterChip(text = "Some Text 2", checked = true) {}
            ButtonFilterChip(text = "Some Text 3", checked = false) {}
            ButtonFilterChip(text = "Some Text 4", checked = true) {}
        }
    }
}