package com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.network.services.devices.request.MPGRegistrationRequest
import com.marriott.mrt.core.network.services.devices.response.MPGRegistrationResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Gets the mobile key registration token from MPG for the device.
 */
@Deprecated("Use the MobileKeyRegistrationTokenBuilder outside of the builders_legacy package")
class LegacyMobileKeyRegistrationBuilder @Inject constructor() {

    /**
     * @param lockVendor - the target lock vendor
     * @param deviceId - the device id for MPG
     *
     * @return the token passed to the vendor during registration
     */
    suspend fun registerWithMPG(
            lockVendor: String,
            deviceId: String
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        val registrationMPGResponse = registerMobileKeyWithMPG(lockVendor = lockVendor, deviceId = deviceId)
        registrationMPGResponse.mapToEither(
                "Failed to register with MPG for vendor: $lockVendor. ${registrationMPGResponse.userFailureMessage}"
        ) { response ->
            response.vendors?.firstOrNull {
                lockVendor.equals(it.name, true)
            }?.registrationCode.orEmpty()
        }
    }

    private suspend fun registerMobileKeyWithMPG(
            lockVendor: String,
            deviceId: String
    ): MPGRegistrationResponse = fetchRequest(
            MPGRegistrationRequest.Builder(null)
                    .setDeviceId(deviceId)
                    .setVendor(lockVendor)
                    .build()
    )
}
