package com.marriott.mrt.v10.core.repositories.mobile_key

import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.lockframework.v2.util.MobileKeyError
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalAccessVendorInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeyDownloadType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsUpdateDigitalKeyDownloadInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.MobileKeyService
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * This builder is used to report primary and shared mobile key download events to OSD.
 */
class ReportMobileKeyDownloadBuilder @Inject constructor(
        private val mobileKeyService: MobileKeyService
) {
    /**
     * Reports a mobile key download attempts (success or failure) to OSD.
     * @params params: update digital key parameters
     */
    suspend fun reportMobileKeyDownload(
            params: DTTUpdateDigitalKeyDownloadParams
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val data = mobileKeyService.updateDigitalKeyDownload(
                HotelOpsUpdateDigitalKeyDownloadInput(
                        orderId = params.confirmationNumber.toOptional(),
                        customer = HotelOpsProfileInput(params.customerId),
                        device = toHotelOpsDeviceInput(params.deviceId),
                        downloadType = if (params.autoDownload) {
                            HotelOpsDigitalKeyDownloadType.AUTO
                        } else {
                            HotelOpsDigitalKeyDownloadType.MANUAL
                        },
                        expiresAt = params.keyExpirationDateTime.toOptional(),
                        issuedAt = params.keyIssuedDateTime.toOptional(),
                        reservation = toHotelOpsActiveStayReservationInput(
                                startDate = params.startDate,
                                endDate = params.endDate,
                                confirmationNumber = params.confirmationNumber,
                                propertyCode = params.propertyCode
                        ),
                        shareKeyToken = params.sharedKeyToken.toOptional(),
                        source = HotelOpsSourceChannel.MOBILE,
                        transaction = toHotelOpsTransactionInput(
                                mobileKeyError = params.error,
                                transactionDateTime = params.transactionDate,
                                transactionDuration = params.transactionDuration,
                        ),
                        vendor = HotelOpsDigitalAccessVendorInput(
                                        name = params.mobileKeyVendor.toHotelOpsDigitalKeyVendorType(),
                                        sdkVersion = params.vendorSDK.toOptional()
                        )
                )
        )

        return@withContext when (data) {
            is Either.Failure -> Either.Failure(data.reason.toApiError())
            is Either.Success -> if (data.value.hasError) {
                Either.Failure(data.value.toApiError())
            } else {
                val updateDigitalKey = data.value.response?.hotelOperations?.guestServices?.updateDigitalKeyDownload
                val updateDigitalKeyErrors = updateDigitalKey?.onHotelOpsUpdateDigitalKeyDownloadErrors?.responseErrors
                if (updateDigitalKeyErrors?.isNotEmpty() == true) {
                    Either.Failure(
                            ApiError(
                                    message = updateDigitalKeyErrors.firstOrNull()?.androidDttResponseStatus?.errors?.firstOrNull()?.message.toString(),
                                    code = updateDigitalKeyErrors.firstOrNull()?.androidDttResponseStatus?.errors?.firstOrNull()?.code.toString()
                            )
                    )
                } else {
                    Either.Success(Unit)
                }
            }
        }
    }
}

/**
 * This function captures input for updating digital key used information
 */
data class DTTUpdateDigitalKeyDownloadParams(
        val customerId: String,
        val deviceId: String,
        val mobileKeyVendor: MobileKeyVendor,
        val confirmationNumber: String,
        val startDate: String,
        val endDate: String,
        val propertyCode: String,
        val sharedKeyToken: String? = null,
        val vendorSDK: String,
        val keyIssuedDateTime: String,
        val keyExpirationDateTime: String,
        val error: MobileKeyError?,
        val transactionDate: String,
        val transactionDuration: Long,
        val autoDownload: Boolean
)
