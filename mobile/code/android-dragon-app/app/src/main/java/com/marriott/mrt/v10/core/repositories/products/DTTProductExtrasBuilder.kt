package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidHotelRoomAvailableAddOns
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidProductExtra
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.getOrEmpty
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.toCreditCard
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.toPaymentMethods
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.toApiError
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProductRate
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.persistence.models.reservation.toRatePrice
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.features.booking.common.RoomPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to fetch Accepted Payment Methods and Available Add-Ons for a provided Room Product ID.
 */
class DTTProductExtrasBuilder @Inject constructor(
        private val propertyRepository: PropertyRepository,
        private val bookingGQLService: BookingGQLService,
) {

    companion object {
        /**
         * Non-room products are only supported for Single Room Booking (SRB),
         * thus the ordinal will only ever be 1 to reference which room #.
         */
        private const val NON_ROOM_PRODUCT_ORDINAL = 1
    }

    /**
     * Method to fetch the addOns and non room products for selected product id
     *
     * @param propertyId - property/marsha code of the selected hotel ex. "ASERA"
     * @param productId - id of the selected product to get the related addOns and accepted payment methods
     *  Ex. "TllDRVN8UkVHQXxRVUVOfDIwMjQtMDctMzB8MjAyNC0wNy0zM..."
     */
    suspend fun buildProductExtras(
            productId: String,
            propertyId: String
    ): Either<ProductExtrasModel, ApiError> = withContext(Dispatchers.IO) {
        when (val productExtraResponse = bookingGQLService.getProductByIdProductExtras(productId)) {
            is Either.Failure -> {
                Either.Failure(productExtraResponse.reason.toApiError())
            }

            is Either.Success -> {
                val error =
                        productExtraResponse.value.response?.commerce?.product?.productById?.androidDttResponseStatus?.toApiError()
                val availableAddOnsRelationship =
                        productExtraResponse.value.response?.commerce?.product?.productById?.androidProductExtra?.availableAddOnsRelationship

                if (error != null || (availableAddOnsRelationship == null)) {
                    //TODO APP-34645 Add Embrace Logging
                    //TODO APP-42612 Reevaluate strictness once Subgraph is stable
                }

                val isMaxHotel = propertyRepository.getPropertyInformation(propertyId)
                        .observeProperty().filterTerminalValues().first()
                        .value()?.isMaxHotel.getOrFalse()
                val isPetsAllowed = propertyRepository.getPolicyInformation(propertyId)
                        .observeProperty().filterTerminalValues().first()
                        .value()?.petsAllowed.getOrFalse()

                Either.Success(
                        buildProductExtrasModel(
                                productId = productId,
                                isMaxHotel = isMaxHotel,
                                isPetsAllowed = isPetsAllowed,
                                productExtrasResponse = productExtraResponse.value.response?.commerce?.product?.productById?.androidProductExtra
                        )
                )
            }
        }
    }

    private fun buildProductExtrasModel(
            productId: String,
            isMaxHotel: Boolean,
            isPetsAllowed: Boolean,
            productExtrasResponse: AndroidProductExtra?
    ): ProductExtrasModel {
        val paymentInformation =
                productExtrasResponse?.acceptedPaymentMethods?.androidHotelRoomAcceptedPaymentMethod?.let { paymentInfo ->
                    /**
                     * Still get the payment methods this is needed for non critical modify (change cc)
                     * as there is no cart and only products call.
                     */
                    val acceptedCardTypes =
                            paymentInfo.creditCards?.toCreditCard().getOrEmpty()
                    val paymentMethods =
                            paymentInfo.acceptedPaymentMethods?.toPaymentMethods().getOrEmpty()

                    /**
                     * Making this take an empty list since for booking flow will be getting from
                     * carts therefore no failure needed if empty
                     */
                    PaymentInfoModel(
                            acceptedCardTypes = acceptedCardTypes,
                            paymentMethods = paymentMethods
                    )
                } ?: PaymentInfoModel(
                        /**
                         * Shouldnt Hit this but in Case we doMaking this take an empty list since
                         * for booking flow will be getting from carts therefore no failure needed if empty
                         */
                        acceptedCardTypes = emptyList(),
                        paymentMethods = emptyList()
                )

        // TODO: check if below cases are still valid with APP-41395-
        //  Rooms have add ons such as cribs, rollaway beds, foam pillows. Compile these addons.
        //  if a Max Hotel, then remove the accessibility Addons.
        val roomAddOns =
                productExtrasResponse?.availableAddOnsRelationship?.androidHotelRoomAvailableAddOns?.addOns?.filterNot {
                    (isMaxHotel && it?.category?.androidLookup?.code == RoomPreferenceCategory.ACCESSIBILITY.id) ||
                            (!isPetsAllowed && it?.requestCode == RoomPreferences.PETS_IN_ROOM.requestCode)
                }?.mapNotNull {
                    it?.toRoomAddOn()
                }.orEmpty()

        val nrpAddOns =
                productExtrasResponse?.availableAddOnsRelationship?.androidHotelRoomAvailableAddOns
                        ?.nonRoomProductAddOns?.mapNotNull { nonRoomProductAddOn ->
                            nonRoomProductAddOn.toNonRoomProducts()
                        }.orEmpty()

        return ProductExtrasModel(
                productId = productId,
                addOns = roomAddOns,
                nonRoomProducts = nrpAddOns,
                paymentInfo = paymentInformation
        )
    }

    /**
     * Transform Add On from GQL to usable RoomAddOn
     * Request Code is the unique identifier for add ons, hence why we are using it as the id.
     */
    private fun AndroidHotelRoomAvailableAddOns.AddOn.toRoomAddOn(): RoomAddOn? = requestCode?.let {
        // TODO: Add-Ons Error Handling
        RoomAddOn(
                id = it,
                ordinal = null,
                description = description.getOrDefault(),
                categoryCode = category?.androidLookup?.code,
                statusCode = status?.androidLookup?.code,
                startDate = startDate?.toString().getOrDefault(),
                endDate = endDate?.toString().getOrDefault()
        )
    }

    /**
     * Transform Non Room Product to GQL
     * NRPs will only work with Single Room Booking so ordinal is set to 1 revisit this if backend changes
     * to allow NRPs to work with Multi Room booking
     */
    private fun AndroidHotelRoomAvailableAddOns.NonRoomProductAddOn.toNonRoomProducts(): NonRoomProduct? =
            inventoryTypeCode?.let { inventoryTypeCode ->
                NonRoomProduct(
                        id = id,
                        ordinal = NON_ROOM_PRODUCT_ORDINAL,
                        descriptions = descriptions,
                        minimumQuantityAvailable = minimumQuantityAvailable,
                        name = name,
                        nonRoomProductType = nonRoomProductType.name,
                        //TODO APP-32069 revisit this with subgraph to see implications of having null rate prices maybe make an ext function that returns $0 rate price
                        nonRoomProductRate = NonRoomProductRate(
                                freeCancellationUntil = termsAndConditions?.freeCancellationUntil?.toString(),
                                cancelFee = termsAndConditions?.cancelFee?.amount?.androidDttMonetaryAmount?.toRatePrice(),
                                fee = totalPricing?.fees?.androidDttMonetaryAmount?.toRatePrice(),
                                subTotalRate = totalPricing?.subtotal?.androidDttMonetaryAmount?.toRatePrice(),
                                taxes = totalPricing?.taxes?.androidDttMonetaryAmount?.toRatePrice(),
                                grandTotal = totalPricing?.total?.androidDttMonetaryAmount?.toRatePrice()
                        ),
                        endDate = endDate?.toString().getOrDefault(),
                        startDate = startDate?.toString().getOrDefault(),
                        ratePlanCode = ratePlanCode,
                        inventoryTypeCode = inventoryTypeCode // should never be null, but if it is we will not be able to map to our known NRPs
                )
            }
}
