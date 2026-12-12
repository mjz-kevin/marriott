package com.marriott.lockframework.v2.extension

import com.legic.mobile.sdk.api.types.NeonFile

enum class NeonDataType(val key: String) {
    RESERVATION_NUMBER(key = "ReservationNumber"),
    ROOM_NUMBER(key = "RoomNumber"),
    KEY_ISSUE_DATE(key = "TimeStampUTC"),
    KEY_EXPIRATION_DATE(key = "CheckoutDateUTC")
}

/**
 * Convenience function in access the metadata contained in
 * the Legic Neon Files.
 *
 * See [NeonDataType] for pertinent metadata fields
 */
fun NeonFile.dataForType(type: NeonDataType): String? =
        this.metaData[type.key]?.stringValue
