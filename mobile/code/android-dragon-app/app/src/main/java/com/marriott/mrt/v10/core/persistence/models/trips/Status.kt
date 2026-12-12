package com.marriott.mrt.v10.core.persistence.models.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidOrderInfo.BasicInformation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ReservationStayStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayReservationStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsStayStatusType
import com.marriott.mrt.core.extensions.getOrFalse

enum class Status(val value: String) {
    CHECK_IN_ELIGIBLE("checkInEligible"),
    CHECK_OUT_ELIGIBLE("checkOutEligible"),
    CHECK_IN_MODIFIABLE("checkInModifiable"),
    CHECK_OUT_MODIFIABLE("checkOutModifiable"),
    CANCELED("cancelled"),
    NONE("none"),
    BOOKED("booked"),
    RESERVED("Reserved");

    companion object {

        /**
         * Maps an api value to Status.
         *
         * @param apiValue the status value.
         */
        fun from(apiValue: String?): Status {
            return values().find { status -> status.value.equals(apiValue, ignoreCase = true) }
                    ?: NONE
        }

        /**
         * Determines the trip's status
         * @param stayStatus: the trip's stay statuses
         * @param basicInfo: the basic information for the trip item
         */
        @Deprecated(
                "Only compatible with [TripDetailsModel] which is deprecated.",
                replaceWith = ReplaceWith(
                        "getTripStatus(basicInfo, guestStayStatus, reservationStatus)"
                )
        )
        fun getTripStatus(
                stayStatus: ReservationStayStatus?,
                basicInfo: BasicInformation?
        ): Status = when {
            stayStatus == null -> NONE
            stayStatus.status == HotelOpsStayStatusType.CHECK_IN_ELIGIBLE -> CHECK_IN_ELIGIBLE
            stayStatus.status == HotelOpsStayStatusType.CHECK_IN_MODIFIABLE -> CHECK_IN_MODIFIABLE
            stayStatus.status == HotelOpsStayStatusType.CHECK_OUT_ELIGIBLE -> CHECK_OUT_ELIGIBLE
            basicInfo?.isModifiable.getOrFalse() &&
                    stayStatus.reservationStatus == HotelOpsStayReservationStatus.CHECKED_OUT -> CHECK_OUT_MODIFIABLE

            !basicInfo?.cancellationNumber.isNullOrEmpty() -> CANCELED
            else -> NONE

        }

        /**
         * Determines the trip's status
         * @param basicInfo: the reservation's basic info
         * @param guestStayStatus: the guest's stay status
         * @param reservationStatus: the reservation status
         */
        fun getTripStatus(
                basicInfo: ReservationBasicInfo,
                guestStayStatus: GuestStayStatus?,
                reservationStatus: ReservationStatus?,
        ): Status = when {
            guestStayStatus == null || guestStayStatus == GuestStayStatus.NONE -> NONE
            guestStayStatus == GuestStayStatus.CHECK_IN_ELIGIBLE -> CHECK_IN_ELIGIBLE
            guestStayStatus == GuestStayStatus.CHECK_IN_MODIFIABLE -> CHECK_IN_MODIFIABLE
            guestStayStatus == GuestStayStatus.CHECK_OUT_ELIGIBLE -> CHECK_OUT_ELIGIBLE
            basicInfo.isModifiable.getOrFalse() &&
                    reservationStatus == ReservationStatus.CHECKED_OUT -> CHECK_OUT_MODIFIABLE

            !basicInfo.cancellationNumber.isNullOrEmpty() -> CANCELED
            else -> NONE
        }
    }
}
