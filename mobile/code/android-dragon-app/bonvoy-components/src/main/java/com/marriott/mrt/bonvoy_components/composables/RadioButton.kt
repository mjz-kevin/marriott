package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.RadioButtonColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun RadioButton(
        checked: Boolean,
        label: String?,
        modifier: Modifier = Modifier,
        enabled: Boolean = true,
        textStyle: TextStyle = BonvoyTheme.textStyles.textButtonSmall,
        onClick: (() -> Unit)? = null
) {
    val context = LocalContext.current

    Row(Modifier
                .semantics(true) {
                    contentDescription = context.getString(
                            if (checked) R.string.CHECKED_STATE_ADA else R.string.UNCHECKED_STATE_ADA
                    )
                }
                .then(modifier)
                .clickable(onClick != null && enabled, onClick = onClick ?: {}),
        verticalAlignment = Alignment.CenterVertically
    ) {
        androidx.compose.material3.RadioButton(
                selected = checked,
                onClick = onClick,
                modifier = Modifier
                        .size(20.dp)
                        .clickable(onClick != null && enabled, onClick = onClick ?: {}),
                enabled = enabled,
                colors = RadioButtonColors(
                        BonvoyTheme.colors.actionBackground,
                        BonvoyTheme.colors.iconAlt,
                        BonvoyTheme.colors.actionDisabled,
                        BonvoyTheme.colors.actionDisabled
                )
        )
        label?.let {
            val finalTextStyle = if (enabled) {
                textStyle
            } else {
                textStyle.copy(color = BonvoyTheme.colors.actionDisabled)
            }
            androidx.compose.material3.Text(
                    it, style = finalTextStyle, modifier = Modifier.padding(start = 10.dp).testTag("radioText")
            )
        }
    }
}

@Preview
@Composable
internal fun RadioButtonPreview() {
    BonvoyTheme {
        var selectedButtonIndex by remember { mutableIntStateOf(0) }
        Column(modifier = Modifier.background(colors.contentBackground).padding(10.dp)) {
            RadioButton(
                    checked = selectedButtonIndex == 0, label = "Radio Button 1"
            ) { selectedButtonIndex = 0 }
            RadioButton(
                    checked = selectedButtonIndex == 1, label = "Radio Button 2"
            ) { selectedButtonIndex = 1 }
            RadioButton(checked = selectedButtonIndex == 2, label = null) { selectedButtonIndex = 2 }
            RadioButton(checked = false, label = "Radio Button Disabled", enabled = false) {}
            RadioButton(checked = false, label = "Radio Button Not Clickable")
            RadioButton(
                    checked = selectedButtonIndex == 3, label = "Radio Button 3",
                    textStyle = textStyles.textButtonLarge
            ) { selectedButtonIndex = 3 }
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RadioButtonPreviewDark() {
    RadioButtonPreview()
}