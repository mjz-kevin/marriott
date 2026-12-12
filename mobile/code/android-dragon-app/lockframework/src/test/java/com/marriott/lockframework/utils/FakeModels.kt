package com.marriott.lockframework.utils

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.RoomKey
import java.util.Date

/**
 * Sets up a RoomKey object for the VendorManager tests.
 * @param confirmationNumber the confirmation number for the roomkey
 * @param roomNumber the room number associated with the roomkey
 * @param vendor the vendor of the roomkey: Defaults to Ving
 */
fun setupRoomKey(
        vendor: MobileKeyVendor,
        confirmationNumber: String = "confirmationNumber",
        roomNumber: String = "101",
): RoomKey = RoomKey(
        confirmationNumber = confirmationNumber,
        vendor = vendor,
        dateIssued = Date(),
        expirationDate = Date(),
        roomNumber = roomNumber,
        extras = mapOf(
                "PermissionId" to "100"
        )
)
