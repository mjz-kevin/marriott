package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.toApiError
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.RoomRateModel
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomFeature
import com.marriott.mrt.v10.core.persistence.models.room_product.RoomProductDetailsModel
import com.marriott.mrt.v10.core.persistence.models.search.SearchModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to consume product description for a provided Product Id (rate ID)
 */
class DTTRoomProductDetailsBuilder @Inject constructor(
        private val bookingGQLService: BookingGQLService,
) {

    /**
     * Method to fetch the hotel room descriptions for selected product id via GQL.
     *
     * @param productId - id of the selected product to get the related room details
     *  Ex. "TllDRVN8UkVHQXxRVUVOfDIwMjQtMDctMzB8MjAyNC0wNy0zM..."
     */
    suspend fun buildRoomProductDetails(
            productId: String,
            searchModel: SearchModel? = null,
            roomRateModel: RoomRateModel? = null
    ): Either<RoomProductDetailsModel, ApiError> = withContext(Dispatchers.IO) {
        when (val response = bookingGQLService.getProductByIdRoomDetails(productId)) {
            is Either.Failure -> {
                val apiError = response.reason.toApiError()
                logToEmbrace(apiError, searchModel, roomRateModel)
                Either.Failure(apiError)
            }

            is Either.Success -> {
                val error =
                        response.value.response?.commerce?.product?.productById?.androidDttResponseStatus?.toApiError()
                val productDetails =
                        response.value.response?.commerce?.product?.productById?.androidRoomDetails?.descriptions?.details?.mapNotNull { roomDetails ->
                            RoomFeature(
                                    featureTitle = roomDetails?.type?.androidLookup?.description.getOrDefault(),
                                    featureDetailList = roomDetails?.descriptions?.mapNotNull { it }
                                            .orEmpty()
                            )
                        }

                if (error != null || productDetails == null) {
                    val productDetailsError = ApiError(message = "Product Details response was empty")
                    logToEmbrace(
                        apiError = error ?: productDetailsError,
                        searchModel = searchModel,
                        roomRateModel = roomRateModel
                    )
                    Either.Failure(productDetailsError)
                } else {
                    Either.Success(
                        RoomProductDetailsModel(
                            productId = productId,
                            roomDescriptionList = productDetails
                        )
                    )
                }
            }
        }
    }

    private fun logToEmbrace(
        apiError: ApiError,
        searchModel: SearchModel?,
        roomRateModel: RoomRateModel?
    ) {
        CrashReporter.logWarning(
            title = "ProductByIdRoomDetails Failure",
            message = apiError.message,
            properties = mapOf(
                "ErrorCode" to apiError.code.getOrDefault(),
                "ErrorMessage" to apiError.message.getOrDefault(),
                "InventoryTypeCode" to roomRateModel?.selectedRoom?.roomTypeId.getOrDefault(),
                "HttpStatusCode" to apiError.httpStatus.getOrDefault(),
                "CRS" to roomRateModel?.selectedRoom?.sourceOfRate.getOrDefault()
            )
        )
        CrashReporter.leaveBreadCrumb(
            currentClass = DTTRoomProductDetailsBuilder::class.java,
            methodName = "buildRoomProductDetails",
            details = "PropertyID: ${searchModel?.propertyCode}\n" +
                "Dates: ${searchModel?.startDate} - ${searchModel?.endDate}\n" +
                "Number of Rooms: ${searchModel?.numberOfRooms}\n" +
                "Number of Guests: ${searchModel?.numberOfGuests}"
        )
    }
}
