package com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view

import android.content.res.Configuration
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.bonvoy_components.core.BaseComposeUI
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesIntent
import com.marriott.mrt.v10.features.booking.sub_features.room_preferences.view_model.RoomPreferencesState

object RoomPreferencesUi : BaseComposeUI<RoomPreferencesState, RoomPreferencesIntent>() {

    @Composable
    override fun BuildUI(
        state: RoomPreferencesState,
        processIntent: (RoomPreferencesIntent) -> Unit,
    ) {
        RoomPreferencesContent(
            state = state,
            processIntent = processIntent,
        )
    }
}

@MrtPreview
@Composable
private fun RoomPreferencesUiPreview() {
    BonvoyTheme {
        RoomPreferencesUi.BuildUI(
            state = RoomPreferencesPreviewData.previewState,
            processIntent = {},
        )
    }
}

@Preview(uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun RoomPreferencesUiPreviewDark() {
    RoomPreferencesUiPreview()
}
