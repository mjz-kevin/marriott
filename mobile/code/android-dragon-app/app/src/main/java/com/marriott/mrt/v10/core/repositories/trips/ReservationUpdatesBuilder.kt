package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.v10.core.models.persistence.property.PropertyInfoDao
import com.marriott.mrt.v10.core.models.persistence.property.PropertyPoliciesDao
import com.marriott.mrt.v10.core.persistence.daos.config.ConfigDao
import com.marriott.mrt.v10.core.persistence.daos.suite_night.NUAStatusDao
import com.marriott.mrt.v10.core.persistence.daos.user.RewardsDao
import com.marriott.mrt.v10.core.persistence.models.config.ConfigModel
import com.marriott.mrt.v10.core.persistence.models.mobile_key.MobileKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationDetails
import com.marriott.mrt.v10.core.persistence.models.trips.Status
import com.marriott.mrt.v10.core.persistence.models.trips.StayStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdate
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.features.trips.common.extensions.isCheckoutEligibleOrLater
import com.marriott.mrt.v10.features.trips.common.extensions.isKeyShareSupported
import com.marriott.mrt.v10.features.trips.common.extensions.isStandardCheckoutTimeSelected
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.features.trips.common.util.TripUtils.isPropertyExcludedForOnity
import javax.inject.Inject

/**
 * Builds a map of [TripUpdateType] to [TripUpdateModel] for a given reservation.
 *
 * Evaluates multiple update categories — informational banners, mobile key status,
 * late checkout eligibility, and Nightly Upgrade Award (NUA) status — and merges
 * them with any previously persisted updates to preserve user-acknowledged state.
 */
class ReservationUpdatesBuilder @Inject constructor(
    private val mobileKeyRepository: MobileKeyRepository,
    private val nuaStatusDao: NUAStatusDao,
    private val propertyInfoDao: PropertyInfoDao,
    private val propertyPoliciesDao: PropertyPoliciesDao,
    private val rewardsDao: RewardsDao,
    private val configDao: ConfigDao,
    private val contentResolver: MRTContentResolver,
    private val dateResolver: MRTDateResolver,
) {

    /**
     * Builds the full set of trip updates for a single reservation.
     *
     * Collects updates from info, mobile key, late checkout, and NUA sources.
     * If an update already exists in [existingModel] with the same content, the
     * existing [TripUpdateModel] is reused to preserve read/dismissed state.
     *
     * @param reservationDetails the current reservation details to evaluate.
     * @param existingModel the previously cached reservation details, used to carry forward existing update state.
     * @param customerId the customer identifier, used for rewards-based eligibility checks.
     * @param startDate the reservation start date string.
     * @param endDate the reservation end date string.
     * @param propertyCode the hotel property code.
     * @param hasGuestSkippedTheDesk whether the guest has opted to skip the front desk.
     * @return a map of [TripUpdateType] to [TripUpdateModel] containing all applicable updates.
     */
    suspend fun buildReservationUpdates(
        reservationDetails: ReservationDetails,
        existingModel: ReservationDetails?,
        customerId: String,
        startDate: String,
        endDate: String,
        propertyCode: String,
        hasGuestSkippedTheDesk: Boolean
    ): Map<TripUpdateType, TripUpdateModel> {
        val updates = mutableListOf<TripUpdate>()
        val config = configDao.config()
        val isInStay = TripUtils.isInStay(
            startDate = startDate,
            endDate = endDate,
            dateResolver = dateResolver
        )

        val existingUpdates = existingModel?.basicInfo?.updates

        //Info
        getInfoReservationUpdates(reservationDetails)?.let {
            updates += it
        }
        //Mobile Key
        getMobileKeyUpdates(
            reservationDetails = reservationDetails,
            propertyCode = propertyCode,
            config = config,
            isInStay = isInStay,
            hasGuestSkippedTheDesk = hasGuestSkippedTheDesk
        )?.let {
            updates += it
        }
        //Late Check Out
        getLateCheckoutUpdates(
            reservationDetails = reservationDetails,
            customerId = customerId,
            propertyCode = propertyCode,
            config = config,
            isInStay = isInStay
        )?.let {
            updates += it
        }
        //Nightly Upgrade Award
        getNUAUpdates(reservationDetails.basicInfo.tripId)?.let {
            updates += it
        }
        val tripUpdateModels = updates.map { newUpdate ->
            existingUpdates?.get(newUpdate.type)?.takeIf {
                it.tripUpdate == newUpdate
            } ?: TripUpdateModel(newUpdate)
        }

        return tripUpdateModels.associateBy { it.tripUpdate.type }
    }

    /**
     * Determines the informational banner update for the reservation, if applicable.
     *
     * Returns a "thanks for staying" update when the reservation is in a checkout-modifiable
     * state or has been physically checked out. Distinguishes between OTA and non-OTA reservations.
     *
     * @param reservationDetails the reservation details to evaluate.
     * @return a [TripUpdate] for the info banner, or `null` if none applies.
     */
    private fun getInfoReservationUpdates(reservationDetails: ReservationDetails): TripUpdate? {
        val isCheckOutModifiable = reservationDetails.tripStatus == Status.CHECK_OUT_MODIFIABLE
        val isPhysicallyCheckedOut =
            reservationDetails.stayInfo?.stayStatus == StayStatus.PHYSICAL_CHECKED_OUT

        return if (isCheckOutModifiable || isPhysicallyCheckedOut) {
            if (reservationDetails.basicInfo.isOTA) {
                TripUpdate.THANKS_FOR_STAYING_OTA
            } else {
                TripUpdate.THANKS_FOR_STAYING
            }
        } else {
            null
        }
    }

    /**
     * Determines the mobile key update for the reservation, if applicable.
     *
     * Evaluates Bluetooth availability, Onity property exclusion, mobile key request status,
     * pre-arrival eligibility, front-desk requirements, and key-ready state to return the
     * appropriate mobile key [TripUpdate].
     *
     * @param reservationDetails the reservation details to evaluate.
     * @param propertyCode the hotel property code, checked against Onity exclusion lists.
     * @param config the app configuration model containing feature flags and exclusion lists.
     * @param isInStay whether the guest is currently within the stay window.
     * @param hasGuestSkippedTheDesk whether the guest has opted to skip the front desk.
     * @return a [TripUpdate] for mobile key status, or `null` if none applies.
     */
    private suspend fun getMobileKeyUpdates(
        reservationDetails: ReservationDetails,
        propertyCode: String,
        config: ConfigModel?,
        isInStay: Boolean,
        hasGuestSkippedTheDesk: Boolean
    ): TripUpdate? {
        val status = reservationDetails.tripStatus
        val stayStatus = reservationDetails.stayInfo?.stayStatus
        val onityExclusion = config?.onityExclusionListForMobileKey.orEmpty()
        val mobileKey =
            mobileKeyRepository.keyForConfirmationNumber(reservationDetails.basicInfo.tripId)
        val mobileKeyStatus = reservationDetails.mobileKeyInfo?.mobileKeyStatus
        val isPreArrival =
            !isInStay && (status == Status.NONE || status == Status.BOOKED || status == Status.RESERVED)

        return when {
            !reservationDetails.stayInfo?.isMobileKeySupported.getOrFalse() || !DeviceUtils.hasBluetooth() ||
                propertyCode.isPropertyExcludedForOnity(onityExclusion) -> null

            isMobileKeyRequested(
                isInStay = isInStay,
                status = status,
                stayStatus = stayStatus ?: StayStatus.NONE,
                mobileKeyStatus = mobileKeyStatus
            ) -> TripUpdate.REQUESTED_MOBILE_KEY

            (isPreArrival || status == Status.CHECK_IN_ELIGIBLE) && stayStatus != StayStatus.PHYSICAL_CHECKED_IN -> TripUpdate.LEARN_MORE

            shouldShowFrontDesk(
                hasGuestSkippedTheDesk = hasGuestSkippedTheDesk,
                mobileKeyStatus = mobileKeyStatus
            ) -> TripUpdate.FRONT_DESK

            mobileKeyStatus == MobileKeyStatus.KEY_READY && mobileKey != null && !reservationDetails.isCheckoutEligibleOrLater() -> {
                if (reservationDetails.isKeyShareSupported()) {
                    TripUpdate.SHARE_MOBILE_KEY
                } else {
                    TripUpdate.ALL_SET
                }
            }

            else -> null
        }
    }

    /**
     * Checks whether the mobile key has been requested for the reservation.
     *
     * The key is considered requested when the guest has completed mobile check-in
     * (or is in-stay) and the mobile key status is [MobileKeyStatus.KEY_REQUESTED].
     *
     * @param status the current reservation [Status].
     * @param isInStay whether the guest is currently within the stay window.
     * @param stayStatus the current [StayStatus] of the reservation.
     * @param mobileKeyStatus the current [MobileKeyStatus], if available.
     * @return `true` if the mobile key has been requested under the expected conditions.
     */
    private fun isMobileKeyRequested(
        status: Status,
        isInStay: Boolean,
        stayStatus: StayStatus,
        mobileKeyStatus: MobileKeyStatus?
    ): Boolean = (status == Status.CHECK_IN_MODIFIABLE || isInStay) &&
        stayStatus == StayStatus.MOBILE_CHECKED_IN &&
        mobileKeyStatus == MobileKeyStatus.KEY_REQUESTED

    /**
     * Determines whether the front-desk banner should be shown to the guest.
     *
     * The banner is displayed when the guest has not skipped the desk and the
     * mobile key has been requested but is not yet ready.
     *
     * @param hasGuestSkippedTheDesk `true` if the guest can skip the desk and proceed to the room directly.
     * @param mobileKeyStatus the current status of the mobile key.
     * @return `true` if the front-desk update should be shown.
     */
    private fun shouldShowFrontDesk(
        hasGuestSkippedTheDesk: Boolean,
        mobileKeyStatus: MobileKeyStatus?
    ): Boolean = !hasGuestSkippedTheDesk && mobileKeyStatus == MobileKeyStatus.KEY_REQUESTED

    /**
     * Determines the late checkout update for the reservation, if applicable.
     *
     * Looks up property info, property policies, and user rewards to evaluate
     * late checkout eligibility. When eligible, delegates to [lateCheckoutUpdate]
     * to resolve the specific update variant.
     *
     * @param reservationDetails the reservation details to evaluate.
     * @param customerId the customer identifier, used to retrieve rewards information.
     * @param propertyCode the hotel property code, used to look up property info and policies.
     * @param config the app configuration model containing late checkout feature flags.
     * @param isInStay whether the guest is currently within the stay window.
     * @return a [TripUpdate] for late checkout status, or `null` if the guest is not eligible.
     */
    private suspend fun getLateCheckoutUpdates(
        reservationDetails: ReservationDetails,
        customerId: String,
        propertyCode: String,
        config: ConfigModel?,
        isInStay: Boolean
    ): TripUpdate? {
        val propertyInfo = propertyInfoDao.getPropertyInfo(propertyCode)
        val propertyPolicies = propertyPoliciesDao.propertyPolicies(propertyCode)
        val isLateCheckoutEligible = TripUtils.isLateCheckoutEligible(
            propertyInfo = propertyInfo,
            userRewards = rewardsDao.rewards(customerId),
            config = config,
            resDetails = reservationDetails,
        )

        return if (isLateCheckoutEligible && propertyPolicies != null) {
            val isStandardCheckout = reservationDetails.isStandardCheckoutTimeSelected(
                propertyPolicies = propertyPolicies,
                dateResolver = dateResolver,
                contentResolver = contentResolver
            )
            val isInStayOrCheckedIn =
                isInStay || reservationDetails.tripStatus == Status.CHECK_IN_MODIFIABLE
            lateCheckoutUpdate(
                reservationDetails,
                isInStayOrCheckedIn,
                isStandardCheckout
            )
        } else {
            null
        }
    }

    /**
     * Resolves the specific late checkout [TripUpdate] variant based on reservation state.
     *
     * Returns the appropriate update depending on whether the guest is in-stay or
     * checkout-eligible, whether a standard checkout time is selected, and whether
     * a late checkout has been requested or granted.
     *
     * @param reservationDetails the reservation details to evaluate.
     * @param isInStayOrCheckedIn whether the guest is currently in-stay or has checked in.
     * @param isStandardCheckout whether the currently selected checkout time is the standard (default) time.
     * @return a [TripUpdate] for the late checkout state, or `null` if no update applies.
     */
    private fun lateCheckoutUpdate(
        reservationDetails: ReservationDetails,
        isInStayOrCheckedIn: Boolean,
        isStandardCheckout: Boolean
    ) = when {
        (isInStayOrCheckedIn || reservationDetails.tripStatus == Status.CHECK_OUT_ELIGIBLE) && isStandardCheckout -> TripUpdate.NOT_REQUESTED_CHECK_OUT_ELIGIBLE
        // LCO was requested during mobile check-in and is granted.
        isInStayOrCheckedIn && reservationDetails.stayInfo?.isLateCheckoutConfirmed.getOrFalse() -> TripUpdate.GRANTED_CHECK_IN_MODIFIABLE
        // LCO was requested during mobile check-in but not granted yet.
        reservationDetails.tripStatus == Status.CHECK_IN_MODIFIABLE && reservationDetails.stayInfo?.hasUserSetCheckOutTime.getOrFalse() -> TripUpdate.REQUESTED_CHECK_IN_MODIFIABLE
        reservationDetails.tripStatus == Status.CHECK_OUT_ELIGIBLE -> when {
            // LCO was granted to guest
            reservationDetails.stayInfo?.isLateCheckoutConfirmed.getOrFalse() -> TripUpdate.GRANTED_CHECK_OUT_ELIGIBLE
            // LCO was requested but not granted
            reservationDetails.stayInfo?.hasUserSetCheckOutTime.getOrFalse() -> TripUpdate.REQUESTED_CHECK_OUT_ELIGIBLE
            else -> null
        }
        // LCO was not requested during mobile check-in
        else -> null
    }

    /**
     * Retrieves the Nightly Upgrade Award (NUA) update for the reservation, if applicable.
     *
     * Looks up the NUA status for the given trip and maps it to the corresponding [TripUpdate].
     *
     * @param tripId the confirmation number of the reservation.
     * @return a [TripUpdate] for the NUA status, or `null` if no NUA status exists.
     */
    private suspend fun getNUAUpdates(tripId: String): TripUpdate? {
        val nuaStatus = nuaStatusDao.getNuaTripStatus(tripId)
        return TripUpdate.forNUATripStatus(nuaStatus?.status)
    }
}
