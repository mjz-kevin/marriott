package com.marriott.mrt.v10.features.booking.sub_features.room_list.view

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens

@Composable
fun RoomListAccessibleMessage(
    @StringRes message: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = generalDimens.space_large)
            .padding(top = generalDimens.space_medium)
    ) {
        Divider()
        Text(
            text = stringResource(message),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            modifier = Modifier.padding(top = generalDimens.space_large),
            colorType = Text.ColorType.ALTERNATE
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun RoomListAccessibleMessagePreview() {
    BonvoyTheme {
        RoomListAccessibleMessage(R.string.ACCESSIBLE_ROOM_INSTRUCTIONS_RATE_LIST)
    }
}
