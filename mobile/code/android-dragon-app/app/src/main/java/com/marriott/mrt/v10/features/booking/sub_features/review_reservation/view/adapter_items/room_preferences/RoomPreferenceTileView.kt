package com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview

@Composable
fun RoomPreferenceGuaranteedGroupHeaderView(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text,
        type = Text.Type.LABEL,
        textSize = Text.Size.X_SMALL,
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = generalDimens.space_medium,
                bottom = generalDimens.space_small,
            ),
    )
}

@Composable
fun RoomPreferenceTileView(
    item: RoomPreferenceUiItem.Preference,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics { contentDescription = item.contentDescription }
            .padding(top = generalDimens.space_small),
        verticalAlignment = Alignment.Top,
    ) {
        Text(
            text = stringResource(R.string.GENERAL_SYMBOL_BULLET),
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
        )
        Text(
            text = item.text,
            type = Text.Type.BODY,
            textSize = Text.Size.SMALL,
            modifier = Modifier.padding(start = generalDimens.space_medium),
        )
    }
}

@MrtPreview
@Composable
private fun RoomPreferenceGuaranteedGroupHeaderViewPreview() {
    BonvoyTheme {
        RoomPreferenceGuaranteedGroupHeaderView(
            text = "Guaranteed:",
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}

@MrtPreview
@Composable
private fun RoomPreferenceTileViewPreview() {
    BonvoyTheme {
        RoomPreferenceTileView(
            item = RoomPreferenceUiItem.Preference(
                text = "High floor",
                subheading = "Guaranteed:",
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = generalDimens.space_xlarge),
        )
    }
}
