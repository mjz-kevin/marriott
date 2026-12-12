package com.marriott.mrt.v10.core.repositories.shared_key

import com.apollographql.apollo3.api.Optional
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDeviceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalAccessVendorInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsUpdateDigitalKeyStatusInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import com.marriott.mrt.v10.core.persistence.models.shared_key.SharedKeyStatus
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.repositories.mobile_key.toHotelOpsDigitalKeyVendorType
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for updating the shared key status during the sender flow
 */
class UpdateSharedKeyStatusBuilder @Inject constructor(
        val sharedKeyService: SharedKeyService
) {
    /**
     * Updates the status of a shared key to the given status
     */
    suspend fun updateSharedKeyStatus(
            deviceId: String,
            trip: Trip,
            sharedKeyToken: String,
            sharedKeyStatus: SharedKeyStatus,
            mobileKeyVendor: MobileKeyVendor,
            vendorSDKVersion: String
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val response = sharedKeyService.updateDigitalKeyStatus(
                    HotelOpsUpdateDigitalKeyStatusInput(
                            device = HotelOpsDeviceInput(id = deviceId),
                            customer = Optional.absent(),
                            source = HotelOpsSourceChannel.MOBILE,
                            status = sharedKeyStatus.toHotelOpsSharedDigitalKeyStatus(),
                            token = sharedKeyToken,
                            reservation = HotelOpsActiveStayReservationInput(
                                    confirmationNumber = trip.confirmationNumber,
                                    propertyCode = trip.propertyCode,
                                    arrivalDate = trip.startDate,
                                    departureDate = trip.endDate.toOptional(),
                            ),
                            vendor = HotelOpsDigitalAccessVendorInput(
                                    name = mobileKeyVendor.toHotelOpsDigitalKeyVendorType(),
                                    sdkVersion = vendorSDKVersion.toOptional()
                            )
                    )
            )
        ) {
            is Either.Success -> {
                // Unwrap the query response
                val hotelOpsResult = response.value.response?.hotelOperations?.guestServices
                        ?.updateDigitalKeyStatus?.androidDttResponseStatus

                // Get the HTTP status code
                val statusCode = hotelOpsResult?.httpStatus

                if (!response.value.hasError && statusCode.isHttpStatusCodeSuccess()) {
                    Either.Success(Unit)
                } else {
                    Either.Failure(response.value.toApiError())
                }
            }

            is Either.Failure -> {
                Either.Failure(response.reason.toApiError())
            }
        }
    }
}
