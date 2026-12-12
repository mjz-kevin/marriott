package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsConfirmDeviceRegistrationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsConfirmRegistrationStatusInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalAccessVendorInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsRegistrationStatusInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.MobileKeyService
import com.marriott.mrt.v10.core.persistence.models.mobile_key.DeviceRegistrationStatus
import com.marriott.mrt.v10.core.repositories.mobile_key.builders_legacy.MobileKeyRegistrationType
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to confirm the device registration using new DTT service
 */
class ConfirmDeviceRegistrationBuilder @Inject constructor(
        private val mobileKeyService: MobileKeyService,
) {
    suspend fun confirmDeviceRegistration(
            params: DTTConfirmDeviceRegistrationParams
    ): Either<DeviceRegistrationStatus?, ApiError> = withContext(Dispatchers.IO) {
        val either = mobileKeyService.confirmDeviceRegistration(
                HotelOpsConfirmDeviceRegistrationInput(
                        orderId = params.reservationInfo.confirmationNumber.toOptional(),
                        customer = HotelOpsProfileInput(
                                id = params.customerId
                        ),
                        device = toHotelOpsDeviceInput(params.deviceId),
                        registration = HotelOpsConfirmRegistrationStatusInput(
                                type = params.registrationType.toHotelOpsRegistrationType().toOptional(),
                                duration = null.toOptional(),
                                isDeviceRegistered = params.isDeviceRegistered,
                                registeredAt = params.registeredAt.toOptional(),
                                status = HotelOpsRegistrationStatusInput(
                                        code = params.mobileKeyError?.errorCode().toOptional(),
                                        message = params.mobileKeyError?.errorMessage().toOptional(),
                                        status = params.mobileKeyError?.mobileKeyException.operationStatus
                                )
                        ),
                        reservation = toHotelOpsActiveStayReservationInput(
                                startDate = params.reservationInfo.arrivalDate,
                                endDate = params.reservationInfo.departureDate,
                                confirmationNumber = params.reservationInfo.confirmationNumber,
                                propertyCode = params.reservationInfo.propertyCode
                        ),
                        source = HotelOpsSourceChannel.MOBILE,
                        vendor = HotelOpsDigitalAccessVendorInput(
                                name = params.mobileKeyVendor.toHotelOpsDigitalKeyVendorType(),
                                sdkVersion = params.vendorSdk.toOptional()
                        ),
                        token = params.sharedKeyToken.toOptional()
                )
        )

        return@withContext when (either) {
            is Either.Success -> {
                // unwrap query result
                val result = either.value.response
                        ?.hotelOperations
                        ?.guestServices
                        ?.confirmDeviceRegistration

                // check for errors
                val responseError = result
                        ?.onHotelOpsConfirmDeviceRegistrationErrors
                        ?.errors?.firstOrNull()?.androidDttResponseStatus

                if (!either.value.hasError && responseError == null) {
                    val deviceRegistrationStatus = if (result?.onHotelOpsConfirmDeviceRegistration?.isDeviceRegistered == true) {
                        DeviceRegistrationStatus.REGISTERED
                    } else {
                        DeviceRegistrationStatus.NOT_REGISTERED
                    }
                    Either.Success(deviceRegistrationStatus)
                } else {
                    Either.Failure(ApiError("Failed to confirm device registration"))
                }
            }

            is Either.Failure -> {
                Either.Failure(ApiError("Failed to confirm device registration"))
            }
        }
    }
}

data class DTTConfirmDeviceRegistrationParams(
        val customerId: String,
        val deviceId: String,
        val reservationInfo: ReservationInfo,
        val mobileKeyVendor: MobileKeyVendor,
        val vendorSdk: String,
        val isDeviceRegistered: Boolean,
        val registeredAt: String,
        val registrationType: MobileKeyRegistrationType,
        val mobileKeyError: MobileKeyError?,
        val sharedKeyToken: String?,
)
