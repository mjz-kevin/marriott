package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun RoomPreferenceSubHeaderView(
    item: RoomPreferenceUiItem.SubHeader,
    modifier: Modifier = Modifier,
) {
    Text(
        text = item.text,
        type = Text.Type.OVERLINE,
        textSize = Text.Size.SMALL,
        modifier = modifier
            .fillMaxWidth()
            .padding(top = generalDimens.space_large),
    )
}

@MrtPreview
@Composable
private fun RoomPreferenceSubHeaderViewPreview() {
    BonvoyTheme {
        RoomPreferenceSubHeaderView(
            item = RoomPreferenceUiItem.SubHeader(text = "Room 1"),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}
