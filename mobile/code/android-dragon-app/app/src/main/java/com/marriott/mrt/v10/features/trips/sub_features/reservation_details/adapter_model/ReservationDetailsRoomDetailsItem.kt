package com.marriott.mrt.v10.features.trips.sub_features.reservation_details.adapter_model

import com.marriott.components.generic_adapter.GenericItem
import com.marriott.components.generic_adapter.GenericItemActionCallback
import com.marriott.mrt.v10.ui.common.recycler_view.adapter_model.RoomGalleryTileComposeItem

/**
 * Generic item that loads stay details and property info and displays the room description
 * and a scrollable list of room photos.
 *
 * @property confirmationNumber The trip id of the reservation.
 * @property roomDescription The description of the room.
 * @property propertyCode The marsha code of the property.
 * @property galleryItems The list of gallery items to be displayed.
 * @property action The action to be performed when the item is clicked.
 * @property galleryActions The actions to be performed on the gallery images in the carousel
 */
class ReservationDetailsRoomDetailsItem(
    val confirmationNumber: String,
    val roomDescription: String?,
    val propertyCode: String?,
    val galleryItems: List<RoomGalleryTileComposeItem>,
    val action: ReservationDetailsRoomDetailsActions,
    val galleryActions: ReservationDetailsRoomDetailsActions,
) : GenericItem() {

    var startingPos: Int = 0

    override fun getLayoutId() = 0
    override fun getItemActionCallback() = action
}

/**
 * The actions supported by [ReservationDetailsRoomDetailsItem].
 */
interface ReservationDetailsRoomDetailsActions : GenericItemActionCallback {
    fun onRoomDetailsClicked(confirmationNumber: String)
}
