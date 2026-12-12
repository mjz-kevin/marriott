package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import androidx.compose.material3.Checkbox as MaterialCheckbox

@Composable
internal fun RoomPreferencesCheckboxRow(
    label: String,
    checked: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconResId: Int? = null,
    showDivider: Boolean = true,
) {
    val colors = BonvoyTheme.colors
    val dimens = BonvoyTheme.generalDimens
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = enabled, onClick = onClick),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            iconResId?.let { resId ->
                Icon(
                    painter = painterResource(resId),
                    contentDescription = null,
                    modifier = Modifier.size(dimens.space_demi_xlarge),
                    tint = if (enabled) {
                        colors.iconDefault
                    } else {
                        colors.actionDisabled
                    },
                )
            }
            Text(
                text = label,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                colorType = if (enabled) {
                    Text.ColorType.DEFAULT
                } else {
                    Text.ColorType.CUSTOM(colors.actionDisabled)
                },
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        horizontal = BonvoyTheme.generalDimens.space_large,
                        vertical = BonvoyTheme.generalDimens.space_demi_xlarge,
                    ),
            )
            MaterialCheckbox(
                checked = checked,
                enabled = enabled,
                onCheckedChange = null,
                colors = CheckboxDefaults.colors(
                    checkedColor = colors.actionBackground,
                    uncheckedColor = colors.checkboxUnchecked,
                    disabledCheckedColor = colors.actionDisabled,
                    disabledUncheckedColor = colors.actionDisabled,
                    checkmarkColor = colors.baseBackground,
                ),
                modifier = Modifier.size(BonvoyTheme.generalDimens.space_demi_xlarge),
            )
        }
        if (showDivider) {
            Divider()
        }
    }
}

@MrtPreview
@Composable
private fun RoomPreferencesCheckboxRowPreview() {
    BonvoyTheme {
        Column(
            Modifier
                .background(BonvoyTheme.colors.contentBackground)
                .padding(generalDimens.space_large),
        ) {
            RoomPreferencesCheckboxRow(
                label = "婴儿床或游戏床",
                checked = true,
                enabled = true,
                onClick = {},
                iconResId = RoomPreferencesPreviewData.cribCheckboxItem.iconResId,
            )
            RoomPreferencesCheckboxRow(
                label = "折叠床",
                checked = false,
                enabled = false,
                onClick = {},
                iconResId = RoomPreferencesPreviewData.checkboxItem.iconResId,
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomPreferencesCheckboxRowPreviewDark() {
    RoomPreferencesCheckboxRowPreview()
}
