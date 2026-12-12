package com.marriott.mrt.v10.features.booking.sub_features.group_reservations.room_rate_list.view.adapter_items

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.R
import com.marriott.mrt.core.resolver.MRTContentResolver

/**
 * UI to display the messaging for the various error scenarios on the RoomList screen
 *
 * https://jira.marriott.com/browse/FSD-80961
 * https://marriott.invisionapp.com/console/N.App-Redesign---Commerce-ckqn0bo5n9qh201xeb70kxw6v/clalt5xh9013m0128bbpq4yuh/play
 * https://marriott.invisionapp.com/console/Marriott-Native-Library-3.0-ckqn0bo9zges901y4c7y8b9y7/cl8xe8y0o051z01zve0xsahde/play
 */
data class RoomRateListErrorMessageItem(
    val errorType: RoomRateListErrorScenario,
    private val maxOccupancyError: String? = null,
    private val contentResolver: MRTContentResolver,
    private val actions: RoomRateListErrorMessageActions
) : GenericItem() {

    val errorMessage = maxOccupancyError ?: contentResolver.getString(errorType.message)

    override fun getLayoutId() = 0

    override fun getItemActionCallback() = actions

}

/**
 * Types of Errors includes a message and button text
 */
enum class RoomRateListErrorScenario(
    val message: Int,
    val buttonText: Int
) {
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

interface RoomRateListErrorMessageActions : GenericItemActionCallback {
    fun onErrorActionSelected(errorType: RoomRateListErrorScenario)
}
