package com.marriott.mrt.v10.features.trips.common.usecases

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCartNonRoomProductAddOnsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateCartToModifyOrderInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateCartToModifyOrderItemGroupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceNrpAddOnType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateOrderLineItemInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.toApiError
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.repositories.trips.TripsRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Handles all the required steps to modify the NRPs for an existing reservation.
 * 1. Creates a Cart to Modify with NRPs
 * 2. Updates the Order with the cart id.
 * 3. Force refresh Trip Details to get the updated NRPs & revision numbers.
 *
 * If the update order fails, the created cart with the NRPs will be deleted to prevent
 * the NRPs being unnecessarily held.
 */
class ModifyTripNonRoomProductsUseCase @Inject constructor(
        private val applicationScope: CoroutineScope,
        private val authManager: AuthManager,
        private val bookingGQLService: BookingGQLService,
        private val tripsRepository: TripsRepository
) {

    suspend fun invoke(
            tripId: String,
            propertyCode: String,
            nonRoomProducts: List<NonRoomProduct>,
            uxlMigrationStatus: String,
            orderRevisionNumber: Int,
            reservationRevisionNumber: Int
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        when (
            val createNRPCartResult = createNRPCartToModify(
                    tripId = tripId,
                    nonRoomProducts = nonRoomProducts,
                    uxlMigrationStatus = uxlMigrationStatus
            )
        ) {
            is Either.Success -> {
                val cartId = createNRPCartResult.value
                val result = updateOrderWithNRP(
                        cartId = cartId,
                        tripId = tripId,
                        propertyCode = propertyCode,
                        uxlMigrationStatus = uxlMigrationStatus,
                        orderRevisionNumber = orderRevisionNumber,
                        reservationRevisionNumber = reservationRevisionNumber
                )

                if (result.isSuccess) {
                    //Refresh Trip Details to get attached NRP & new revision numbers.
                    applicationScope.launch {
                        tripsRepository.forceRefreshTripDetails(tripId)
                    }
                } else {
                    //Delete cart if update order fails so NRPs are not held onto.
                    bookingGQLService.deleteCartById(
                            id = cartId,
                            uxlMigrationStatus = uxlMigrationStatus
                    )
                }

                result
            }

            is Either.Failure -> createNRPCartResult
        }
    }

    private suspend fun createNRPCartToModify(
            tripId: String,
            nonRoomProducts: List<NonRoomProduct>,
            uxlMigrationStatus: String
    ): Either<String, ApiError> = when (
        val response = bookingGQLService.createCartToModifyOrder(
                input = createCommerceCreateCartInputToModify(tripId, nonRoomProducts),
                uxlMigrationStatus = uxlMigrationStatus
        )
    ) {
        is Either.Success -> {
            val cartId = response.value.response?.commerce?.cart?.createCartToModifyOrder
                    ?.androidCommerceCreateCartToModifyOrderResponse?.cart?.androidCommerceCart?.id
            cartId?.let {
                Either.Success(cartId)
            } ?: Either.Failure(ApiError("No Cart ID when Creating Cart to Modify."))
        }
        is Either.Failure -> Either.Failure(response.reason.toApiError())
    }

    private suspend fun updateOrderWithNRP(
            cartId: String,
            tripId: String,
            propertyCode: String,
            uxlMigrationStatus: String,
            orderRevisionNumber: Int,
            reservationRevisionNumber: Int
    ): Either<Unit, ApiError> = when (
        val response = bookingGQLService.updateOrderLineItem(
                CommerceUpdateOrderLineItemInput(
                        cartId = cartId.toOptional(),
                        confirmationNumber = tripId,
                        orderRevisionNumber = orderRevisionNumber,
                        reservationRevisionNumber = reservationRevisionNumber,
                        propertyId = propertyCode
                ),
                uxlMigrationStatus = uxlMigrationStatus
        )
    ) {
        is Either.Success -> {
            response.value.response?.commerce?.order?.updateOrderLineItem
                    ?.androidDttResponseStatus?.toApiError()?.let { internalError ->
                        Either.Failure(internalError)
                    } ?: Either.Success(Unit)
        }
        is Either.Failure -> Either.Failure(response.reason.toApiError())
    }

    private fun createCommerceCreateCartInputToModify(
            tripId: String,
            nonRoomProducts: List<NonRoomProduct>
    ) = CommerceCreateCartToModifyOrderInput(
            customerId = authManager.customerId.toOptional(),
            confirmationNumber = tripId,
            itemGroups = listOf(
                    CommerceCreateCartToModifyOrderItemGroupInput(
                            isFullPointsRequired = false,
                            quantity = 1.toOptional(),
                            isApplyFnaWithTopOff = false,
                            isFreeNightAwardRequired = false,
                            isRemoveAllNonRoomProductAddOns = nonRoomProducts.isEmpty().toOptional(),
                            nonRoomProductAddOns = nonRoomProducts
                                    .toNonRoomProductAddOnsInput().toOptional()
                    )
            ).toOptional()
    )

    private fun List<NonRoomProduct>.toNonRoomProductAddOnsInput() = this.map { nonRoomProduct ->
        CommerceCartNonRoomProductAddOnsInput(
                id = nonRoomProduct.id,
                nonRoomProductType = CommerceNrpAddOnType.ANCILLARY,
                ordinal = nonRoomProduct.ordinal,
                quantity = 1
        )
    }

}
