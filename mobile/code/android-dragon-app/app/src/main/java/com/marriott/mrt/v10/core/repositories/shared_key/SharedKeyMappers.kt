package com.marriott.mrt.v10.core.repositories.shared_key

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSharedDigitalKeyStatus
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus

fun SharedKeyStatus.toHotelOpsSharedDigitalKeyStatus(): HotelOpsSharedDigitalKeyStatus = when (this) {
    SharedKeyStatus.INVITED -> HotelOpsSharedDigitalKeyStatus.INVITED
    SharedKeyStatus.ACCEPTED -> HotelOpsSharedDigitalKeyStatus.ACCEPTED
    SharedKeyStatus.APPROVED -> HotelOpsSharedDigitalKeyStatus.APPROVED
    SharedKeyStatus.REMOVED -> HotelOpsSharedDigitalKeyStatus.REMOVED
    SharedKeyStatus.DENIED -> HotelOpsSharedDigitalKeyStatus.DENIED
    SharedKeyStatus.PENDING_REMOVE -> HotelOpsSharedDigitalKeyStatus.UNKNOWN__
    SharedKeyStatus.EXPIRED -> HotelOpsSharedDigitalKeyStatus.EXPIRED
}

fun HotelOpsSharedDigitalKeyStatus.toSharedKeyStatus(): SharedKeyStatus? {
    return when (this) {
        HotelOpsSharedDigitalKeyStatus.ACCEPTED -> SharedKeyStatus.ACCEPTED
        HotelOpsSharedDigitalKeyStatus.APPROVED -> SharedKeyStatus.APPROVED
        HotelOpsSharedDigitalKeyStatus.DENIED -> SharedKeyStatus.DENIED
        HotelOpsSharedDigitalKeyStatus.EXPIRED -> SharedKeyStatus.EXPIRED
        HotelOpsSharedDigitalKeyStatus.INVITED -> SharedKeyStatus.INVITED
        HotelOpsSharedDigitalKeyStatus.REMOVED -> SharedKeyStatus.REMOVED
        //Unknown is not a valid state and we do not handle it.
        HotelOpsSharedDigitalKeyStatus.UNKNOWN__ -> null
    }
}
