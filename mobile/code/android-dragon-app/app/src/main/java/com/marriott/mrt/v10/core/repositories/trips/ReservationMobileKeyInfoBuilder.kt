package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.R
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttReservationMobileKeyInfoQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsActiveStayReservationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsDigitalKeysInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.HotelOpsSourceChannel
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.addDefaultModelData
import com.marriott.mrt.v10.core.persistence.models.trips.ReservationMobileKeyInfo
import com.marriott.mrt.v10.core.repositories.mobile_key.toMobileKeyStatus
import com.marriott.mrt.v10.core.util.NetworkExtensions.toApiError
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips.toSharedKeyInfo
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder responsible for fetching reservation mobile key info from remote and building [ReservationMobileKeyInfo].
 */
class ReservationMobileKeyInfoBuilder @Inject constructor(
    private val tripsAPIService: TripsService,
    private val dateResolver: MRTDateResolver
) {
    private val tag: String? by lazy { this.javaClass.name }

    private val keyIssuedAtFormat by lazy {
        dateResolver.getDateFormatterWithTimeZone(
            R.string.DATE_TIME_WITH_TIME_ZONE,
            timeZone = "UTC"
        )
    }

    suspend fun build(
        confirmationNumber: String,
        deviceId: String,
        arrivalDate: String,
        propertyCode: String
    ): Either<ReservationMobileKeyInfo, ApiError> = withContext(Dispatchers.IO) {
        TLogger.d(tag, "Fetching mobile key info for confirmation number: $confirmationNumber...")
        when (
            val response = fetchReservationMobileKeyInfo(
                tripId = confirmationNumber,
                deviceId = deviceId,
                propertyCode = propertyCode,
                arrivalDate = arrivalDate
            )
        ) {
            is Either.Success -> {
                val model = response.value.response?.hotelOperations?.guestServices?.digitalKeys
                    ?.onHotelOpsDigitalKeyDetail?.let { digitalKey ->
                        buildMobileKeyInfo(
                            tripId = confirmationNumber,
                            digitalKey = digitalKey
                        )
                    }

                if (model != null) {
                    Either.Success(model)
                } else {
                    val apiError = response.value.toApiError()
                    TLogger.d(tag, "Failed to build mobile key info: ${apiError.message}")
                    Either.Failure(apiError)
                }
            }

            is Either.Failure -> {
                val apiError = response.reason.toApiError()
                TLogger.d(tag, "Failed to retrieve mobile key info: ${apiError.message}")
                Either.Failure(apiError)
            }
        }
    }

    private fun buildMobileKeyInfo(
        tripId: String,
        digitalKey: AndroidDttReservationMobileKeyInfoQuery.OnHotelOpsDigitalKeyDetail
    ): ReservationMobileKeyInfo {
        val key = digitalKey.key
        // Parse digital key issued date time
        val issuedTimeMS = key?.issuedAt?.toString()?.orNull()?.let {
            try {
                // 2025-05-12T18:17:12Z
                keyIssuedAtFormat.parse(it)
            } catch (e: Exception) {
                TLogger.e(tag, "Exception parsing digital key issuedAt: $it", e)
                null
            }
        }?.time

        val nonRoomAccessInfoList = key?.additionalAccessInformation?.mapNotNull {
            it?.name.orEmpty()
        }.getOrEmpty()

        val sharedKeys = digitalKey.sharedKeys.mapNotNull {
            it.androidRecipientSharedMobileKey.toSharedKeyInfo()
        }

        return ReservationMobileKeyInfo(
            tripId = tripId,
            keyTimeIssued = issuedTimeMS?.toString(),
            mobileKeyStatus = key?.status?.toMobileKeyStatus(),
            nonRoomAccessInformation = nonRoomAccessInfoList,
            isKeyShareEligible = key?.isEligibleForKeyShare.getOrFalse(),
            isKeyLinkedToMPG = key?.isKeyLinkedToDevice.getOrFalse(),
            maxKeyShareLimit = key?.maxSharedDigitalRoomKeys.getOrDefault(),
            sharedKeyTokenExpirationPeriod = key?.keyShareTokenValidityPeriod.orEmpty(),
            sharedKeys = sharedKeys,
        ).addDefaultModelData()
    }

    private suspend fun fetchReservationMobileKeyInfo(
        tripId: String,
        arrivalDate: String,
        propertyCode: String,
        deviceId: String
    ) = tripsAPIService.fetchReservationMobileKeyInfo(
        input = HotelOpsDigitalKeysInput(
            deviceId = deviceId,
            reservation = HotelOpsActiveStayReservationInput(
                arrivalDate = arrivalDate,
                confirmationNumber = tripId,
                propertyCode = propertyCode
            ),
            source = HotelOpsSourceChannel.MOBILE
        )
    )

}
