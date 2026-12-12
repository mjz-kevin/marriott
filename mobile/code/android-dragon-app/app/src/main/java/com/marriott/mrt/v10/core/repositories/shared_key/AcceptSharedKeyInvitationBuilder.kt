package com.marriott.mrt.v10.core.repositories.shared_key

import com.apollographql.apollo3.api.Optional
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalAccessVendorInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSharedDigitalKeyStatus
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsUpdateDigitalKeyStatusGuestProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsUpdateDigitalKeyStatusInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.graphql_services.services.SharedKeyService
import com.marriott.mrt.v10.core.repositories.mobile_key.ReservationInfo
import com.marriott.mrt.v10.core.repositories.mobile_key.toHotelOpsDeviceInput
import com.marriott.mrt.v10.core.repositories.mobile_key.toHotelOpsDigitalKeyVendorType
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/*
 * Builder responsible for accepting a shared key during the recipient flow.
 */
class AcceptSharedKeyInvitationBuilder @Inject constructor(
        private val sharedKeyService: SharedKeyService
) {

    /**
     * Updates the status of a shared key to accepted.
     */
    suspend fun acceptKey(
            params: AcceptSharedKeyInvitationParams
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val input = HotelOpsUpdateDigitalKeyStatusInput(
                device = toHotelOpsDeviceInput(params.deviceId),
                token = params.sharedKeyToken,
                status = HotelOpsSharedDigitalKeyStatus.ACCEPTED,
                customer = HotelOpsUpdateDigitalKeyStatusGuestProfileInput(
                        id = params.customerId.toOptional(),
                        givenName = params.recipientGivenName.toOptional(),
                        surName = params.recipientSurname.toOptional(),
                        // nickName is not used for recipient use case
                        nickName = Optional.absent(),
                        rewardsLevel = params.recipientRewardsLevel.toOptional(),
                        rewardsLevelDescription = params.recipientRewardsLevelDescription.toOptional(),
                        rewardsNumber = params.recipientRewardsNumber.toOptional()
                ).toOptional(),
                source = HotelOpsSourceChannel.MOBILE,
                reservation = HotelOpsActiveStayReservationInput(
                        arrivalDate = params.reservationInfo.arrivalDate,
                        confirmationNumber = params.reservationInfo.confirmationNumber,
                        propertyCode = params.reservationInfo.propertyCode,
                        departureDate = params.reservationInfo.departureDate.toOptional(),
                ),
                vendor = HotelOpsDigitalAccessVendorInput(
                        name = params.vendor.toHotelOpsDigitalKeyVendorType(),
                        sdkVersion = params.vendorSdkVersion.toOptional()
                )
        )

        return@withContext when (val result = sharedKeyService.updateDigitalKeyStatus(input)) {
            is Either.Success -> {
                // Unwrap the query result
                val hotelOpsResult = result.value.response?.hotelOperations?.guestServices
                        ?.updateDigitalKeyStatus?.androidDttResponseStatus

                // Get the HTTP status code
                val statusCode = hotelOpsResult?.httpStatus

                if (!result.value.hasError && statusCode.isHttpStatusCodeSuccess()) {
                    Either.Success(Unit)
                } else {
                    Either.Failure(result.value.toApiError())
                }
            }

            is Either.Failure -> {
                Either.Failure(result.reason.toApiError())
            }
        }
    }
}

/**
 * The builder parameters required to accept a shared key invitation.
 */
data class AcceptSharedKeyInvitationParams(
        val reservationInfo: ReservationInfo,
        val deviceId: String,
        val vendor: MobileKeyVendor,
        val vendorSdkVersion: String,
        val sharedKeyToken: String,
        val recipientGivenName: String,
        val recipientSurname: String,
        val recipientRewardsLevel: String,
        val recipientRewardsLevelDescription: String,
        val recipientRewardsNumber: String,
        val customerId: String
)
