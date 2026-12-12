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
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Switch
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
internal fun RoomPreferencesToggleRow(
    title: String,
    checked: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    @DrawableRes iconResId: Int? = null,
    body: String? = null,
) {
    val dimens = BonvoyTheme.generalDimens
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = BonvoyTheme.generalDimens.space_demi_xlarge),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            iconResId?.let { resId ->
                Icon(
                    painter = painterResource(resId),
                    contentDescription = null,
                    modifier = Modifier
                        .padding(end = BonvoyTheme.generalDimens.space_large)
                        .size(dimens.space_demi_xlarge),
                    tint = BonvoyTheme.colors.iconDefault,
                )
            }
            Text(
                text = title,
                type = Text.Type.SUB_TITLE,
                textSize = Text.Size.LARGE,
                maxLines = 1,
                modifier = Modifier
                    .weight(1f)
                    .padding(
                        end = BonvoyTheme.generalDimens.space_large,
                        top = BonvoyTheme.generalDimens.space_small,
                    ),
            )
            Switch(
                checked = checked,
                onCheckedChange = null,
                useLegacySwitch = false,
                modifier = Modifier.testTag("toggleSwitch"),
            )
        }
        body?.let { bodyText ->
            Text(
                text = bodyText,
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        top = BonvoyTheme.generalDimens.space_medium,
                        end = BonvoyTheme.generalDimens.space_large,
                    ),
            )
        }
        Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_demi_xlarge))
    }
}

@MrtPreview
@Composable
private fun RoomPreferencesToggleRowPreview() {
    BonvoyTheme {
        Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            RoomPreferencesToggleRow(
                title = "Feather-free room",
                checked = true,
                onToggle = {},
                iconResId = RoomPreferencesPreviewData.toggleItem.iconResId,
            )
            RoomPreferencesToggleRow(
                title = "Feather-free room",
                checked = false,
                onToggle = {},
                iconResId = RoomPreferencesPreviewData.toggleItem.iconResId,
                body = "Making a green choice is our commitment to the environment.",
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomPreferencesToggleRowPreviewDark() {
    RoomPreferencesToggleRowPreview()
}
