package com.marriott.mrt.v10.core.repositories.nightly_upgrade

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDttGetNUAStatusQuery
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.daos.trips.TripDetailsDao
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatus
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.NUATripStatusModel
import com.marriott.mrt.v10.core.persistence.models.nightly_upgrade.UpgradeOption
import com.marriott.mrt.v10.core.persistence.models.trips.TripDetailsModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdate
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateModel
import com.marriott.mrt.v10.core.persistence.models.trips.TripUpdateType
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.repositories.trips.observeTripDetails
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
class NUAStatusBuilder @Inject constructor(
        private val tripsAPIService: TripsService,
        private val tripRepository: TripsRepository,
        private val tripDetailsDao: TripDetailsDao,
        private val tripsDao: TripsDao
) {
    /**
     * Takes into account NUA Rewards on the users account, expiration, trip information as well as the final check on the NUA status api call.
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
                        NUATripStatusModel(
                                tripDetails.confirmationNumber,
                                NUATripStatus.NOT_ELIGIBLE
                        )
                )

                else -> getNUAStatus(tripId, tripDetails)
            }
        }
    }

    /**
     * Gets NUAStatusModel for the given trip with Request Status and UpgradeOptions
     */
    private suspend fun getNUAStatus(
            tripId: String,
            tripDetails: TripDetailsModel
    ): Either<NUATripStatusModel, ApiError> = when (
        val nuaStatusResponse = tripsAPIService.fetchNUAAwardStatusAndRoomTypes(
                confirmationNumber = tripId,
                uxlMigrationStatus = TripUtils.getUxlMigrationStatus(
                        tripId = tripId,
                        existingTripDetails = tripDetails,
                        tripsDao = tripsDao
                )
        )
    ) {
        is Either.Failure -> Either.Failure(ApiError("Failed to Retrieve NUA Status"))
        is Either.Success -> {
            val orderInfo =
                    nuaStatusResponse.value.response?.commerce?.order?.orderByConfirmationNumber?.onCommerceOrder
            val nuaInformation = orderInfo?.items?.firstOrNull()?.nuaInformation
            val awardStatus = nuaInformation?.nuaRequestStatus?.status.orEmpty()
            val isEligibleForNUAUpgrade =
                    nuaInformation?.nuaEligibilityStatus?.eligibleForNuaUpgrade.getOrFalse()
            val upgradeOptions = nuaInformation?.toUpgradeOptions().orEmpty()
            val nuaApiStatus = NUATripStatus.getStatus(awardStatus)

            val status = when {
                isEligibleForNUAUpgrade && upgradeOptions.isNotEmpty() &&
                        (nuaApiStatus == null || nuaApiStatus == NUATripStatus.REMOVED) -> NUATripStatus.ELIGIBLE
                nuaApiStatus != null -> nuaApiStatus
                !isEligibleForNUAUpgrade -> NUATripStatus.NOT_ELIGIBLE
                else -> NUATripStatus.NO_NUA
            }

            val nuaModel = NUATripStatusModel(
                    tripId = tripId,
                    status = status,
                    upgradeOptions = upgradeOptions
            )

            updateNUATripUpdate(tripDetails, status)
            Either.Success(nuaModel)
        }
    }

    private fun AndroidDttGetNUAStatusQuery.NuaInformation.toUpgradeOptions() = this
            .nuaEligibilityStatus?.edges?.mapNotNull { roomList ->
                val roomId = roomList?.node?.id ?: return@mapNotNull null
                UpgradeOption(
                        roomId = roomId,
                        previouslyRequested = this.nuaRequestStatus?.roomTypes?.firstOrNull {
                            it?.id.equals(roomId, true)
                        } != null
                )
            }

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
