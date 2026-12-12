package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.lockframework.v2.KeyManager
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.DeviceAttributeInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.DeviceUtils.BuildInfo
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Binds the trip with the lock vendor, so the vendor can issue a mobile key.
 * Also known as Mobile Key Reservation Confirmation by MPG
 */

class MobileKeyTripBindBuilder @Inject constructor(
        private val authManager: AuthManager,
        private val keyManager: KeyManager,
        private val tripsService: TripsService
) {

    /**
     * Method to bind reservation with MPG
     *
     * @param tripId - the confirmation number to bind
     * @param deviceId - the device id for MPG to use for tracking
     * @param propertyCode - the property code associated with the confirmation number
     * @param lockVendor - the vendor to bind with the trip
     * @param startDate - the start date of the reservation
     * @param sharedKeyToken - the token for the shared key
     */
    suspend fun bindWithMPG(
            tripId: String,
            deviceId: String,
            propertyCode: String?,
            lockVendor: MobileKeyVendor?,
            startDate: String,
            sharedKeyToken: String?
    ): Either<DeviceRegistrationStatus?, ApiError> = withContext(Dispatchers.IO) {
        val attributes = mutableMapOf<String, String>().apply {
            set(GUEST_SERVICE_DEVICE_ID, deviceId)
            set(CONFIRMATION_NUMBER, tripId)
            set(ARRIVAL_DATE, startDate)
            set(PROPERTY, propertyCode.orEmpty())
            set(REGISTRATION_STATUS, "Registered")
            set(APP_NAME, BuildConfig.APPLICATION_ID)
            set(APP_VERSION, DeviceUtils.Versions.getVersionNameWithCode())
            set(OS_NAME, "Android ${BuildInfo.sdkVersion()}")
            set(OS_VERSION, BuildInfo.releaseVersion())
            set(DEVICE_TYPE, "${BuildInfo.manufacturer()} ${BuildInfo.model()}")
            lockVendor?.let { lockVendor ->
                set(LOCK_VENDOR, lockVendor.vendorName)
                set(VENDOR_SDK_VERSION, keyManager.vendorSDKVersion(lockVendor))
            }
            sharedKeyToken?.let { sharedKeyToken ->
                set(SHARE_KEY_TOKEN, sharedKeyToken)
            }
        }

        val deviceAttributeList = attributes.map {
            DeviceAttributeInput(it.key.toOptional(), it.value.toOptional())
        }

        val result = tripsService.registerCustomerDevice(
                customerId = authManager.customerId.orEmpty(),
                deviceId = deviceId,
                attributes = deviceAttributeList
        )
        return@withContext result.mapToEither("Failed to link device to reservation: $tripId") {
            DeviceRegistrationStatus.from(it?.registerCustomerDevice?.registrationStatus)
        }
    }

    companion object {
        const val GUEST_SERVICE_DEVICE_ID = "guestServiceDeviceId"
        const val LOCK_VENDOR = "lockVendor"
        const val ARRIVAL_DATE = "arrivalDate"
        const val PROPERTY = "property"
        const val CONFIRMATION_NUMBER = "confirmationNumber"
        const val REGISTRATION_STATUS = "registrationStatus"
        const val APP_NAME = "appName"
        const val APP_VERSION = "appVersion"
        const val OS_NAME = "osName"
        const val OS_VERSION = "osVersion"
        const val DEVICE_TYPE = "deviceType"
        const val VENDOR_SDK_VERSION = "vendorSDKVersion"
        const val SHARE_KEY_TOKEN = "shareToken"
    }
}
