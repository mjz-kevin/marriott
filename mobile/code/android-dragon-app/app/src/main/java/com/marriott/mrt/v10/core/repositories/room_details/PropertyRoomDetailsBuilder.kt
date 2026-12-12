package com.marriott.mrt.v10.core.repositories.room_details

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services.TripsService
import com.marriott.mrt.v10.core.persistence.models.room_details.RoomTypeDetailsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomFeature
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to get room details by room type id for a specific property.
 */
class PropertyRoomDetailsBuilder @Inject constructor(
        private val tripsAPIService: TripsService
) {

    /**
     * Function for loading RoomTypeDetails via GQL from a property code and room type id.
     * This differs from [RoomDetailsBuilder] as it routes request to KOR first to get room details
     * regardless of MARSHA or ACRS property.
     *
     * @param propertyCode - marsha code of the selected property ex. "ASERA"
     * @param roomTypeId - identifier for rooms of a certain type ex. "genr" or "WASRT.QNQN" (ACRS)
     */
    suspend fun buildRoomTypeDetails(
            propertyCode: String,
            roomTypeId: String
    ): Either<RoomTypeDetailsModel, ApiError> = withContext(Dispatchers.IO) {
        val response = tripsAPIService.fetchPropertyRoomTypeDetails(propertyCode, roomTypeId)
        response.mapToEither("Failed to get property details") { roomTypeResponse ->
            val roomType = roomTypeResponse?.property?.onHotel?.roomTypeById
            val descriptionList = roomType?.details?.mapNotNull { feature ->
                RoomFeature(
                        featureTitle = feature?.type?.description.orEmpty(),
                        featureDetailList = feature?.descriptions?.mapNotNull { it } ?: emptyList()
                )
            } ?: emptyList()

            RoomTypeDetailsModel(
                    propertyCode = propertyCode,
                    roomType = roomTypeId,
                    name = roomType?.name,
                    description = roomType?.description,
                    roomDescriptionList = descriptionList
            )
        }
    }
}
