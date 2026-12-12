package com.marriott.lockframework.v2.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.Date

/**
 * Room entity used to store references of downloaded keys
 *
 * @param confirmationNumber - the trip id associated ot the key
 * @param vendor - the mobile key vendor that issued the room key
 * @param dateIssued - date the key was issued by the vendor
 * @param expirationDate - date when key is no longer valid
 * @param roomNumber - the room number of the key, could contain other access areas by csv (e.g. "220, Concierge, Lobby, Main")
 * @param extras - stores extra information that is specific to the vendor.
 */
@Entity
data class RoomKey(
        @PrimaryKey val confirmationNumber: String,
        val vendor: MobileKeyVendor,
        val dateIssued: Date,
        val expirationDate: Date,
        val roomNumber: String,
        val extras: Map<String, String> = emptyMap()
)
