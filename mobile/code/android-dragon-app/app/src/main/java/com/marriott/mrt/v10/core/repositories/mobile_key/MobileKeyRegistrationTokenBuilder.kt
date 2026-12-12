package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeviceRegistrationTokenQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDeviceRegistrationTokenInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.MobileKeyService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to fetch the mobile key registration token using new DTT service
 */
class MobileKeyRegistrationTokenBuilder @Inject constructor(
        private val mobileKeyService: MobileKeyService
) {
    /**
     * @param lockVendor - the target lock vendor
     * @param deviceId -  the device id for DTT
     *
     * @return the token passed to the vendor during registration
     */
    suspend fun registerWithDTT(
            lockVendor: MobileKeyVendor,
            deviceId: String,
            propertyCode: String
    ): Either<String, ApiError> = withContext(Dispatchers.IO) {
        return@withContext when (
            val registrationDTTResponse = mobileKeyService.getDeviceRegistrationToken(
                    HotelOpsDeviceRegistrationTokenInput(
                            deviceId = deviceId,
                            source = HotelOpsSourceChannel.MOBILE,
                            propertyCode = propertyCode,
                            vendors = listOfNotNull(lockVendor.toHotelOpsDigitalKeyVendorType())
                    )
            )
        ) {
            is Either.Success -> {
                handleSuccess(
                        lockVendor = lockVendor,
                        registerDeviceResponse = registrationDTTResponse.value.response,
                        hasErrorInResponse = registrationDTTResponse.value.hasError,
                )
            }

            is Either.Failure -> {
                Either.Failure(
                        registrationDTTResponse.reason.toApiError()
                )
            }
        }
    }

    /**
     * @param lockVendor: The lock vendor
     * @param registerDeviceResponse: The data from the RegisterDeviceResponse
     * @param hasErrorInResponse: A flag for when there is an error in the response
     */
    private fun handleSuccess(
            lockVendor: MobileKeyVendor,
            registerDeviceResponse: AndroidDeviceRegistrationTokenQuery.Data?,
            hasErrorInResponse: Boolean,
    ): Either<String, ApiError> {
        return if (hasErrorInResponse) {
            val responseError = registerDeviceResponse
                    ?.hotelOperations
                    ?.guestServices
                    ?.deviceRegistrationToken
                    ?.onHotelOpsDeviceRegistrationTokenErrors
                    ?.errors
                    ?.firstOrNull()
                    ?.androidDttResponseStatus

            val error = responseError?.errors?.firstOrNull()

            Either.Failure(
                    ApiError(
                            message = error?.message,
                            code = error?.code,
                            httpStatus = responseError?.httpStatus
                    )
            )
        } else {
            val token = registerDeviceResponse
                    ?.hotelOperations
                    ?.guestServices
                    ?.deviceRegistrationToken
                    ?.onHotelOpsDeviceRegistrationToken
                    ?.vendorRegistrationTokens
                    ?.firstOrNull {
                        it.name.equals(
                                other = lockVendor.toHotelOpsDigitalKeyVendorType().name,
                                ignoreCase = true
                        )
                    }
                    ?.token.orEmpty()

            Either.Success(token)
        }
    }
}
