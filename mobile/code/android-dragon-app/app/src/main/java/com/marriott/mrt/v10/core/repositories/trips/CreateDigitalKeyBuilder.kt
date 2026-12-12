package com.marriott.mrt.v10.core.repositories.trips

import com.apollographql.apollo3.api.Optional
import com.marriott.lockframework.v2.model.MobileKeyVendor
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalKeyApplicationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalKeyDeviceDetailInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalKeyDeviceInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalKeyDigitalAccessVendorInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalKeyInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsCreateDigitalKeyProfileInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDeviceOsType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.repositories.mobile_key.toHotelOpsDigitalKeyVendorType
import com.marriott.mrt.v10.core.util.DeviceUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to request an In-Stay mobile key with new DTT service
 */
class CreateDigitalKeyBuilder @Inject constructor(
        private val tripsService: TripsService
) {
    /**
     * This  function is used to request in stay mobile key
     *
     * @param params:  data class that has data required to request mobile key
     */
    suspend fun createDigitalKey(
            params: DTTCreateDigitalKeyParams
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val keyData = tripsService.createDigitalKey(params.toCreateDigitalKeyInput())
        ) {
            is Either.Success -> {
                if (!keyData.value.hasError) {
                    val error = keyData.value.response?.hotelOperations?.guestServices?.createDigitalKey?.onHotelOpsCreateDigitalKeyErrors?.digitalKeyErrors
                    if (error?.isNotEmpty() == true) {
                        val digitalKeyErrors = error.firstOrNull()
                        Either.Failure(
                                ApiError(
                                        message = digitalKeyErrors?.androidDttResponseStatus?.errors?.firstOrNull()?.message,
                                        code = digitalKeyErrors?.androidDttResponseStatus?.errors?.firstOrNull()?.code
                                )
                        )
                    } else {
                        Either.Success(Unit)
                    }
                } else {
                    Either.Failure(keyData.value.toApiError())
                }
            }

            is Either.Failure -> {
                Either.Failure(keyData.reason.toApiError())
            }
        }
    }

    private fun DTTCreateDigitalKeyParams.toCreateDigitalKeyInput(): HotelOpsCreateDigitalKeyInput {
        return HotelOpsCreateDigitalKeyInput(
                device = HotelOpsCreateDigitalKeyDeviceInput(
                        id = deviceId,
                        app = HotelOpsCreateDigitalKeyApplicationInput(
                                name = BuildConfig.APPLICATION_ID,
                                version = DeviceUtils.BonvoyBuildConfig.versionName()
                        ),
                        detail = HotelOpsCreateDigitalKeyDeviceDetailInput(
                                operatingSystem = HotelOpsDeviceOsType.ANDROID,
                                osVersion = DeviceUtils.BuildInfo.releaseVersion(),
                                type = "%s %s".format(
                                        DeviceUtils.BuildInfo.manufacturer(),
                                        DeviceUtils.BuildInfo.model()
                                )
                        )
                ),
                orderId = orderId.toOptional(),
                isTermsAndConditionsAccepted = isTermsAndConditionsAccepted,
                reservation = HotelOpsActiveStayReservationInput(
                        arrivalDate = arrivalDate,
                        confirmationNumber = confirmationNumber,
                        creationDate = Optional.absent(),
                        departureDate = departureTime.toOptional(),
                        propertyCode = propertyCode
                ),
                source = HotelOpsSourceChannel.MOBILE,
                customer = HotelOpsCreateDigitalKeyProfileInput(
                        rewardsLevel = userRewardsLevel
                ),
                vendor = HotelOpsCreateDigitalKeyDigitalAccessVendorInput(
                        name = vendor.toHotelOpsDigitalKeyVendorType(),
                        sdkVersion = vendorSdkVersion
                )
        )
    }
}

/**
 *  Required Parameters to request a digital mobile key for DTT
 */
data class DTTCreateDigitalKeyParams(
        val deviceId: String,
        val orderId: String?,
        val confirmationNumber: String,
        val propertyCode: String,
        val arrivalDate: String,
        val departureTime: String?,
        val isTermsAndConditionsAccepted: Boolean,
        val vendor: MobileKeyVendor,
        val vendorSdkVersion: String,
        val userRewardsLevel: String
)
