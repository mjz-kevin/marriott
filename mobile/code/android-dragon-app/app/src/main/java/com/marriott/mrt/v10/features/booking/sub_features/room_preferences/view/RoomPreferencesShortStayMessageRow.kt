package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view

import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
internal fun RoomPreferencesShortStayMessageRow(
    @StringRes messageResId: Int,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Text(
            text = stringResource(messageResId),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            modifier = Modifier
                .padding(vertical = BonvoyTheme.generalDimens.space_large)
                .testTag("roomPreferencesShortStayMessage"),
        )
        Divider(Modifier.padding(top = BonvoyTheme.generalDimens.space_medium))
    }
}

@MrtPreview
@Composable
private fun RoomPreferencesShortStayMessageRowPreview() {
    BonvoyTheme {
        Column(Modifier.background(BonvoyTheme.colors.contentBackground)) {
            RoomPreferencesShortStayMessageRow(
                messageResId = RoomPreferencesPreviewData.shortStayMessageItem.messageResId,
            )
        }
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomPreferencesShortStayMessageRowPreviewDark() {
    RoomPreferencesShortStayMessageRowPreview()
}
