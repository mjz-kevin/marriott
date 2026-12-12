package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.textStyles
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.core.resolver.MRTContentResolverImpl
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateListErrorMessageActions
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateListErrorMessageItem
import com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items.RoomRateListErrorScenario

@Composable
fun RoomRateListErrorMessageView(
    modifier: Modifier = Modifier,
    roomRateListErrorMessageItem: RoomRateListErrorMessageItem
) {
    // As per Jira CNAPP-1393, if no available dates, just show no available room message, instead of changing to new
    // dates
    if (roomRateListErrorMessageItem.errorType == RoomRateListErrorScenario.NEW_DATES) {
        RoomRateListNoAvailableRoomError(
            title = stringResource(R.string.GROUP_RESERVATION_NO_AVAILABLE_ROOM_TITLE),
            message = stringResource(R.string.GROUP_RESERVATION_NO_AVAILABLE_ROOM_MESSAGE)
        )
    } else {
        RoomRateListActionableError(modifier, roomRateListErrorMessageItem)
    }
}

@Composable
fun RoomRateListActionableError(
    modifier: Modifier = Modifier,
    roomRateListErrorMessageItem: RoomRateListErrorMessageItem
) {
    Column(
        modifier = modifier
            .padding(top = 48.dp)
            .padding(horizontal = generalDimens.space_xxlarge)
            .fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = roomRateListErrorMessageItem.errorMessage,
            style = textStyles.textBodySmall,
            textAlign = TextAlign.Center
        )
        SecondaryButton(
            modifier = Modifier.padding(generalDimens.space_large),
            label = stringResource(roomRateListErrorMessageItem.errorType.buttonText),
            type = SecondaryButton.Type.SMALL,
            action = {
                roomRateListErrorMessageItem.getItemActionCallback().onErrorActionSelected(
                    roomRateListErrorMessageItem.errorType
                )
            }
        )
    }
}

@Composable
fun RoomRateListNoAvailableRoomError(
    modifier: Modifier = Modifier,
    title: String,
    message: String
) {
    Column(
        modifier = modifier
            .padding(generalDimens.space_xlarge)
            .fillMaxWidth()
            .padding(vertical = generalDimens.space_xxlarge),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = title,
            style = textStyles.textBodyMedium,
            textAlign = TextAlign.Center
        )
        Text(
            modifier = Modifier.padding(top = generalDimens.space_medium),
            text = message,
            style = textStyles.textBodySmallAlt,
        )
    }
}

@MrtPreview
@Composable
private fun RoomRateListNoAvailableRoomErrorPreview() {
    BonvoyTheme {
        RoomRateListErrorMessageView(
            roomRateListErrorMessageItem = RoomRateListErrorMessageItem(
                errorType = RoomRateListErrorScenario.NEW_DATES,
                contentResolver = MRTContentResolverImpl(LocalContext.current),
                actions = object : RoomRateListErrorMessageActions {
                    override fun onErrorActionSelected(errorType: RoomRateListErrorScenario) {
                        TODO("Not yet implemented")
                    }
                }
            )
        )
    }
}

@MrtPreview
@Composable
private fun RoomRateListActionableErrorPreview() {
    BonvoyTheme {
        RoomRateListErrorMessageView(
            roomRateListErrorMessageItem = RoomRateListErrorMessageItem(
                errorType = RoomRateListErrorScenario.RETRY,
                contentResolver = MRTContentResolverImpl(LocalContext.current),
                actions = object : RoomRateListErrorMessageActions {
                    override fun onErrorActionSelected(errorType: RoomRateListErrorScenario) {
                        TODO("Not yet implemented")
                    }
                }
            )
        )
    }
}
