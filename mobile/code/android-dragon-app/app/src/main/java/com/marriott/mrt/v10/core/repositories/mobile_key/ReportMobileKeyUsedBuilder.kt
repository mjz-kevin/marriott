package com.marriott.mrt.v10.core.repositories.mobile_key

import com.apollographql.apollo3.api.Optional
import com.marriott.lockframework.v2.model.LockInfo
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsBatteryInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalAccessVendorInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsLockInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsUpdateDigitalKeyUsedInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.networking.graphql_services.services.MobileKeyService
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * This class makes the call to report when a mobile key has been used.
 */
class ReportMobileKeyUsedBuilder @Inject constructor(
        private val mobileKeyService: MobileKeyService
) {
    /**
     * This function updates the mobile key used status
     * @param params: Required variables to make service call
     */
    suspend fun updateDigitalKeyUsed(
            params: DTTUpdateDigitalMobileKeyUsedParams
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val deviceId = DeviceUtils.Application.getGuestServiceDeviceId()
        val data = mobileKeyService.updateDigitalKeyUsed(
                HotelOpsUpdateDigitalKeyUsedInput(
                        orderId = params.customerId.toOptional(),
                        customer = HotelOpsProfileInput(params.customerId),
                        device = toHotelOpsDeviceInput(deviceId),
                        expiresAt = params.expiresAt.toOptional(),
                        issuedAt = params.issuedAt.toOptional(),
                        lock = hotelOpsLockInputOptional(params).toOptional(),
                        reservation = toHotelOpsActiveStayReservationInput(
                                startDate = params.startDate,
                                confirmationNumber = params.confirmationNumber,
                                propertyCode = params.propertyCode,
                                endDate = params.endDate
                        ),
                        shareKeyToken = params.sharedKeyToken.toOptional(),
                        transaction = toHotelOpsTransactionInput(
                                mobileKeyError = params.error,
                                transactionDateTime = params.transactionTime,
                                transactionDuration = params.unlockDuration,
                        ),
                        source = HotelOpsSourceChannel.MOBILE,
                        vendor = HotelOpsDigitalAccessVendorInput(
                                name = params.mobileKeyVendor.toHotelOpsDigitalKeyVendorType(),
                                sdkVersion = params.vendorSDK.toOptional()
                        ),
                )
        )

        return@withContext when (data) {
            is Either.Failure -> Either.Failure(data.reason.toApiError())

            is Either.Success ->
                if (data.value.hasError) {
                    Either.Failure(
                            ApiError(message = data.value.error?.firstOrNull()?.message)
                    )
                } else {
                    val digitalKeyUsed = data.value.response?.hotelOperations?.guestServices?.updateDigitalKeyUsed
                    val usedDigitalKeyErrors = digitalKeyUsed?.onHotelOpsUpdateDigitalKeyUsedErrors?.responseErrors
                    if (usedDigitalKeyErrors?.isNotEmpty() == true) {
                        val usedKeyErrors = usedDigitalKeyErrors.firstOrNull()?.androidDttResponseStatus?.errors?.firstOrNull()
                        Either.Failure(
                                ApiError(
                                        message = usedKeyErrors?.message,
                                        code = usedKeyErrors?.code
                                )
                        )
                    } else {
                        Either.Success(Unit)
                    }
                }
        }
    }

    /**
     * This function shares the hotel lock input information
     */
    private fun hotelOpsLockInputOptional(
            params: DTTUpdateDigitalMobileKeyUsedParams
    ) = HotelOpsLockInput(
            id = params.lock?.serialNumber.getOrDefault(),
            battery = HotelOpsBatteryInput(
                    status = params.lock?.batteryStatus.toOptional(),
                    voltage = Optional.absent()
            ).toOptional(),
            firmwareVersion = params.lock?.firmwareVersion.toOptional(),
            roomNumber = params.roomNumber.toOptional()
    )
}

/**
 * This class captures the parameters required to update a used digital key.
 */
data class DTTUpdateDigitalMobileKeyUsedParams(
        val lock: LockInfo?,
        val sharedKeyToken: String,
        val transactionTime: String,
        val expiresAt: String,
        val issuedAt: String,
        val startDate: String,
        val endDate: String,
        val confirmationNumber: String,
        val propertyCode: String,
        val mobileKeyVendor: MobileKeyVendor,
        val vendorSDK: String,
        val customerId: String,
        val roomNumber: String,
        val error: MobileKeyError?,
        val unlockDuration: Long,
)
