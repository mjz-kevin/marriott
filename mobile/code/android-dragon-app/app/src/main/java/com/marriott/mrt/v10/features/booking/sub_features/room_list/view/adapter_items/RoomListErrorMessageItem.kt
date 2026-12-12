package com.marriott.mrt.v10.features.booking.sub_features.room_list.view.adapter_items

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_components.composables.SecondaryButton
import com.marriott.mrt.bonvoy_components.composables.Text
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme
import com.marriott.mrt.bonvoy_components.theme.BonvoyTheme.generalDimens
import com.marriott.mrt.bonvoy_components.theme.MrtPreview
import com.marriott.mrt.v10.features.booking.sub_features.room_list.view_model.RoomListIntent

/**
 * UI to display the messaging for the various error scenarios on the RoomList screen
 *
 * https://jira.marriott.com/browse/FSD-80961
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/clalt5xh9013m0128bbpq4yuh/play
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/cl8xe8y0o051z01zve0xsahde/play
 */
data class RoomListErrorMessageItem(
    val errorType: RoomListErrorScenario,
    private val maxOccupancyError: String? = null,
) : RoomListComposeItem {

    @Composable
    override fun Content(processIntent: (RoomListIntent) -> Unit) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = generalDimens.space_demi_xxlarge)
                .padding(horizontal = generalDimens.space_xxlarge),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(
                modifier = Modifier.fillMaxWidth(),
                text = maxOccupancyError ?: stringResource(errorType.message),
                type = Text.Type.BODY,
                textSize = Text.Size.SMALL,
                textAlign = TextAlign.Center,
            )

            SecondaryButton(
                modifier = Modifier
                    .padding(top = generalDimens.space_large)
                    .wrapContentSize()
                    .padding(horizontal = generalDimens.space_large),
                label = stringResource(errorType.buttonText),
                type = SecondaryButton.Type.SMALL,
                action = {
                    processIntent(RoomListIntent.OnErrorActionSelected(errorType))
                },
            )
        }
    }
}

@MrtPreview
@Composable
private fun RoomListErrorMessageItemPreview() {
    BonvoyTheme {
        Box(modifier = Modifier.fillMaxSize()) {
            RoomListErrorMessageItem(RoomListErrorScenario.RETRY)
        }
    }
}

/**
 * Types of Errors includes a message and button text
 */
enum class RoomListErrorScenario(
        val message: Int,
        val buttonText: Int
) {
    CHANGE_FILTERS(
            R.string.ROOM_LIST_FILTER_NO_RESULTS_DESCRIPTION,
            R.string.ROOM_LIST_FILTER_NO_RESULTS_BUTTON,
    ),
    RETRY(
            R.string.GENERAL_RETRY_MESSAGE,
            R.string.GENERAL_RETRY_BUTTON,
    ),
    EDIT_GUESTS(
            R.string.MAXIMUM_OCCUPANCY_GENERIC_TEXT,
            R.string.EDIT_GUESTS,
    ),
    NEW_DATES(
            R.string.ROOM_LIST_DATES_ERROR,
            R.string.ROOM_SELECTION_NO_ROOMS_BUTTON,
    )
}
