package com.marriott.mrt.v10.core.networking.graphql_services.services

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCancelOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCommerceExtendCartExpirationMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidConfirmCancelOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCartMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCartToModifyOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidDeleteCartMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdProductExtrasQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdRoomDetailsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidProductByIdTermsAndConditionsQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidSearchProductsByPropertyQuery
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartAddOnsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartNonRoomProductsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateCartRedemptionRecommendationsMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderLineItemMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidUpdateOrderPaymentMethodMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCancelOrderItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateCartInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateCartToModifyOrderInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateOrderInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceExtendCartExpirationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartAddOnsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartRedemptionRecommendationsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateOrderLineItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.ProductByPropertySearchInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateOrderLineItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.UpdateOrderLineItemPaymentMethodsInput
import com.marriott.mrt.bonvoy_api.gql.GQLEndpoint
import com.marriott.mrt.bonvoy_api.gql.GQLError
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import javax.inject.Inject
import javax.inject.Named

class BookingGQLService @Inject constructor(
    @Named(NetworkEndpointModule.MARRIOTT_ENDPOINT) private val marriottEndPoint: GQLEndpoint,
    private val dttBookingUtils: DTTBookingUtils
) {

    /**
     * Search products for the property based on the provided search input including
     * property id, start and end dates, rate code(s), number of guests and more.
     *
     * @param searchInput Search Input Parameters
     * @param offset used for pagination to get the next page of data
     * @param limit used to limit for pagination
     */
    suspend fun searchProductsByProperty(
        searchInput: ProductByPropertySearchInput,
        offset: Int,
        limit: Int
    ): Either<GQLResponse<AndroidSearchProductsByPropertyQuery.Data>, GQLError> =
        marriottEndPoint.query(
            queryToExecute = AndroidSearchProductsByPropertyQuery(
                offset = offset.toOptional(),
                limit = limit.toOptional(),
                search = searchInput
            ),
            headers = dttBookingUtils.generateDTTHeaders(
                operationName = AndroidSearchProductsByPropertyQuery.OPERATION_NAME
            )
        )

    /**
     * Method fetches the addOns and accepted payment methods for selected product id from marriott systems
     *
     * @param productId get product extras for product with this id
     */
    suspend fun getProductByIdProductExtras(
        productId: String
    ): Either<GQLResponse<AndroidProductByIdProductExtrasQuery.Data>, GQLError> =
        marriottEndPoint.query(
            queryToExecute = AndroidProductByIdProductExtrasQuery(
                productId
            ),
            headers = dttBookingUtils.generateDTTHeaders(
                operationName = AndroidProductByIdProductExtrasQuery.OPERATION_NAME
            )
        )

    /**
     * Method fetches the terms and conditions for selected product id from marriott systems
     *
     * @param productId get product terms and conditions for product with this id
     */
    suspend fun getProductByIdTermsAndConditions(
        productId: String
    ): Either<GQLResponse<AndroidProductByIdTermsAndConditionsQuery.Data>, GQLError> =
        marriottEndPoint.query(
            queryToExecute = AndroidProductByIdTermsAndConditionsQuery(
                productId
            ),
            headers = dttBookingUtils.generateDTTHeaders(
                operationName = AndroidProductByIdTermsAndConditionsQuery.OPERATION_NAME
            )
        )

    /**
     * Method fetches the room details for selected product id from marriott systems
     *
     * @param productId get product room details for product with this id
     */
    suspend fun getProductByIdRoomDetails(
        productId: String
    ): Either<GQLResponse<AndroidProductByIdRoomDetailsQuery.Data>, GQLError> =
        marriottEndPoint.query(
            queryToExecute = AndroidProductByIdRoomDetailsQuery(
                productId
            ),
            headers = dttBookingUtils.generateDTTHeaders(
                operationName = AndroidProductByIdRoomDetailsQuery.OPERATION_NAME
            )
        )

    /**
     * Modify an existing reservation.
     */
    @Deprecated("Remove when DTT Modify migration is complete")
    suspend fun modifyBooking(
        input: UpdateOrderLineItemInput
    ): Either<GQLResponse<AndroidUpdateOrderMutation.Data>, GQLError> =
        marriottEndPoint.mutate(AndroidUpdateOrderMutation(input))

    /**
     * Create an Order
     *
     * @param input create commerce order input Parameters
     */
    suspend fun createOrder(
        input: CommerceCreateOrderInput
    ): Either<GQLResponse<AndroidCreateOrderMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            mutationToExecute = AndroidCreateOrderMutation(
                input = input
            ),
            headers = dttBookingUtils.generateDTTHeaders(
                operationName = AndroidCreateOrderMutation.OPERATION_NAME
            )
        )

    /**
     * Modify an existing reservation's payment method.
     */
    @Deprecated("Remove when DTT Modify migration is complete")
    suspend fun modifyPaymentMethod(
        input: UpdateOrderLineItemPaymentMethodsInput
    ): Either<GQLResponse<AndroidUpdateOrderPaymentMethodMutation.Data>, GQLError> =
        marriottEndPoint.mutate(AndroidUpdateOrderPaymentMethodMutation(input))

    /**
     * Method to create a cart using DTT UXL mutation createCart that takes
     * input [CommerceCreateCartInput].
     * The response is used to create CartModel.
     *
     * @param input [CommerceCreateCartInput] used to create a cart
     */
    suspend fun createCart(
        input: CommerceCreateCartInput
    ): Either<GQLResponse<AndroidCreateCartMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            mutationToExecute = AndroidCreateCartMutation(input),
            headers = dttBookingUtils.generateDTTHeaders(
                operationName = AndroidCreateCartMutation.OPERATION_NAME
            )
        )

    /**
     * Method to create a cart when modifying and order using DTT UXL mutation createCartToModifyOrder that takes
     * input [CommerceCreateCartToModifyOrderInput].
     * The response is used to create CartModel in a modify flow.
     *
     * @param input [CommerceCreateCartToModifyOrderInput] used to create a cart
     * @param uxlMigrationStatus - override the booking generated DTT headers if provided.
     */
    suspend fun createCartToModifyOrder(
        input: CommerceCreateCartToModifyOrderInput,
        uxlMigrationStatus: String? = null
    ): Either<GQLResponse<AndroidCreateCartToModifyOrderMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            mutationToExecute = AndroidCreateCartToModifyOrderMutation(input),
            headers = uxlMigrationStatus?.let { DTTUtils.getDTTHeaders(it) }
                ?: dttBookingUtils.generateDTTHeaders(
                    operationName = AndroidCreateCartToModifyOrderMutation.OPERATION_NAME
                )
        )

    /**
     * Method to delete the cart using DTT UXL mutation deleteCartById that takes input as cartId - [id]
     * and release all of the products it may be holding.
     *
     * @param id id of the cart to delete
     * @param uxlMigrationStatus - override the booking generated DTT headers if provided.
     */
    suspend fun deleteCartById(
        id: String,
        uxlMigrationStatus: String? = null
    ): Either<GQLResponse<AndroidDeleteCartMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            mutationToExecute = AndroidDeleteCartMutation(id),
            headers = uxlMigrationStatus?.let { DTTUtils.getDTTHeaders(it) }
                ?: dttBookingUtils.generateDTTHeaders(
                    operationName = AndroidDeleteCartMutation.OPERATION_NAME
                )
        )

    /**
     * Method to extend the expiration of a cart using DTT mutation extendCartExpiration
     *
     * @param input - [CommerceExtendCartExpirationInput] used to identify the cart
     */
    suspend fun extendCartExpiration(
        input: CommerceExtendCartExpirationInput
    ): Either<GQLResponse<AndroidCommerceExtendCartExpirationMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            mutationToExecute = AndroidCommerceExtendCartExpirationMutation(input),
            headers = dttBookingUtils.generateDTTHeaders(
                operationName = AndroidCommerceExtendCartExpirationMutation.OPERATION_NAME
            )
        )

    /**
     * Method to update cart add-ons using DTT UXL mutation updateCartAddOns that takes
     * input [AndroidUpdateCartAddOnsMutation].
     * The response is used to create CartModel.
     */
    suspend fun updateCartAddOns(
        input: CommerceUpdateCartAddOnsInput
    ): Either<GQLResponse<AndroidUpdateCartAddOnsMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            AndroidUpdateCartAddOnsMutation(input),
            headers = dttBookingUtils.generateDTTHeaders(
                operationName = AndroidUpdateCartAddOnsMutation.OPERATION_NAME
            )
        )

    /**
     * Method to update cart non room products using DTT UXL mutation updateCartNonRoomProducts that takes
     * input [AndroidUpdateCartNonRoomProductsMutation].
     * The response is used to create CartModel.
     */
    suspend fun updateCartNonRoomProducts(
        input: CommerceUpdateCartAddOnsInput
    ): Either<GQLResponse<AndroidUpdateCartNonRoomProductsMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            AndroidUpdateCartNonRoomProductsMutation(input),
            headers = dttBookingUtils.generateDTTHeaders(
                operationName = AndroidUpdateCartNonRoomProductsMutation.OPERATION_NAME
            )
        )

    /**
     * Method to update an individual line item in an order using DTT UXL mutation updateOrderLineItem
     * that takes input [CommerceUpdateOrderLineItemInput]
     *
     * @param uxlMigrationStatus - override the booking generated DTT headers if provided.
     */
    suspend fun updateOrderLineItem(
        input: CommerceUpdateOrderLineItemInput,
        uxlMigrationStatus: String? = null
    ): Either<GQLResponse<AndroidUpdateOrderLineItemMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            AndroidUpdateOrderLineItemMutation(input),
            headers = uxlMigrationStatus?.let { DTTUtils.getDTTHeaders(it) }
                ?: dttBookingUtils.generateDTTHeaders(
                    operationName = AndroidUpdateOrderLineItemMutation.OPERATION_NAME
                )
        )

    /**
     * Method to update cart add-ons using DTT UXL mutation updateCartCertificates that takes
     * input [AndroidUpdateCartRedemptionRecommendationsMutation].
     * The response is used to create CartModel.
     */
    suspend fun updateCartCertificates(
        cartId: String,
        input: List<CommerceUpdateCartRedemptionRecommendationsInput>
    ): Either<GQLResponse<AndroidUpdateCartRedemptionRecommendationsMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            AndroidUpdateCartRedemptionRecommendationsMutation(
                cartId = cartId,
                input = input
            ),
            headers = dttBookingUtils.generateDTTHeaders(
                operationName = AndroidUpdateCartRedemptionRecommendationsMutation.OPERATION_NAME
            )
        )

    /**
     * Mutation used to fetch cancellation fee during the cancellation of a line item (room) in a multi-room Trip,
     * if there is no cancellation fee the line item is automatically cancelled
     */
    suspend fun cancelOrderLineItem(
        commerceCancelOrderItemInput: CommerceCancelOrderItemInput,
        uxlMigrationStatus: String?
    ): Either<GQLResponse<AndroidCancelOrderLineItemMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            headers = DTTUtils.getDTTHeaders(uxlMigrationStatus),
            mutationToExecute = AndroidCancelOrderLineItemMutation(
                input = commerceCancelOrderItemInput
            )
        )

    /**
     * Mutation used to perform cancellation of a line item (room) in a multi-room Trip after a cancellation fee
     * was returned from the [cancelOrderLineItem] call and the user has selected confirm
     */
    suspend fun confirmCancelOrderLineItem(
        commerceCancelOrderItemInput: CommerceCancelOrderItemInput,
        uxlMigrationStatus: String?
    ): Either<GQLResponse<AndroidConfirmCancelOrderLineItemMutation.Data>, GQLError> =
        marriottEndPoint.mutate(
            headers = DTTUtils.getDTTHeaders(uxlMigrationStatus),
            mutationToExecute = AndroidConfirmCancelOrderLineItemMutation(
                input = commerceCancelOrderItemInput
            )
        )
}
