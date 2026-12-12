package com.marriott.mrt.v10.features.trips.sub_features.room_upgrade.view_model

/**
 * To handle the events related to between RoomUpgradeFragment and RoomUpgradeViewModel.
 */
sealed class RoomUpgradeEvents {

    data object BackPressed : RoomUpgradeEvents()

    data object LoadRoomUpgradeOptions : RoomUpgradeEvents()

    data object NavigateToReviewReservation : RoomUpgradeEvents()

    data class DisplayError(val message: String) : RoomUpgradeEvents()

    data class NavigateToRoomDetails(
            val tripId: String? = null,
            val propertyCode: String? = null,
            val roomType: String? = null
    ) : RoomUpgradeEvents()

    data class NavigateToPhotoFragment(
            val roomType: String,
            val imageUrl: String,
            val propertyCode: String,
            val propertyName: String?
    ) : RoomUpgradeEvents()
}
