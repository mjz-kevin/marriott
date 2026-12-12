package com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.adapter_items

import androidx.compose.runtime.Composable
import com.marriott.mrt.R
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view.RoomListAccessibleMessage
import com.marriott.mrt.v10.features.booking.sub_features.room_list.onepage.view_model.RoomListIntent

/**
 * Room List Accessible Room Message Tile Item.
 *
 * @param requestAsAddOn When TRUE the copy displayed will inform the user
 *                       to request an accessible room on Review Reservation as an add-on.
 *                       When FALSE the copy displayed will inform the user to
 *                       view accessible rooms on this screen by selecting "Room Type" button.
 */
data class AccessibleRoomMessageItem(
    private val requestAsAddOn: Boolean
) : RoomListComposeItem {

    @Composable
    override fun Content(
        processIntent: (RoomListIntent) -> Unit,
    ) {
        RoomListAccessibleMessage(
            message = if (requestAsAddOn) {
                R.string.ACCESSIBLE_ROOM_INSTRUCTIONS_RATE_LIST
            } else {
                R.string.ROOM_LIST_ACCESSIBLE_ROOM_TYPE_MESSAGE
            },
        )
    }

    companion object {

        /**
         * Returns a [AccessibleRoomMessageItem] is a message should be displayed on Room List.
         * This is static in order to scope and encapsulate this logic to this class.
         *
         * Only displays for ERS properties that have accessible rooms
         * OR non-ERS && non-Max hotels.
         */
        fun getMessageItem(
            isERS: Boolean,
            hasAccessibleRoomAttributes: Boolean,
            isMaxHotel: Boolean
        ): AccessibleRoomMessageItem? {
            if (isMaxHotel || (isERS && !hasAccessibleRoomAttributes)) {
                // max hotels do NOT currently support booking accessible rooms
                // ERS hotels without any accessible rooms should NOT display the message
                return null
            }

            return AccessibleRoomMessageItem(requestAsAddOn = !isERS)
        }
    }
}
