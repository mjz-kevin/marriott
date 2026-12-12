package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view

import android.content.res.Configuration
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
internal fun RoomPreferencesPickerRow(
    label: String,
    body: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val dimens = BonvoyTheme.generalDimens
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(top = BonvoyTheme.generalDimens.space_large),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = dimens.space_demi_xlarge),
            ) {
                Text(
                    text = label,
                    type = Text.Type.SUB_TITLE,
                    textSize = Text.Size.LARGE,
                )
                Text(
                    text = body,
                    type = Text.Type.BODY,
                    textSize = Text.Size.SMALL,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(
                        top = BonvoyTheme.generalDimens.space_small,
                        bottom = BonvoyTheme.generalDimens.space_large,
                    ),
                )
            }
            Icon(
                painter = painterResource(R.drawable.ic_arrow_right_10),
                contentDescription = null,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(dimens.space_demi_xlarge),
                tint = BonvoyTheme.colors.iconDefault,
            )
        }
        Divider()
    }
}

@MrtPreview
@Composable
private fun RoomPreferencesPickerRowPreview() {
    BonvoyTheme {
        Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            RoomPreferencesPickerRow(
                label = "Accessibility",
                body = "No preference",
                onClick = {},
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomPreferencesPickerRowPreviewDark() {
    RoomPreferencesPickerRowPreview()
}
