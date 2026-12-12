package com.marriott.mrt.v10.core.repositories.trips.builders_legacy

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.OrderLineItemTermsAndConditionsInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.HttpResponseStatus.isHttpStatusCodeSuccess
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

@Deprecated("Use the CreateDigitalKeyBuilder outside of the builders_legacy package")
class LegacyCreateDigitalKeyBuilder @Inject constructor(
        private val tripsLegacyService: TripsLegacyService
) {

    suspend fun postAcceptMobileKeyTC(
            tripId: String,
            tripLineItemId: String,
            deviceId: String,
            inStayDigitalKey: Boolean
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val data = tripsLegacyService.performAcceptMobileKeyTC(
                    tripOrderId = tripId,
                    tripItemId = tripLineItemId,
                    deviceId = deviceId,
                    termsAndConditions = OrderLineItemTermsAndConditionsInput(
                            acceptedInStayDigitalKey = inStayDigitalKey.toOptional()
                    )
            )
        ) {
            is Either.Success -> {
                val httpStatus = data.value.response?.checkInOutOrderLineItem?.status?.firstOrNull()
                        ?.responseStatus?.httpStatus

                if (!data.value.hasError && httpStatus.isHttpStatusCodeSuccess()) {
                    Either.Success(Unit)
                } else {
                    val checkInStatus =
                            data.value.response?.checkInOutOrderLineItem?.status?.firstOrNull()

                    Either.Failure(
                            ApiError(
                                    message = checkInStatus?.responseStatus?.messages?.firstOrNull()
                                            ?.user?.responseMessage?.message,
                                    code = checkInStatus?.responseStatus?.code,
                                    httpStatus = checkInStatus?.responseStatus?.httpStatus
                            )
                    )
                }
            }

            is Either.Failure -> {
                Either.Failure(data.reason.toApiError())
            }
        }
    }
}
