package com.marriott.mrt.v10.features.trips.sub_features.check_in

import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.trips.HousekeepingSelection
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripsHousekeepingDetails
import com.marriott.mrt.v10.features.trips.sub_features.check_in.view_model.LateCheckoutTimes
import com.marriott.mrt.v10.model.property.HousekeepingType
import com.marriott.mrt.v10.model.property.PropertyHousekeepingModel
import com.marriott.mrt.v10.model.property.PropertyInfoModel
import com.marriott.mrt.v10.model.property.PropertyPoliciesModel

object CheckInUtils {

    object Currency {
        private const val CURRENCY_CODE_NONE = "none"

        /**
         * Determines whether we display currency selection.
         *
         * When DTT is enabled, we check isCurrencyChangeAllowed
         *
         * Conditions when DTT is not enabled:
         *  - property currency is not null or empty (property info model)
         *  - alt property currency (altCurrencyCode) is not null or empty
         *  - alt property currency is not `None`
         *  - alt property currency != property currency
         */
        fun shouldAllowCurrencySelection(
                isTripsDTTEnabled: Boolean,
                tripDetails: TripDetailsModel,
                propertyInfo: PropertyInfoModel
        ): Boolean {
            return if (isTripsDTTEnabled) {
                tripDetails.currency.isCurrencyChangeAllowed.getOrFalse()
            } else {
                !propertyInfo.currency.isNullOrEmpty() &&
                        tripDetails.currency.altCurrencyCode.isNullOrEmpty().not() &&
                        !CURRENCY_CODE_NONE.equals(tripDetails.currency.altCurrencyCode, true) &&
                        !propertyInfo.currency.equals(tripDetails.currency.altCurrencyCode, true)
            }
        }
    }

    object LateCheckout {
        private const val STAY_OPTIONS_CHECKOUT_11AM = "11:00"
        private const val STAY_OPTIONS_CHECKOUT_12PM = "12:00"

        val PropertyPoliciesModel?.standardCheckOutTime: LateCheckoutTimes
            get() {
                val checkOutTime = this?.checkOutTime.orEmpty()

                return when {
                    checkOutTime.contains(STAY_OPTIONS_CHECKOUT_11AM) -> LateCheckoutTimes.LATE_CHECKOUT_TIME_11_AM
                    checkOutTime.contains(STAY_OPTIONS_CHECKOUT_12PM) -> LateCheckoutTimes.LATE_CHECKOUT_TIME_12_PM
                    else -> LateCheckoutTimes.LATE_CHECKOUT_TIME_11_AM
                }
            }
    }

    object Housekeeping {
        /**
         * The property's housekeeping plan, e.g. Plan A, Plan B
         *
         * When [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED] is Recipe B/C, we get this data from [TripDetailsModel].
         * Otherwise, we get this data from [PropertyHousekeepingModel].
         *
         * @param propertyHousekeeping property housekeeping data
         * @param tripDetails trip details data
         * @param isTripsDTTEnabled true if the trips DTT feature flag is enabled
         */
        fun getPropertyPlan(
                propertyHousekeeping: PropertyHousekeepingModel?,
                tripDetails: TripDetailsModel?,
                isTripsDTTEnabled: Boolean
        ): HousekeepingType? {
            return if (isTripsDTTEnabled && tripDetails?.isPropertyMigrated.getOrFalse()) {
                tripDetails?.housekeeping?.propertyPlan
            } else {
                propertyHousekeeping?.getHousekeepingType()
            }
        }

        /**
         * Returns the guest's stay selection for Housekeeping.
         *
         * This is used to determine whether 'Accepted' or 'Declined' radio button should be selected when loading Check In.
         *
         * @param propertyPlan the property's housekeeping plan, e.g. Plan A
         * @param tripsHousekeepingDetails the trip's housekeeping details
         * @return true if HK should show as accepted, otherwise false
         */
        fun getHousekeepingStaySelection(
                propertyPlan: HousekeepingType?,
                tripsHousekeepingDetails: TripsHousekeepingDetails
        ): Boolean = if (tripsHousekeepingDetails.optionSelected != HousekeepingSelection.NONE) {
            tripsHousekeepingDetails.optionSelected == HousekeepingSelection.ACCEPTED
        } else {
            propertyPlan?.isPlanA().getOrFalse()
        }

        /**
         * Whether housekeeping services are available during the stay
         *
         * When [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED] is Recipe B/C, this logic is handled by API
         * and we can use [TripsHousekeepingDetails.isHousekeepingOffered].
         * Otherwise, we need to determine this using [propertyPlan] and [lengthOfStay].
         *
         * @param isTripsDTTEnabled true if the Trips DTT Flag is ON
         * @param isPropertyMigrated true if the trip is migrated to ACRS
         * @param housekeepingDetails information about housekeeping for the guest's stay
         * @param propertyPlan the property's housekeeping plan, e.g. Plan A
         * @param lengthOfStay the trip's length of stay.
         */
        fun isHousekeepingAvailable(
                isTripsDTTEnabled: Boolean,
                isPropertyMigrated: Boolean,
                housekeepingDetails: TripsHousekeepingDetails?,
                propertyPlan: HousekeepingType?,
                lengthOfStay: Int,
        ): Boolean {
            return if (isTripsDTTEnabled && isPropertyMigrated) {
                housekeepingDetails?.isHousekeepingOffered.getOrFalse()
            } else {
                when (propertyPlan) {
                    HousekeepingType.PLAN_A_EVERY_OTHER_DAY -> (lengthOfStay > 2)
                    HousekeepingType.PLAN_A_DAILY,
                    HousekeepingType.PLAN_B -> (lengthOfStay > 1)
                    else -> false
                }
            }
        }

        /**
         * Whether the guest can modify their Housekeeping selection during check-in flow.
         *
         * When [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED] is Recipe B/C, this logic is handled by API
         * and we can use [TripsHousekeepingDetails.isModifiable].
         *
         * @param tripDetails trip details data
         * @param propertyPlan the property's housekeeping plan, e.g. Plan A
         * @param isTripsDTTEnabled true if the trips DTT feature flag is enabled
         * @param isShortStay true if housekeepingType is PLAN_A_EVERY_OTHER_DAY and the length of stay is 2
         */
        fun isHousekeepingModifiable(
                tripDetails: TripDetailsModel,
                propertyPlan: HousekeepingType?,
                isTripsDTTEnabled: Boolean,
                isShortStay: Boolean,
        ): Boolean {
            return if (isTripsDTTEnabled && tripDetails.isPropertyMigrated.getOrFalse()) {
                tripDetails.housekeeping.isModifiable.getOrFalse()
            } else {
                if (tripDetails.status == Status.CHECK_IN_MODIFIABLE) {
                    isEditCheckInHousekeepingModifiable(
                            propertyPlan = propertyPlan,
                            tripsHousekeepingDetails = tripDetails.housekeeping,
                    )
                } else {
                    isCheckInHousekeepingModifiable(tripDetails.housekeeping, isShortStay)
                }
            }
        }

        /**
         * Whether the guest can modify their HK selection during initial check-in flow.
         *
         * When [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED] is Recipe B/C, this logic is handled by API
         * and we can use [TripsHousekeepingDetails.isModifiable].
         * Otherwise, we need to determine this using the following logic:
         * - If guest changed the default HK preference during booking or prior check-in, they cannot modify it again.
         * - 2-day stays at Plan A (every other day) properties do not receive housekeeping services until after checkout.
         *
         * Note: When the fields inside [TripDetailsModel.housekeeping] are empty,
         * this means the guest did not change from the default HK preference during booking or prior check-in.
         *
         * @param tripsHousekeepingDetails the guest's housekeeping preference for a given stay.
         * @param isHousekeepingAfterStay whether housekeeping service is provided after checkout.
         */
        @Deprecated(
                "Can be removed once the Trips DTT FF is removed." +
                        "We get this information from [TripsHousekeepingDetails.isModifiable] in the future"
        )
        private fun isCheckInHousekeepingModifiable(
                tripsHousekeepingDetails: TripsHousekeepingDetails,
                isHousekeepingAfterStay: Boolean
        ): Boolean {
            // Guest did not change the default HK preference during booking
            val defaultPreferenceNotChanged = tripsHousekeepingDetails.frequencyCode.isEmpty() &&
                    tripsHousekeepingDetails.optionSelected == HousekeepingSelection.NONE &&
                    tripsHousekeepingDetails.serviceSource.isEmpty() &&
                    tripsHousekeepingDetails.serviceLevelCode.isEmpty()
            return defaultPreferenceNotChanged && !isHousekeepingAfterStay
        }

        /**
         * Whether the guest can modify their HK selection during the 'Edit Check-In' flow.
         *
         * When [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED] is Recipe B/C, this logic is handled by API
         * and we can use [TripsHousekeepingDetails.isModifiable].
         * Otherwise, we need to determine this using the following logic:
         *  - If the property is Plan A and the guest selects 'Decline', they cannot change it again.
         *  - If the property is Plan B and the guest select 'Accept', they cannot change it again.
         *
         * @param propertyPlan the property's housekeeping plan, e.g. Plan A
         * @param tripsHousekeepingDetails the trip's housekeeping details
         */
        @Deprecated(
                "Can be removed once the Trips DTT FF is removed." +
                        "We get this information from [TripsHousekeepingDetails.isModifiable] in the future"
        )
        private fun isEditCheckInHousekeepingModifiable(
                propertyPlan: HousekeepingType?,
                tripsHousekeepingDetails: TripsHousekeepingDetails
        ): Boolean {
            return when {
                // If the hotel is plan A, the default is to accept housekeeping
                propertyPlan?.isPlanA() == true -> tripsHousekeepingDetails.optionSelected == HousekeepingSelection.ACCEPTED
                // If the hotel is not plan A, it must be plan B, the default is decline
                else -> tripsHousekeepingDetails.optionSelected == HousekeepingSelection.DECLINED
            }
        }
    }
}
