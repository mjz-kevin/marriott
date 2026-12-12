package com.marriott.mrt.v10.core.repositories.nightly_upgrade.builders_legacy

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidNUAAwardRequestsAndRoomTypesQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.features.in_stay.in_stay.InStayUtils
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import com.marriott.mrt.v10.core.persistence.daos.trips.TripDetailsDao
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.UpgradeOption
import com.marriott.mrt.v10.core.persistence.models.trips.Trip
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdate
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.persistence.models.user.AvailableOrExpired
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
import com.marriott.mrt.v10.core.repositories.trips.observeTrips
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.DateUtils
import com.marriott.mrt.v10.core.util.date.MRTDateResolverImpl.Companion.API_DATE_FORMAT
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.trips.common.extensions.isFliggyOrWmpReservation
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * GQL Builder for NUA Status.
 */
@Deprecated("Use the NUAStatusBuilder outside of the builders_legacy package")
class LegacyNUAStatusBuilder @Inject constructor(
        private val tripsAPIService: TripsLegacyService,
        private val userRepository: UserRepository,
        private val tripRepository: TripsRepository,
        private val propertyRepository: PropertyRepository,
        private val tripDetailsDao: TripDetailsDao
) {

    companion object {
        private const val TYPE_SUITE_NIGHT = "suite-night"
    }

    /**
     * Takes into account NUA Rewards on the users account, expiration, trip information as well as the final check on the nua status api call.
     */
    suspend fun buildTripNUAStatus(
            tripId: String,
            existingNUAStatus: NUATripStatusModel?
    ): Either<NUATripStatusModel, ApiError> = withContext(Dispatchers.IO) {
        //OUTPUT: user has dismissed NUA Messages and as such we will return the same message back to the user.
        return@withContext if (existingNUAStatus?.hideNUAStatus == true) {
            Either.Success(existingNUAStatus)
        } else {
            val tripDetails = tripRepository.getTripDetails(tripId)
                    .observeTripDetails()
                    .filterTerminalValues()
                    .first().value()
            when {
                tripDetails == null -> Either.Failure(ApiError("Failed to load Trip Details"))
                tripDetails.isFliggyOrWmpReservation() -> {
                    clearNUATripUpdate(tripDetails)
                    Either.Success(
                        NUATripStatusModel(
                            tripId = tripDetails.confirmationNumber,
                            status = NUATripStatus.NO_NUA,
                        )
                    )
                }

                tripDetails.numberOfRooms > 1 -> Either.Success(
                        NUATripStatusModel(tripDetails.confirmationNumber, NUATripStatus.NOT_ELIGIBLE)
                )

                else -> getNUAStatus(tripId, tripDetails)
            }
        }
    }

    private suspend fun getNUAStatus(
            tripId: String,
            tripDetails: TripDetailsModel
    ): Either<NUATripStatusModel, ApiError> = when (
        val nuaStatusResponse = tripsAPIService.fetchNUAAwardStatusAndRoomTypes(
                confirmationNumber = tripId,
                itemId = InStayUtils.encodeServiceId(tripId)
        )
    ) {
        is Either.Failure -> Either.Failure(ApiError("Failed to Retrieve NUA Status"))
        is Either.Success -> {
            val awardStatus = nuaStatusResponse.value.response?.orderLineItem?.awardRequests?.firstOrNull()
                    ?.awardRequest?.status?.codeDescriptionFields?.code.orEmpty()
            val status = NUATripStatus.getStatus(awardStatus)

            val nuaModel = if (status != null && status != NUATripStatus.PENDING) {
                NUATripStatusModel(tripId, status)
            } else {
                verifyAvailableOrPendingNUA(status, tripId, tripDetails) ?: run {
                    //Check For Upgrade Options available.
                    mapResponseToUpgradeOptionsStatus(
                            tripId,
                            nuaStatusResponse.value.response?.orderLineItem,
                            status
                    )
                }
            }

            updateNUATripUpdate(tripDetails, nuaModel.status)
            Either.Success(nuaModel)
        }
    }

    /**
     * Call this AFTER getting NUA from the API, as user may have already been approved or denied.
     * Run additional checks on the NUA where the status is Pending or Not Yet Requested
     */
    private suspend fun verifyAvailableOrPendingNUA(
            status: NUATripStatus?,
            tripId: String,
            tripDetails: TripDetailsModel
    ): NUATripStatusModel? {
        val availableNUA = userRepository.rewards
                .observeUser()
                .filterTerminalValues()
                .first().value()?.availableSNA

        return if (availableNUA?.count.getOrDefault(0) == 0) {
            NUATripStatusModel(
                    tripId,
                    NUATripStatus.NO_NUA
            )
        } else {
            val trip = getActiveTrip(tripId)
            when {
                trip == null -> null
                //OUTPUT: User must have enough non-expired NUA to be eligible
                (
                    tripDetails.lengthOfStay > availableNUA?.getTripDateEligibleRewards(trip.endDate)
                        .getOrDefault(0)
                ) -> {
                    NUATripStatusModel(tripId, NUATripStatus.NOT_ELIGIBLE)
                }
                //OUTPUT: User cannot request or modify after cut off time if they have not requested already
                (
                    TripUtils.isPastCutOffForNUA(
                        propertyRepository.getPropertyInformationFromDB(
                                trip.propertyCode
                        )?.timeZone,
                        trip.startDate
                ) && status != NUATripStatus.PENDING
                ) -> NUATripStatusModel(tripId, NUATripStatus.NOT_ELIGIBLE)

                else -> null
            }
        }
    }

    private fun AvailableOrExpired.getTripDateEligibleRewards(endDate: String): Int = details?.filter {
        val expDate = it.expirationDate ?: return@filter false
        DateUtils.isEqualOrAfterDate(expDate, endDate, API_DATE_FORMAT)
    }.orEmpty().sumOf { it.count.getOrDefault() }

    /**
     * Function to check upgrade options for a trip and returning those options along with the NUA Status
     * Call when NUA status is either Pending or Not Requested.
     */
    private fun mapResponseToUpgradeOptionsStatus(
            tripId: String,
            nuaResponse: AndroidNUAAwardRequestsAndRoomTypesQuery.OrderLineItem?,
            status: NUATripStatus?
    ): NUATripStatusModel {
        val upgradeOptions = nuaResponse?.awardRoomTypes?.edges?.firstOrNull {
            TYPE_SUITE_NIGHT.equals(it?.node?.awardType?.code, true)
        }?.node?.roomTypes?.map { roomType ->
            val awardRequest = nuaResponse.awardRequests?.firstOrNull()?.awardRequest
            UpgradeOption(
                    roomType?.id.orEmpty(),
                    awardRequest?.roomTypes?.find { it?.id.equals(roomType?.id, true) } != null
            )
        }

        return if (upgradeOptions.isNullOrEmpty()) {
            NUATripStatusModel(tripId, NUATripStatus.NOT_ELIGIBLE)
        } else {
            val nuaStatus = status ?: NUATripStatus.ELIGIBLE
            NUATripStatusModel(tripId, nuaStatus, upgradeOptions)
        }
    }

    private suspend fun getActiveTrip(tripId: String): Trip? = tripRepository
            .getTrips(status = TripStatus.ACTIVE)
            .observeTrips().filterTerminalValues().first()
            .value()?.getTripById(tripId)

    private suspend fun updateNUATripUpdate(
            tripDetails: TripDetailsModel,
            nuaStatus: NUATripStatus
    ) = TripUpdate.forNUATripStatus(nuaStatus)?.let { nuaUpdate ->
        val existingUpdates = tripDetails.updates.toMutableMap()
        if (existingUpdates[nuaUpdate.type]?.tripUpdate != nuaUpdate) {
            existingUpdates[nuaUpdate.type] = TripUpdateModel(nuaUpdate)
            tripDetailsDao.updateTripUpdates(tripDetails.confirmationNumber, existingUpdates)
        }
    }

    private suspend fun clearNUATripUpdate(tripDetails: TripDetailsModel) {
        if (tripDetails.updates.containsKey(TripUpdateType.SUITE_NIGHT_AWARD)) {
            val existingUpdates = tripDetails.updates.toMutableMap()
            existingUpdates.remove(TripUpdateType.SUITE_NIGHT_AWARD)
            tripDetailsDao.updateTripUpdates(
                confirmationNumber = tripDetails.confirmationNumber,
                updates = existingUpdates,
            )
        }
    }

}
