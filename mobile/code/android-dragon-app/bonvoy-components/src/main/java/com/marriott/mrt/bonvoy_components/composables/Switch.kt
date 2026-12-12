package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SwitchColors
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
fun Switch(
        checked: Boolean,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        useLegacySwitch: Boolean = false,
        onCheckedChange: ((Boolean) -> Unit)? = null,
) {
    if (useLegacySwitch)
        SwitchLegacy(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
        )
    else
        Material3Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = modifier,
                enabled = enabled,
        )
}

@Composable
private fun Material3Switch(
        checked: Boolean,
        onCheckedChange: ((Boolean) -> Unit)?,
        modifier: Modifier,
        enabled: Boolean,
) {
    androidx.compose.material3.Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = modifier,
            enabled = enabled,
            colors = SwitchColors(
                BonvoyTheme.colors.iconActionInverse,
                if (BonvoyTheme.darkTheme) StaticBonvoyColors.accent_10 else StaticBonvoyColors.base_10,
                Color.Transparent,
                BonvoyTheme.colors.iconActionInverse,
                BonvoyTheme.colors.iconAlt,
                BonvoyTheme.colors.actionTertiary,
                BonvoyTheme.colors.iconAlt,
                BonvoyTheme.colors.iconAlt,
                BonvoyTheme.colors.actionDisabledAlternate,
                BonvoyTheme.colors.actionDisabled,
                BonvoyTheme.colors.actionDisabledAlternate,
                BonvoyTheme.colors.actionDisabledAlternate,
                BonvoyTheme.colors.actionDisabledAlternate,
                BonvoyTheme.colors.actionTertiary,
                BonvoyTheme.colors.actionTertiary,
                BonvoyTheme.colors.actionTertiary
            )
    )
}

@Preview
@Composable
internal fun SwitchPreview() {
    BonvoyTheme {
        var checked by remember { mutableStateOf(false) }
        Column(modifier = Modifier.background(colors.contentBackground).padding(10.dp)) {
            Switch(
                    checked = checked
            ) { checked = !checked }
            Switch(
                    checked = !checked
            ) { checked = !checked }
            Switch(checked = false, enabled = false) {}
            Switch(checked = false)
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SwitchPreviewDark() {
    SwitchPreview()
}