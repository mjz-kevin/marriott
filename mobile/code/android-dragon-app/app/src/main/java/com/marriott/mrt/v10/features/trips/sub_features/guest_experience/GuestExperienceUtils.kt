package com.marriott.mrt.v10.features.trips.sub_features.guest_experience

import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.sub_features.guest_experience.view_model.nested_view_model.stay_info.SonderHighlightHubMessageType
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import java.util.TimeZone

/**
 * Utility class for Guest Experience screen related work
 */
object GuestExperienceUtils {

    object StayInfo {
        /**
         * Determines if we show the room number on guest experience page.
         */
        fun shouldShowRoomNumber(
                tripDetails: TripDetailsModel
        ): Boolean {
            return tripDetails.roomDetails.roomNumber.isNotBlank() &&
                    tripDetails.mobileKeySupported &&
                    (tripDetails.stayStatus == StayStatus.PHYSICAL_CHECKED_IN || tripDetails.roomDetails.mobileKeyStatus == MobileKeyStatus.KEY_READY)
        }

        /**
         * The Sonder message to display in GE Highlight Hub.
         *  - This function assumes [trip] is a Sonder property.
         *  - There are two use cases where we show Sonder highlight message: Upcoming and during stay.
         *  - This function will return null if a Sonder message is not applicable.
         *
         * @param trip the Sonder trip
         * @param propertyInfo the property info for this reservation
         * @param dateResolver the date resolver for parsing trip dates
         * @return Sonder message, if applicable. Otherwise null.
         */
        fun getSonderMessageType(
                trip: Trip,
                propertyInfo: PropertyInfoModel,
                dateResolver: MRTDateResolver
        ): SonderHighlightHubMessageType? {
            val propertyTimeZone = propertyInfo.timeZone ?: TimeZone.getDefault()
            return when {
                TripUtils.isSonderUpcomingStay(
                        tripStartDate = trip.startDate,
                        propertyTimeZone = propertyTimeZone,
                        dateResolver = dateResolver
                ) -> SonderHighlightHubMessageType.UpcomingStay

                TripUtils.isSonderCurrentStay(
                        tripStartDate = trip.startDate,
                        tripEndDate = trip.endDate,
                        propertyTimeZone = propertyTimeZone,
                        dateResolver = dateResolver
                ) -> SonderHighlightHubMessageType.CurrentStay

                else -> null
            }
        }
    }

    object MobileKey {
        /**
         * Determines if we in a state where the user should be given the option to make an in stay mobile key request
         * Checking if mobileKeyStatus is null will help us know if the user has a mobile key already
         *
         * @param tripDetails - this [TripDetailsModel] object contains needed mobile key and stay status information
         * @param isEditMobileKeyFlagEnabled - true if we have the edit mobile key opt-in feature flag turned on
         */
        fun shouldAllowInStayMKRequest(
                tripDetails: TripDetailsModel,
                isEditMobileKeyFlagEnabled: Boolean,
        ): Boolean {
            val mobileKeyStatus = tripDetails.roomDetails.mobileKeyStatus
            val stayStatus = tripDetails.stayStatus
            val tripStatus = tripDetails.status

            return (
                    tripDetails.isInStayMobileKeyEligible &&
                            mobileKeyStatus == null &&
                            (
                                    (!isEditMobileKeyFlagEnabled && (stayStatus == StayStatus.PHYSICAL_CHECKED_IN || tripStatus == Status.CHECK_IN_MODIFIABLE)) ||
                                            (isEditMobileKeyFlagEnabled && stayStatus == StayStatus.PHYSICAL_CHECKED_IN && tripStatus != Status.CHECK_IN_MODIFIABLE)
                                    )
                    )
        }
    }
}
