package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.marriott.mrt.bonvoy_components.composables.Divider
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState
import com.marriott.mrt.v10.features.booking.sub_features.review_reservation.view.adapter_items.room_preferences.roomPreferenceListItems

/** Room preferences header, tile list, and dividers. */
@Composable
internal fun PreferencesSection(state: ReservationConfirmationState) {
    LazyColumn {
        preferencesSectionItems(state)
    }
}

internal fun LazyListScope.preferencesSectionItems(state: ReservationConfirmationState) {
    if (state.preferenceListItems.isEmpty()) return
    preferencesSectionTopDivider()
    preferencesSectionHeading(state.preferenceHeading)
    roomPreferenceListItems(
        items = state.preferenceListItems,
        modifier = { Modifier.padding(horizontal = generalDimens.space_xlarge) }
    )
    preferencesSectionBottomDivider()
}

private fun LazyListScope.preferencesSectionTopDivider() {
    item {
        Divider(
            modifier = Modifier.padding(
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge,
                top = generalDimens.space_large,
            ),
        )
    }
}

private fun LazyListScope.preferencesSectionHeading(headingRes: Int?) {
    headingRes?.let { res ->
        item {
            Text(
                text = stringResource(res),
                type = Text.Type.OVERLINE,
                textSize = Text.Size.MEDIUM,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        start = generalDimens.space_xlarge,
                        end = generalDimens.space_xlarge,
                        top = generalDimens.space_demi_xlarge,
                    ),
            )
        }
    }
}

private fun LazyListScope.preferencesSectionBottomDivider() {
    item {
        Divider(
            modifier = Modifier.padding(
                start = generalDimens.space_xlarge,
                end = generalDimens.space_xlarge,
                top = generalDimens.space_large,
            ),
        )
    }
}

@MrtPreview
@Composable
private fun PreferencesSectionPreview() {
    BonvoyTheme {
        PreferencesSection(state = ReservationConfirmationPreviewData.preferencesState)
    }
}

@MrtPreview
@Composable
private fun PreferencesSectionSingleRoomPreview() {
    BonvoyTheme {
        PreferencesSection(state = ReservationConfirmationPreviewData.singleRoomPreferencesState)
    }
}

@MrtPreview
@Composable
private fun PreferencesSectionEmptyPreview() {
    BonvoyTheme {
        PreferencesSection(state = ReservationConfirmationState())
    }
}
