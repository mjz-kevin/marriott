package com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view.RoomListOfferToggle
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.LegacyRoomListViewModel
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListIntent

class RoomListOfferToggleItem : RoomListComposeItem {

    @Composable
    override fun Content(processIntent: (RoomListIntent) -> Unit) {
        ContentInternal(processIntent)
    }

    @Composable
    private fun ContentInternal(
        processIntent: (RoomListIntent) -> Unit,
        viewModel: LegacyRoomListViewModel = viewModel(),
    ) {
        val isOfferToggleOn = viewModel.viewState.collectAsState().value.isShowingOfferOnlyRooms
        RoomListOfferToggle(
            offerToggled = isOfferToggleOn,
            modifier = Modifier
                .padding(top = BonvoyTheme.generalDimens.space_large)
                .padding(horizontal = BonvoyTheme.generalDimens.space_large)
        ) { offerToggle ->
            processIntent(RoomListIntent.OnOfferToggle(offerToggle))
        }
    }
}
