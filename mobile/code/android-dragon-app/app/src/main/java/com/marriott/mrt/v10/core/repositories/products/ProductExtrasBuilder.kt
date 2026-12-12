package com.marriott.mrt.v10.core.repositories.products

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.network.request.IncludeParam
import com.marriott.mrt.core.network.response.NetworkResponse
import com.marriott.mrt.core.network.services.products.request.GetProductsByIdRequest
import com.marriott.mrt.core.network.services.products.response.AddOns
import com.marriott.mrt.core.network.services.products.response.ProductsAvailableAddOns
import com.marriott.mrt.core.network.services.products.response.ProductsResponse
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.booking.PaymentInfoModel
import com.marriott.mrt.v10.core.persistence.models.booking.ProductPaymentMethods
import com.marriott.mrt.v10.core.persistence.models.room_product.ProductExtrasModel
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.properties.observeProperty
import com.marriott.mrt.v10.core.repositories.rooms_rates.getId
import com.marriott.mrt.v10.core.repositories.rooms_rates.toRoomAddOn
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.core.util.payments.CreditCardType
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.features.booking.common.RoomPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * Builder to fetch Accepted Payment Methods and Available Add-Ons for a provided Room Product ID.
 */
@Deprecated("Old eAPI product extras, use gqlBuildProductExtras for DTT related work APP-41395")
class ProductExtrasBuilder @Inject constructor(
        private val propertyRepository: PropertyRepository,
) {

    /**
     * Method to fetch the addOns and accepted payment methods for selected product id via eAPI.
     *
     * @param propertyId - property/marsha code of the selected hotel ex. "ASERA"
     * @param productId - id of the selected product to get the related addOns and accepted payment methods
     *  Ex. "TllDRVN8UkVHQXxRVUVOfDIwMjQtMDctMzB8MjAyNC0wNy0zM..."
     */
    suspend fun buildProductExtras(
            productId: String,
            propertyId: String
    ): Either<ProductExtrasModel, ApiError> = withContext(Dispatchers.IO) {
        val paramList = listOf(
                GetProductsByIdRequest.INCLUDE_ACCEPTED_PAYMENT_METHODS,
                GetProductsByIdRequest.INCLUDE_AVAILABLE_ADD_ONS
        )

        val paramBuilder = IncludeParam.Builder().setIncludeParamList(paramList).build()

        val request = GetProductsByIdRequest.Builder(null).apply {
            setIncludeParams(paramBuilder)
            setProductId(productId)
        }.build()

        val response = fetchRequest<NetworkResponse>(request)

        val isMaxHotel = propertyRepository.getPropertyInformation(propertyId)
                .observeProperty().filterTerminalValues().first().value()?.isMaxHotel.getOrFalse()
        val isPetsAllowed = propertyRepository.getPolicyInformation(propertyId)
                .observeProperty().filterTerminalValues().first().value()?.petsAllowed.getOrFalse()

        return@withContext response.mapToEither(
                "Failed to fetch products.accepted-payment-methods and products.available-add-ons for product ID: [$productId]"
        ) {
            (it as ProductsResponse).processResponse(
                    productId = productId,
                    isMaxHotel = isMaxHotel,
                    isPetsAllowed = isPetsAllowed
            )
        }
    }

    private fun ProductsResponse.processResponse(
            productId: String,
            isMaxHotel: Boolean,
            isPetsAllowed: Boolean
    ): ProductExtrasModel {
        // take first one, should only ever be 1 item in this response
        val paymentInformation = this.acceptedPaymentMethodsList?.first().let {
            val acceptedCardTypes = it?.creditCardList?.mapNotNull { cc ->
                CreditCardType.getCreditCardTypeFromCode(cc.code)
            }.orEmpty()
            val paymentMethods = it?.acceptedPaymentMethodsList?.mapNotNull { method ->
                val validCodeTypes = ProductPaymentMethods.ccPaymentTypes
                if (validCodeTypes.any { validCode -> validCode.equals(method.type.code, true) }) {
                    ProductPaymentMethods(
                            id = method.type.code.orEmpty(),
                            asGuarantee = method.asGuarantee,
                            asPayment = method.asPayment
                    )

                } else {
                    null
                }
            }.orEmpty()

            PaymentInfoModel(
                    acceptedCardTypes = acceptedCardTypes,
                    paymentMethods = paymentMethods
            )
        }

        // Rooms have add ons such as cribs, rollaway beds, foam pillows. Compile these addons.
        // if a Max Hotel, then remove the accessibility Addons. hopefully API will do this for us later on.
        val roomAddOns = this.productsAvailableAddOnsList.orEmpty()
                .getAvailableAddOnByProductId(productId)
                ?.filterNot {
                    isMaxHotel && it.category?.code == RoomPreferenceCategory.ACCESSIBILITY.id ||
                            !isPetsAllowed && it.id == RoomPreferences.PETS_IN_ROOM.requestCode
                }
                ?.mapNotNull {
                    it.toRoomAddOn()
                }
                .orEmpty()

        return ProductExtrasModel(
                productId = productId,
                addOns = roomAddOns,
                paymentInfo = paymentInformation
        )
    }

    /**
     * Returns the list of AddOns based on the product ID.
     */
    private fun List<ProductsAvailableAddOns>.getAvailableAddOnByProductId(
            productId: String
    ): List<AddOns>? = firstOrNull { it.id.getId() == productId }?.addOnsList
}
