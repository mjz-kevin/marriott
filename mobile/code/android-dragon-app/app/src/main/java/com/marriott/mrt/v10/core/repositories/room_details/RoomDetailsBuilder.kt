package com.marriott.mrt.v10.core.repositories.room_details

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.networking.graphql_services.services_legacy.TripsLegacyService
import com.marriott.mrt.v10.core.persistence.models.room_details.RoomTypeDetailsModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomFeature
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to get room details by room type id for a specific property.
 */
@Deprecated("Use PropertyRoomDetailsBuilder to retrieve room details for MARSHA/ACRS")
class RoomDetailsBuilder @Inject constructor(
        private val tripsAPIService: TripsLegacyService
) {

    /**
     * Function for loading RoomTypeDetails via GQL from a property code and room type id.
     *
     * @param propertyCode - marsha code of the selected property ex. "ASERA"
     * @param roomTypeId - identifier for rooms of a certain type ex. "genr"
     */
    suspend fun buildRoomTypeDetails(
            propertyCode: String,
            roomTypeId: String
    ): Either<RoomTypeDetailsModel, ApiError> = withContext(Dispatchers.IO) {
        val response = tripsAPIService.fetchRoomTypeDetails(propertyCode, roomTypeId)
        response.mapToEither("Failed to get property details") { roomTypeResponse ->
            val descriptionList = roomTypeResponse?.roomTypeById?.details?.mapNotNull { feature ->
                RoomFeature(
                        featureTitle = feature?.type?.description.orEmpty(),
                        featureDetailList = feature?.descriptions?.mapNotNull { it } ?: emptyList()
                )
            } ?: emptyList()

            RoomTypeDetailsModel(
                    propertyCode = propertyCode,
                    roomType = roomTypeId,
                    name = roomTypeResponse?.roomTypeById?.name,
                    description = roomTypeResponse?.roomTypeById?.description,
                    roomDescriptionList = descriptionList
            )
        }
    }
}
