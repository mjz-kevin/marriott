package com.marriott.mrt.v10.core.persistence.models.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ReservationStayStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayReservationStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayStatusType

enum class StayStatus(val value: String) {
    MOBILE_CHECKED_IN("MobileCheckedIn"),
    MOBILE_CHECKED_OUT("MobileCheckedOut"),
    PHYSICAL_CHECKED_IN("PhysicalCheckedIn"),
    PHYSICAL_CHECKED_OUT("PhysicalCheckedOut"),
    NONE("none");

    companion object {

        /**
         * Maps an api value to Status.
         *
         * @param apiValue the status value.
         */
        fun from(apiValue: String?): StayStatus {
            return entries.find { stayStatus ->
                stayStatus.value.equals(
                        apiValue, ignoreCase = true
                )
            } ?: NONE
        }

        /**
         * Determines the trip's [StayStatus]
         */
        fun ReservationStayStatus?.getStayStatus(): StayStatus = when {
            this == null || reservationStatus == null || status == null -> NONE
            isStayStatusMobileCheckedIn() -> MOBILE_CHECKED_IN
            isStayStatusPhysicalCheckedIn() -> PHYSICAL_CHECKED_IN
            isStayStatusMobileCheckedOut() -> MOBILE_CHECKED_OUT
            isStayStatusPhysicalCheckedOut() -> PHYSICAL_CHECKED_OUT
            else -> NONE
        }

        private fun ReservationStayStatus.isStayStatusMobileCheckedIn() =
                reservationStatus == HotelOpsStayReservationStatus.PRE_ARRIVAL && status == HotelOpsStayStatusType.CHECK_IN_MODIFIABLE

        private fun ReservationStayStatus.isStayStatusPhysicalCheckedIn() =
                reservationStatus == HotelOpsStayReservationStatus.CHECKED_IN_HOUSE && status != HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE

        private fun ReservationStayStatus.isStayStatusMobileCheckedOut() =
                reservationStatus == HotelOpsStayReservationStatus.CHECKED_IN_HOUSE && status == HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE

        private fun ReservationStayStatus.isStayStatusPhysicalCheckedOut() =
                reservationStatus == HotelOpsStayReservationStatus.CHECKED_OUT && status == HotelOpsStayStatusType.NONE

    }
}
