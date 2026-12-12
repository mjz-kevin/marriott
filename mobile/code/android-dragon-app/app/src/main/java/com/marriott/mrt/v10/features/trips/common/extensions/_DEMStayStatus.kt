package com.marriott.mrt.v10.features.trips.common.extensions

import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.user.UserRewardsModel
import com.marriott.mrt.v10.core.repositories.dem.DEMParameter
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.DateUtils.calculateNumberOfNights
import com.marriott.mrt.v10.core.util.DateUtils.isActiveTrip
import com.marriott.mrt.v10.core.util.DateUtils.isInFuture
import com.marriott.mrt.v10.core.util.DateUtils.toCalendar
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isInStay
import com.marriott.mrt.v10.model.property.PropertyInfoModel

/**
 * Adds common Trips Params to DEMBuilder (MBOX Calls)
 *
 * @param userRewardsModel - The user rewards model
 * @param trip - The trip object for the trip
 * @param propertyInfoModel - Property info model for the trip
 * @param tripDetailsModel - TripDetailsModel for the trip
 * @param dateResolver - DateResolver to parse trip dates
 */
fun DEMParameter.Builder.addTripParams(
        userRewardsModel: UserRewardsModel?,
        trip: Trip?,
        propertyInfoModel: PropertyInfoModel?,
        tripDetailsModel: TripDetailsModel?,
        dateResolver: MRTDateResolver
): DEMParameter.Builder = apply {
    addTargetProperty(
            DEMParameter.Companion.Consumer.KEY_MRT_MEMBER_POINT_RANGE,
            userRewardsModel?.availablePoints.getOrDefault()
    )
    addTargetProperty(
            DEMParameter.Companion.Reservation.KEY_MRT_PROPERTY_CODE,
            trip?.propertyCode.orEmpty()
    )
    addTargetProperty(
            DEMParameter.Companion.Reservation.KEY_MRT_BRAND_CODE,
            propertyInfoModel?.brandCode.orEmpty()
    )
    addTargetProperty(
            DEMParameter.Companion.Reservation.KEY_MRT_PROPERTY_CITY,
            propertyInfoModel?.addressCity.orEmpty()
    )
    addTargetProperty(
            DEMParameter.Companion.Reservation.KEY_MRT_PROPERTY_COUNTRY,
            propertyInfoModel?.countryCode.orEmpty()
    )
    addTargetProperty(
            DEMParameter.Companion.Reservation.KEY_MRT_END_DATE,
            trip?.endDate.orEmpty()
    )
    dateResolver.genericDateParse(
            trip?.startDate.orEmpty()
    )?.toCalendar()?.let { startCalendar ->
        val daysToCheckIn = DateUtils.getTodayCalendar().calculateNumberOfNights(startCalendar)
        addTargetProperty(
                DEMParameter.Companion.Reservation.KEY_MRT_DAYS_TO_CHECK_IN,
                daysToCheckIn
        )
    }
    addTargetProperty(
            DEMParameter.Companion.Reservation.KEY_MRT_IS_SMB_MBOX,
            tripDetailsModel?.isSMBReservation().toString()
    )

    DEMStayStatus.forStay(
            trip = trip,
            tripDetails = tripDetailsModel,
            dateResolver = dateResolver
    )?.let {
        addTargetProperty(
                DEMParameter.Companion.Reservation.KEY_MRT_STAY_STATUS,
                it.code
        )
    }
}

/**
 * The status codes sent to Adobe DEM for targeted content based on the trip's stay status.
 */
enum class DEMStayStatus(val code: String) {
    FUTURE_STAY("FDS"),
    PRE_ARRIVAL("PAL"),
    CHECK_IN_ELIGIBLE("CIE"),
    IN_STAY("INS"),
    CHECK_OUT_ELIGIBLE("COE");

    companion object {
        fun forStay(
                trip: Trip?,
                tripDetails: TripDetailsModel?,
                dateResolver: MRTDateResolver
        ): DEMStayStatus? = when {
            trip == null || tripDetails == null -> null
            tripDetails.status == Status.CHECK_IN_ELIGIBLE &&
                    tripDetails.stayStatus != StayStatus.PHYSICAL_CHECKED_IN -> CHECK_IN_ELIGIBLE

            tripDetails.status == Status.CHECK_OUT_ELIGIBLE &&
                    tripDetails.stayStatus != StayStatus.PHYSICAL_CHECKED_OUT -> CHECK_OUT_ELIGIBLE

            isInStay(trip.startDate, trip.endDate, dateResolver) -> IN_STAY
            isActiveTrip(
                    startDate = dateResolver.genericDateParse(trip.startDate),
                    endDate = dateResolver.genericDateParse(trip.endDate)
            ) -> PRE_ARRIVAL

            dateResolver.genericDateParse(trip.startDate)?.isInFuture() == true -> FUTURE_STAY
            else -> null
        }
    }
}
