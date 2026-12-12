package com.marriott.mrt.v10.features.trips.common

import com.marriott.lockframework.v2.model.MobileKeyRegistrationResult
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.model.isRegistered
import com.marriott.lockframework.v2.model.toMobileKeyError
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.MobileKeyRepository
import com.marriott.mrt.v10.core.repositories.mobile_key.ReservationInfo
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MobileKeyRegistrationType
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyAnalyticsEvent
import com.marriott.mrt.v10.features.trips.sub_features.mobile_key.common.MobileKeyCardAnalytics

/**
 * An implementation of [MobileKeyDeviceRegistrator] that can be used by View Models to support Mobile Key device registration logic.
 *
 * Below is an example of how your View Model can implement [MobileKeyDeviceRegistrator] by delegation using [MobileKeyRegistratorImpl].
 * ```
 * class MyViewModel() : MobileKeyDeviceRegistrator
 *    by MobileKeyRegistratorImpl(mobileKeyRepo, mobileKeyAnalytics, pageName, optionalTag), {
 *    ...
 * }
 * ```
 *
 * @param mobileKeyRepo the mobile key repository.
 * @param mobileKeyAnalytics the mobile key analytics.
 * @param pageName the page name to be sent in analytics.
 * @param tag (optional) a tag to be used for debug logging.
 */
class MobileKeyRegistratorImpl(
        private val mobileKeyRepo: MobileKeyRepository,
        private val mobileKeyAnalytics: MobileKeyCardAnalytics,
        private val featureFlagRepository: FeatureFlagRepository,
        private val pageName: String,
        private val tag: String? = null
) : MobileKeyDeviceRegistrator {
    companion object {
        const val MOBILE_KEY_REGISTRATION_MAX_RETRY = 1
    }

    private var mkRegistrationCount = 0
    private var analyticsData: MobileKeyAnalyticsData? = null

    override suspend fun verifyDeviceRegistration(
            params: VerifyDeviceRegistrationParams,
    ): RegistrationResult = params.run {
        analyticsData = MobileKeyAnalyticsData(lockVendor, propertyCode, roomNumber, sharedKeyToken)

        if (mkRegistrationCount > 0) {
            trackMobileKeyEvent(MobileKeyAnalyticsEvent.RegistrationRetryInitiated)
        } else {
            trackMobileKeyEvent(MobileKeyAnalyticsEvent.RegistrationInitiated)
        }
        mkRegistrationCount++

        val result = mobileKeyRepo.registerDevice(
                vendor = lockVendor,
                registrationStatus = deviceRegistrationStatus,
                registrationType = registrationType,
                confirmationNumber = confirmationNumber,
                startDate = startDate,
                endDate = endDate,
                propertyCode = propertyCode,
                sharedKeyToken = sharedKeyToken
        )
        return if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_MOBILE_KEY_ENABLED)) {
            handleRegistrationResultForDTT(
                    result = result,
                    reservationInfo = ReservationInfo(
                            arrivalDate = startDate,
                            departureDate = endDate,
                            confirmationNumber = confirmationNumber,
                            propertyCode = propertyCode
                    ),
                    lockVendor = lockVendor,
                    registrationType = registrationType,
                    sharedKeyToken = sharedKeyToken,
                    isPropertyMigrated = isPropertyMigrated,
            )
        } else {
            handleRegistrationResultForMPG(
                    result = result,
                    confirmationNumber = confirmationNumber,
                    propertyCode = propertyCode,
                    startDate = startDate,
                    sharedKeyToken = sharedKeyToken,
                    lockVendor = lockVendor,
            )
        }.also {
            // track result for both DTT and MPG
            trackRegistrationResult(it)
        }
    }

    private suspend fun handleRegistrationResultForDTT(
            result: MobileKeyRegistrationResult,
            reservationInfo: ReservationInfo,
            lockVendor: MobileKeyVendor,
            registrationType: MobileKeyRegistrationType,
            sharedKeyToken: String?,
            isPropertyMigrated: Boolean?,
    ): RegistrationResult {
        return when (result) {
            is MobileKeyRegistrationResult.AlreadyRegistered -> {
                TLogger.d(tag, "Already Registered Device")

                // This is a special case for legacy properties that are already registered where the front-end needs to handle binding the device to reservation.
                if (registrationType == MobileKeyRegistrationType.CHECK_IN && isPropertyMigrated == false) {
                    bindReservation(
                            confirmationNumber = reservationInfo.confirmationNumber,
                            propertyCode = reservationInfo.propertyCode,
                            startDate = reservationInfo.arrivalDate,
                            lockVendor = lockVendor,
                            sharedKeyToken = sharedKeyToken
                    )
                } else {
                    RegistrationResult.Complete
                }
            }

            is MobileKeyRegistrationResult.Success -> {
                TLogger.d(tag, "Successfully Registered Device")
                confirmDeviceRegistration(
                        reservationInfo = reservationInfo,
                        vendor = lockVendor,
                        mkError = result.toMobileKeyError(),
                        registrationType = registrationType,
                        sharedKeyToken = sharedKeyToken,
                        isDeviceRegistered = result.isRegistered(),
                )
            }

            else -> {
                TLogger.d(tag, "Failed Registration with Vendor $result")
                val errorMessage = (result as? MobileKeyRegistrationResult.RegistrationFailed)?.error?.errorMessage().orEmpty()
                val errorResult = RegistrationResult.Error(
                        errorMessage,
                        mkRegistrationCount > MOBILE_KEY_REGISTRATION_MAX_RETRY
                )
                confirmDeviceRegistration(
                        reservationInfo = reservationInfo,
                        vendor = lockVendor,
                        mkError = result.toMobileKeyError(),
                        registrationType = registrationType,
                        sharedKeyToken = sharedKeyToken,
                        isDeviceRegistered = result.isRegistered(),
                )
                errorResult
            }
        }
    }

    private suspend fun handleRegistrationResultForMPG(
            result: MobileKeyRegistrationResult,
            confirmationNumber: String,
            propertyCode: String,
            startDate: String,
            sharedKeyToken: String?,
            lockVendor: MobileKeyVendor,
    ): RegistrationResult {
        return when {
            result.isRegistered() -> {
                TLogger.d(tag, "Already/Successfully Registered Device")
                bindReservation(confirmationNumber, propertyCode, startDate, lockVendor, sharedKeyToken)
            }

            else -> {
                TLogger.d(tag, "Failed Registration with Vendor $result")
                val errorMessage = (result as? MobileKeyRegistrationResult.RegistrationFailed)?.error?.errorMessage().orEmpty()
                val errorResult = RegistrationResult.Error(
                        errorMessage,
                        mkRegistrationCount > MOBILE_KEY_REGISTRATION_MAX_RETRY
                )
                errorResult
            }
        }
    }

    private suspend fun confirmDeviceRegistration(
        reservationInfo: ReservationInfo,
        vendor: MobileKeyVendor,
        mkError: MobileKeyError?,
        registrationType: MobileKeyRegistrationType,
        sharedKeyToken: String?,
        isDeviceRegistered: Boolean,
    ): RegistrationResult {
        val response = mobileKeyRepo.confirmDeviceRegistration(
            reservationInfo = reservationInfo,
            vendor = vendor,
            mkError = mkError,
            registrationType = registrationType,
            sharedKeyToken = sharedKeyToken,
            isDeviceRegistered = isDeviceRegistered,
        )

        return if (response.successValue() == DeviceRegistrationStatus.REGISTERED) {
            TLogger.d(tag, "Successfully Linked Device to Reservation (DTT)")
            RegistrationResult.Complete
        } else {
            TLogger.d(tag, "Failed Linking Device to Reservation (DTT)")
            val errorMessage = response.getApiError()?.message.orEmpty()
            val errorResult = RegistrationResult.Error(
                    errorMessage,
                    mkRegistrationCount > MOBILE_KEY_REGISTRATION_MAX_RETRY
            )
            errorResult
        }
    }

    private suspend fun bindReservation(
            confirmationNumber: String,
            propertyCode: String,
            startDate: String,
            lockVendor: MobileKeyVendor,
            sharedKeyToken: String?
    ): RegistrationResult {
        val response = mobileKeyRepo.bindReservationToMPG(
                confirmationNumber = confirmationNumber,
                lockVendor = lockVendor,
                propertyCode = propertyCode,
                startDate = startDate,
                shareKeyToken = sharedKeyToken
        )

        return if (response.isSuccess) {
            TLogger.d(tag, "Successfully Linked Device to Reservation (MPG)")
            RegistrationResult.Complete
        } else {
            TLogger.d(tag, "Failed Linking Device to Reservation (MPG)")
            val errorMessage = response.getApiError()?.message.orEmpty()
            val errorResult = RegistrationResult.Error(
                    errorMessage,
                    mkRegistrationCount > MOBILE_KEY_REGISTRATION_MAX_RETRY
            )
            errorResult
        }
    }

    private fun trackRegistrationResult(result: RegistrationResult) {
        when (result) {
            RegistrationResult.Complete -> {
                if (mkRegistrationCount > 1) {
                    trackMobileKeyEvent(MobileKeyAnalyticsEvent.RegistrationRetrySuccess)
                } else {
                    trackMobileKeyEvent(MobileKeyAnalyticsEvent.RegistrationSuccess)
                }
            }

            is RegistrationResult.Error -> {
                if (mkRegistrationCount > 1) {
                    trackMobileKeyEvent(MobileKeyAnalyticsEvent.RegistrationRetryFailure(result.errorMessage))
                } else {
                    trackMobileKeyEvent(MobileKeyAnalyticsEvent.RegistrationFailure(result.errorMessage))
                }
            }
        }
    }

    private fun trackMobileKeyEvent(event: MobileKeyAnalyticsEvent) {
        mobileKeyAnalytics.trackMobileKeyAction(
                event = event,
                viewName = pageName,
                propertyCode = analyticsData?.propertyCode.orEmpty(),
                vendorName = analyticsData?.lockVendor?.name.orEmpty(),
                roomNumber = analyticsData?.roomNumber.orEmpty(),
                sharedKeyToken = analyticsData?.sharedKeyToken
        )
    }

    data class MobileKeyAnalyticsData(val lockVendor: MobileKeyVendor, val propertyCode: String, val roomNumber: String?, val sharedKeyToken: String?)
}

/**
 * An interface to provide Mobile Key device registration logic inside our View Models.
 */
interface MobileKeyDeviceRegistrator {
    /**
     * Performs Mobile Key device registration attempt for [VerifyDeviceRegistrationParams.lockVendor] then submits request to link
     * device to the reservation indicated by [VerifyDeviceRegistrationParams.confirmationNumber]. If the device is already registered
     * with the provided [VerifyDeviceRegistrationParams.lockVendor] then we skip registration attempt and go straight to linking
     * device to reservation.
     *
     * @param params: The parameters necessary to make this call. [VerifyDeviceRegistrationParams]
     *
     * @return [RegistrationResult.Complete] if device registration and device linking were
     *   successful, otherwise [RegistrationResult.Error].
     */
    suspend fun verifyDeviceRegistration(
            params: VerifyDeviceRegistrationParams
    ): RegistrationResult
}

sealed class RegistrationResult {
    /**
     * The device registration was successful.
     */
    object Complete : RegistrationResult()

    /**
     * An error that could occur while registering device or linking device to reservation.
     *
     * @property errorMessage The error message.
     * @property isMaxAttempt Whether the max registration attempts were made following this error.
     */
    data class Error(val errorMessage: String, val isMaxAttempt: Boolean = false) : RegistrationResult()
}

/**
 * Parameters for [MobileKeyDeviceRegistrator.verifyDeviceRegistration]
 *
 * @param confirmationNumber the trip's confirmation number.
 * @param propertyCode the trip's property code.
 * @param startDate the trip's start date.
 * @param endDate the trip's end date.
 * @param lockVendor the lock vendor.
 * @param sharedKeyToken (optional) the shared key token, if this recipient flow.
 * @param roomNumber (optional) the room number.
 * @param deviceRegistrationStatus the MPG device registration status.
 * @param registrationType the registration type.
 * @param isPropertyMigrated determines if a property has been migrated
 *
 **/
data class VerifyDeviceRegistrationParams(
    val confirmationNumber: String,
    val propertyCode: String,
    val startDate: String,
    val endDate: String,
    val lockVendor: MobileKeyVendor,
    val sharedKeyToken: String? = null,
    val roomNumber: String? = null,
    val deviceRegistrationStatus: DeviceRegistrationStatus?,
    val registrationType: MobileKeyRegistrationType,
    val isPropertyMigrated: Boolean? = null,
)
