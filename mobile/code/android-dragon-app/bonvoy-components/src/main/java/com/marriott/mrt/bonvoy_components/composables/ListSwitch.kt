package com.marriott.mrt.bonvoy_components.composables

import android.content.res.Configuration
import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.marriott.mrt.bonvoy_components.R
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme

@Composable
fun ListSwitch(
        checked: Boolean,
        modifier: Modifier = Modifier,
        title: String? = null,
        body: String? = null,
        @DrawableRes iconRes: Int? = null,
        useLegacySwitch: Boolean = false,
        onCheckedChange: (Boolean) -> Unit
) {
    Row(
            modifier = modifier
                    .fillMaxWidth()
                    .clickable { onCheckedChange(!checked) },
            verticalAlignment = if (title == null || body == null) Alignment.CenterVertically else Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(BonvoyTheme.generalDimens.space_large)
    ) {
        iconRes?.let {
            Icon(
                    painterResource(iconRes), null,
                    Modifier.size(24.dp),
                    tint = BonvoyTheme.colors.iconDefault
            )
        }
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            title?.let {
                Text(it, Text.Type.SUB_TITLE, Text.Size.LARGE)
            }
            body?.let {
                Text(it, Text.Type.BODY, Text.Size.SMALL)
            }
        }
        Switch(
                checked = checked,
                onCheckedChange = onCheckedChange,
                useLegacySwitch = useLegacySwitch,
                modifier = Modifier.testTag("toggleSwitch")
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun ListSwitchPreviewDark() {
    ListSwitchPreview()
}

@Preview
@Composable
private fun ListSwitchPreview() {
    BonvoyTheme {
        Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            ListSwitch(true, title = "Some Switch", body = "Some body content", iconRes = R.drawable.ic_alert) {}
            ListSwitch(true, title = "Some Switch", iconRes = R.drawable.ic_alert) {}
            ListSwitch(true, title = "Some Switch", body = "Some body content") {}
            ListSwitch(true, title = "Some Switch") {}
            ListSwitch(true, body = "Some body content") {}
        }
    }
}