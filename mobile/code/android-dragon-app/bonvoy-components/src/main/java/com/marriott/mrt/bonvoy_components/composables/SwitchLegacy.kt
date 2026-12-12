package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.SwitchDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.StaticBonvoyColors

@Composable
fun SwitchLegacy(
        checked: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
) {
    androidx.compose.material.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
            colors = with(StaticBonvoyColors) {
                if (BonvoyTheme.darkTheme) {
                    SwitchDefaults.colors(
                            checkedThumbColor = base_20,
                            checkedTrackColor = accent_10,
                            uncheckedThumbColor = neutral_35,
                            uncheckedTrackColor = neutral_40,
                            disabledCheckedThumbColor = Color(0xFF828282),
                            disabledCheckedTrackColor = Color(0xFF797979),
                            disabledUncheckedThumbColor = Color(0xFF515151),
                            disabledUncheckedTrackColor = Color(0xFF464646),
                            checkedTrackAlpha = 1f,
                            uncheckedTrackAlpha = 1f,
                    )
                } else {
                    SwitchDefaults.colors(
                            checkedThumbColor = base_10,
                            checkedTrackColor = neutral_35,
                            uncheckedThumbColor = base_20,
                            uncheckedTrackColor = neutral_35,
                            disabledCheckedThumbColor = neutral_35,
                            disabledCheckedTrackColor = neutral_30,
                            disabledUncheckedThumbColor = base_10,
                            disabledUncheckedTrackColor = neutral_20,
                            checkedTrackAlpha = 1f,
                            uncheckedTrackAlpha = 1f,
                    )
                }
            }
    )
}


@Preview
@Composable
internal fun SwitchLegacyPreview() {
    BonvoyTheme {
        var checked by remember { mutableStateOf(false) }
        Column(
                modifier = Modifier
                        .background(colors.contentBackground)
                        .padding(10.dp)
        ) {
            Switch(
                    checked = checked,
                    useLegacySwitch = true,
            ) { checked = !checked }
            Switch(
                    checked = !checked,
                    useLegacySwitch = true,
            ) { checked = !checked }
            Switch(
                    checked = false,
                    useLegacySwitch = true,
                    enabled = false
            ) {}
            Switch(
                    checked = false,
                    useLegacySwitch = true,
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SwitchLegacyPreviewDark() {
    SwitchLegacyPreview()
}