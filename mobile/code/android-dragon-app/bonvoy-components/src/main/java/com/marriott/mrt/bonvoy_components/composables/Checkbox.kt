package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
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

/**
 * Draws a standard Marriott themed CheckBox with optional label.
 *
 * @param modifier - modifier applied to the Row
 * @param checked - whether the checkbox is checked or unchecked
 * @param enabled - whether the checkbox is enabled or disabled (affects textstyle)
 * @param error - whether the checkbox should indicate an error
 * @param label - optional text to display next to the checkbox
 * @param textStyle - style for label text
 * @param interactionSource - the stream of user interactions to handle
 * @param onCheckedChanged - function to be called when checked or unchecked.A null
 * onCheckedChanged will treat the checkbox as disabled without affecting UI treatment
 */
@Composable
fun Checkbox(
        modifier: Modifier = Modifier,
        checked: Boolean = false,
        enabled: Boolean = true,
        error: Boolean = false,
        label: String? = null,
        textStyle: TextStyle = BonvoyTheme.textStyles.textButtonSmall,
        interactionSource: MutableInteractionSource = remember { MutableInteractionSource() },
        onCheckedChanged: ((Boolean) -> Unit)? = null
) {
    val context = LocalContext.current

    val colors = if (error) CheckboxDefaults.colors(
            checkedColor = BonvoyTheme.colors.messageBackgroundError,
            uncheckedColor = BonvoyTheme.colors.messageBorderError,
            disabledCheckedColor = BonvoyTheme.colors.messageBackgroundError,
            disabledUncheckedColor = BonvoyTheme.colors.messageBorderError,
            disabledIndeterminateColor = BonvoyTheme.colors.messageBackgroundError,
            checkmarkColor = BonvoyTheme.colors.baseBackground
    )
    else CheckboxDefaults.colors(
            checkedColor = BonvoyTheme.colors.actionBackground,
            uncheckedColor = BonvoyTheme.colors.checkboxUnchecked,
            disabledCheckedColor = BonvoyTheme.colors.actionDisabled,
            disabledUncheckedColor = BonvoyTheme.colors.actionDisabled,
            disabledIndeterminateColor = BonvoyTheme.colors.actionDisabled,
            checkmarkColor = BonvoyTheme.colors.baseBackground
    )

    Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                    .clickable(interactionSource = interactionSource,
                               indication = null,
                               enabled = enabled && onCheckedChanged != null,
                               onClickLabel = context.getString(R.string.TOGGLE_ADA),
                               onClick = { onCheckedChanged?.invoke(!checked) })
                    .semantics(mergeDescendants = true) {
                        contentDescription = context.getString(if (checked) R.string.CHECKED_STATE_ADA else R.string.UNCHECKED_STATE_ADA)
                    }
                    .then(modifier)
    ) {
        Checkbox(
                checked = checked, onCheckedChange = onCheckedChanged, interactionSource = interactionSource,
                enabled = enabled, colors = colors, modifier = Modifier.testTag("checkbox")
        )
        if (!label.isNullOrBlank()) {
            val finalStyle = if (enabled) textStyle else textStyle.copy(
                    color = BonvoyTheme.colors.actionDisabled
            )
            Text(
                    text = label, Modifier.padding(start = 8.dp).testTag("checkboxText"),
                    style = finalStyle
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
internal fun CheckboxPreviewDark() {
    CheckboxPreview()
}

@Preview
@Composable
internal fun CheckboxPreview() {
    BonvoyTheme {
        var checked by remember { mutableStateOf(false) }
        Column(
                modifier = Modifier
                        .background(color = colors.contentBackground)
                        .padding(10.dp),
                horizontalAlignment = Alignment.Start,
        ) {
            Checkbox(enabled = false, checked = false, label = "Disabled")
            Checkbox(enabled = false, checked = true, label = "Disabled, Checked")
            Checkbox(checked = checked, label = "Enabled") { checked = it }
            Checkbox(checked = false, label = "Enabled, Not clickable")
            Checkbox(checked = true, label = "Enabled, Checked, Not clickable")
            Checkbox(error = true, checked = checked, label = "Error") { checked = it }
            Checkbox(error = true, checked = false, label = "Error, Not clickable")
            Checkbox(error = true, checked = true, label = "Error, Checked, Not clickable")
        }
    }
}