package com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.bonvoy_components.theme.MrtScrollablePreview
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationIntent
import com.marriott.mrt.v10.features.booking.sub_features.reservation_confirmation.view_model.ReservationConfirmationState
import com.marriott.mrt.v10.features.booking.sub_features.upsell.room_upgrade.view.RoomUpgradeSection

@Composable
internal fun ReservationConfirmationContent(
    state: ReservationConfirmationState,
    processIntent: (ReservationConfirmationIntent) -> Unit,
) {
    LazyColumn(modifier = Modifier.fillMaxWidth()) {
        reservationConfirmationContentItems(
            state = state,
            processIntent = processIntent,
        )
    }
}

internal fun LazyListScope.reservationConfirmationContentItems(
    state: ReservationConfirmationState,
    processIntent: (ReservationConfirmationIntent) -> Unit,
) {
    item {
        ConfirmationHeaderSection(state = state)
    }
    item {
        HotelInfoBlock(state = state)
    }
    item {
        ConfirmationNumberBlock(state = state)
    }
    item {
        CustomBrandPreArrivalInlineMessage(state = state, processIntent = processIntent)
    }
    item {
        RoomUpgradeSection(roomUpgradeState = state.roomUpgradeState)
    }
    state.nuaStatusItem?.let { nuaItem ->
        item {
            NUAStatusSection(
                item = nuaItem,
                onClick = { nuaItem.nuaAction.nuaButtonSelected(nuaItem.nuaTripStatus) },
            )
        }
    }
    item {
        ActionRow(state = state, processIntent = processIntent)
    }
    summaryOfChargesSectionItems(state = state, processIntent = processIntent)
    preferencesSectionItems(state = state)
    item {
        BalancePointsSection(state = state)
    }
    state.coBrandMarketingTileItem?.let { coBrandItem ->
        item {
            ReservationConfirmationCoBrandMarketingTileItemView(
                modifier = Modifier.padding(top = generalDimens.space_large),
                item = coBrandItem,
                onClick = { coBrandItem.event(coBrandItem) },
            )
        }
    }
    item {
        BillingInfoSection(state = state)
    }
    item {
        NavigationLinksSection(state = state, processIntent = processIntent)
    }
    item {
        SupportFooterSection(
            processIntent = processIntent,
        )
    }
}

@MrtScrollablePreview
@MrtPreview
@Composable
internal fun ReservationConfirmationContentPreview() {
    BonvoyTheme {
        ReservationConfirmationContent(
            state = ReservationConfirmationPreviewData.fullContentState,
            processIntent = {},
        )
    }
}
