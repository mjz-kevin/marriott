package com.marriott.mrt.v10.core.repositories.carts

import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCartMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.AndroidCreateCartToModifyOrderMutation
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCart
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.AndroidCommerceCartProductTypeHotelRoom
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCartAddOnsByRoomInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCartAddOnsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCartNonRoomProductAddOnsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCartRedeemCurrencyType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCartRedemptionOptionsSelection
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateCartInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateCartItemGroupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateCartToModifyOrderInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceCreateCartToModifyOrderItemGroupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceExtendCartExpirationInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceNrpAddOnType
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartAddOnsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartAddOnsItemGroupInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartAddOnsItemInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartAwardRecommendationsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartNrpAddOnsInput
import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceUpdateCartRedemptionRecommendationsInput
import com.marriott.mrt.bonvoy_api.gql.GQLResponse
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.emptyToNull
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.extensions.isGreaterThan
import com.marriott.mrt.core.resolver.MRTContentResolver
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.cart.toCartModel
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.cart.toNonRoomProductsMap
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.cart.toRatePoint
import com.marriott.mrt.v10.core.networking.graphql_services.extensions.booking.cart.toRoomAddOnsMap
import com.marriott.mrt.v10.core.networking.graphql_services.services.BookingGQLService
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.persistence.models.carts.toFreeNightAward
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RatePointsPrice
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.repositories.user.observeUser
import com.marriott.mrt.v10.core.util.NetworkExtensions.mapToEither
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.core.util.date.MRTDateResolver
import com.marriott.mrt.v10.core.util.filterTerminalValues
import com.marriott.mrt.v10.features.booking.common.RoomPreferenceCategory
import com.marriott.mrt.v10.features.booking.sub_features.housekeeping.HousekeepingUtils
import com.marriott.mrt.v10.features.booking.sub_features.housekeeping.isHouseKeepingAddOn
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.util.Date
import javax.inject.Inject

const val API_ERROR_CART_DATA_MISSING_FROM_UXL = "Commerce Cart data missing from UXL."
const val API_ERROR_GUEST_NOT_AUTHORIZED_CODE = "RCM538"
const val API_ERROR_GUEST_NOT_AUTHORIZED_FIELD = "rrv.rate.user.notAuthorized"

/**
 * Makes any Carts related network calls to the UXL backend for DTT.
 */
class DTTCartBuilder @Inject constructor(
        private val authManager: AuthManager,
        private val dateResolver: MRTDateResolver,
        private val userRepository: UserRepository,
        private val configRepository: ConfigRepository,
        private val featureFlagRepository: FeatureFlagRepository,
        private val bookingGQLService: BookingGQLService,
        propertyRepository: PropertyRepository,
        contentResolver: MRTContentResolver
) {
    private val housekeepingUtils: HousekeepingUtils = HousekeepingUtils(
            propertyRepository,
            contentResolver
    )

    /**
     * Make an GQL call to create the cart for both normal and modify flows.
     * Prefills any add-ons and NRPs the user has selected.
     * Includes error handling for createCart and createCartToModifyOrder
     */
    suspend fun buildCreateCart(
        booking: BookingModel
    ): Either<CartModel, ApiError> = withContext(Dispatchers.IO) {
        val enableCertificationOption = shouldEnableCertificationOption(booking)

        return@withContext if (booking.reservation.isExistingReservation()) {
            val inputForModify =
                createCommerceCreateCartInputForModify(booking, enableCertificationOption)

            when (
                val response =
                    bookingGQLService.createCartToModifyOrder(input = inputForModify)
            ) {
                is Either.Failure -> {
                    Either.Failure(
                        reason = ApiError(message = "createCartToModifyOrder response error.")
                    )
                }

                is Either.Success -> {
                    handleModifyOrderResponse(response, booking, enableCertificationOption)
                }
            }
        } else {
            val input = createCommerceCreateCartInput(booking, enableCertificationOption)

            when (val response = bookingGQLService.createCart(input = input)) {
                is Either.Failure -> {
                    Either.Failure(response.reason.toApiError())
                }

                is Either.Success -> {
                    handleCreateCartResponse(response, enableCertificationOption)
                }
            }
        }
    }

    /**
     * Make an API call to edit an existing cart and apply the [certificatesToUse],
     * or if list is empty, turn OFF the certificates the user may have previously queried for.
     *
     * @param cartId cart id to update certificate choice
     * @param cartLineItemGroupId group associated with the cart
     * @param certificatesToUse list of certificates that the user has chosen to use for reservation
     * @param eligibleFNAs list of all eligible FNAs even if user has not chosen to use for reservation
     * @param cartTotalPointsWithCerts [RatePointsPrice] is the amount if FNAs are redeemed
     *      getting this from the createCart call as the return from updating certs will be more if
     *      certs are turned off otherwise should use existing cart data
     */
    suspend fun buildUpdateCartCertificates(
        cartId: String,
        cartLineItemGroupId: String,
        certificatesToUse: List<FreeNightAwardModel>,
        eligibleFNAs: List<FreeNightAwardModel>,
        confirmationNumber: String?,
        cartTotalPointsWithCerts: RatePointsPrice?
    ): Either<CartModel, ApiError> = withContext(Dispatchers.IO) {
        /**
         * [redemptionOptions] is a list of what types of redemptions that the user is using
         * for the reservation example if using only points and no FNAs then list will be just [POINTS]
         * but if the user is using FNAs for some nights we send over [POINTS, CERTIFICATES]
         */
        val redemptionOptions = if (certificatesToUse.isEmpty()) {
            listOf(CommerceCartRedemptionOptionsSelection.POINTS)
        } else {
            listOf(
                CommerceCartRedemptionOptionsSelection.POINTS,
                CommerceCartRedemptionOptionsSelection.CERTIFICATES,
            )
        }

        /**
         * [isApplyFnaWithTopOff], [isFreeNightAwardRequired], [isFullPointsRequired] are all set to
         * [true] this is on purpose because the way it works with UXL is that we only send back information
         * if any are false those will be excluded so best thing to do is always set to [true] as they requested
         */
        val cartCertificateInput = CommerceUpdateCartRedemptionRecommendationsInput(
            cartLineItemGroupId = cartLineItemGroupId,
            awardRecommendations = certificatesToUse.map {
                it.toAwardRecommendations()
            }.emptyToNull().toOptional(),
            isApplyFnaWithTopOff = true,
            isFreeNightAwardRequired = true,
            isFullPointsRequired = true,
            redemptionOptionsSelection = redemptionOptions.toOptional(),
            confirmationNumber = confirmationNumber.toOptional()
        )

        val cartCertificateResponse = bookingGQLService.updateCartCertificates(
            cartId = cartId,
            input = listOf(cartCertificateInput)
        )

        return@withContext if (cartCertificateResponse is Either.Success) {
            cartCertificateResponse.value.response?.commerce?.cart?.updateCartRedemptionRecommendations?.androidCommerceUpdateCartRedemptionRecommendationsResults
                ?.cart?.androidCommerceCart?.let { cart ->
                    val items = cart.itemGroups?.firstOrNull()?.items
                    Either.Success(
                        cart.toCartModel(
                            eligibleFNAs = eligibleFNAs,
                            addOns = items.toRoomAddOnsMap(),
                            nonRoomProducts = items.toNonRoomProductsMap(),
                            cartTotalPointsWithCerts = cartTotalPointsWithCerts,
                        )
                    )
                } ?: Either.Failure(ApiError(API_ERROR_CART_DATA_MISSING_FROM_UXL))
        } else {
            val reason = (cartCertificateResponse as Either.Failure).reason.toApiError()
            Either.Failure(reason)
        }
    }

    /**
     * Method to update the cart add-ons using GQL updateCartAddOns mutation.
     */
    suspend fun buildUpdateCartAddOns(
            booking: BookingModel,
            existingCart: CartModel
    ): Either<CartModel, ApiError> = withContext(Dispatchers.IO) {
        val chinaAppIdentifierAddOn = booking.buildChinaAppIdentifierAddOn()
        val cartAddOnsResponse = bookingGQLService.updateCartAddOns(
                CommerceUpdateCartAddOnsInput(
                        cartId = existingCart.id,
                        itemGroups = booking.toGQLReadyUpdateCartAddOns(
                                lineItemGroupId = existingCart.lineItemGroupId,
                                lineItemIds = existingCart.lineItemIds,
                                chinaAppIdentifier = chinaAppIdentifierAddOn
                        )
                )
        )

        return@withContext if (cartAddOnsResponse is Either.Success) {
            //TODO: APP-36431 Error Handling
            cartAddOnsResponse.value.response?.commerce?.cart?.updateCartAddOns
                    ?.androidCommerceUpdateCartAddOns?.cart?.androidCommerceCart?.let { cart ->
                        val items = cart.itemGroups?.firstOrNull()?.items
                        Either.Success(
                                cart.toCartModel(
                                    //Passing in what was in the existing cart as create cart value should be used as it is the amount if certs were used
                                        eligibleFNAs = existingCart.eligibleFNAs,
                                        cartTotalPointsWithCerts = existingCart.totalPointsCostWithCertsRate,
                                        addOns = items.toRoomAddOnsMap(),
                                        nonRoomProducts = items.toNonRoomProductsMap(),
                                )
                        )
                    } ?: Either.Failure(ApiError(API_ERROR_CART_DATA_MISSING_FROM_UXL))
        } else {
            val reason = (cartAddOnsResponse as Either.Failure).reason.toApiError()
            Either.Failure(reason)
        }
    }

    /**
     * Makes a GQL call to update the NRPs associated with the cart.
     * DTT UXL: updateCartNonRoomProducts
     */
    suspend fun buildUpdateCartNonRoomProducts(
            booking: BookingModel,
            existingCart: CartModel
    ): Either<CartModel, ApiError> = withContext(Dispatchers.IO) {
        val cartAddOnsResponse = bookingGQLService.updateCartNonRoomProducts(
                CommerceUpdateCartAddOnsInput(
                        cartId = existingCart.id,
                        itemGroups = booking.toGQLReadyUpdateCartNonRoomProducts(
                                lineItemGroupId = existingCart.lineItemGroupId,
                                lineItemIds = existingCart.lineItemIds
                        )
                )
        )

        return@withContext when (cartAddOnsResponse) {
            // TODO: APP-32069 - NRPs Error Handling
            is Either.Success -> {
                cartAddOnsResponse.value.response?.commerce?.cart?.updateCartAddOns
                        ?.androidCommerceUpdateCartNonRoomProducts?.cart?.androidCommerceCart?.let { cart ->
                            val items = cart.itemGroups?.firstOrNull()?.items
                            val segments =
                                    items?.firstOrNull()?.productType?.androidCommerceCartProductTypeHotelRoom?.segments

                            if (items?.isNotEmpty() == true && segments?.isNotEmpty() == true) {
                                Either.Success(
                                        cart.toCartModel(
                                                eligibleFNAs = existingCart.eligibleFNAs,
                                                addOns = items.toRoomAddOnsMap(),
                                                nonRoomProducts = items.toNonRoomProductsMap(),
                                            //Passing in what was in the existing cart as create cart value should be used as it is the amount if certs were used
                                                cartTotalPointsWithCerts = existingCart.totalPointsCostWithCertsRate,
                                        )
                                )
                            } else {
                                Either.Failure(ApiError("Commerce Cart data missing from UXL."))
                            }
                        } ?: Either.Failure(ApiError("Commerce Cart data missing from UXL."))
            }

            is Either.Failure -> {
                val reason = (cartAddOnsResponse).reason.toApiError()
                Either.Failure(reason)
            }
        }
    }

    /**
     * Method to delete the cart using GQL deleteCartById and release all of the products it may be holding.
     *
     * @param cartId - id of the cart that should be deleted
     */
    suspend fun buildDeleteCart(
            cartId: String
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        val deleteCartResponse = bookingGQLService.deleteCartById(id = cartId)
        return@withContext deleteCartResponse.mapToEither("Failed to delete cartById") {}
    }

    /**
     * Method to extend the expiration timer of a cart
     *
     * @param cartId - id of the cart being extended
     */
    suspend fun buildExtendCart(
        cartId: String
    ): Either<Unit, ApiError> = withContext(Dispatchers.IO) {
        bookingGQLService.extendCartExpiration(
            CommerceExtendCartExpirationInput(
                cartId = cartId
            )
        ).mapToEither("Failed to extend the cart expiration") {}
    }

    /**
     * Method to create the cart input body for non-modify flow
     */
    private fun createCommerceCreateCartInput(
            booking: BookingModel,
            enableCertificationOption: Boolean
    ) =
            CommerceCreateCartInput(
                    customerId = authManager.customerId.toOptional(),
                    itemGroups = listOf(
                            CommerceCreateCartItemGroupInput(
                                    productId = booking.roomRate.getRateProductId().getOrDefault(),
                                    isFullPointsRequired = booking.isBookingWithPoints(),
                                    quantity = booking.search.numberOfRooms.toOptional(),
                                    addOns = booking.toGQLReadyCreateCartAddOns().toOptional(),
                                    isApplyFnaWithTopOff = enableCertificationOption.toOptional(),
                                    isFreeNightAwardRequired = enableCertificationOption.toOptional(),
                                    nonRoomProductAddOns = booking.buildCreateCartNonRoomProducts()
                                            .toOptional()
                            )
                    ).toOptional()
            )

    /**
     * Method to create the cart input body for createCartToModifyOrder
     */
    private fun createCommerceCreateCartInputForModify(
            booking: BookingModel,
            enableCertificationOption: Boolean
    ) =
            CommerceCreateCartToModifyOrderInput(
                    customerId = authManager.customerId.toOptional(),
                    confirmationNumber = booking.reservation.confirmation?.getPrimaryConfirmationNumberForModify()
                        .orEmpty(),
                    itemGroups = listOf(
                            CommerceCreateCartToModifyOrderItemGroupInput(
                                    productId = booking.roomRate.getRateProductId().getOrDefault().toOptional(),
                                    isFullPointsRequired = booking.isBookingWithPoints(),
                                    quantity = booking.search.numberOfRooms.toOptional(),
                                    addOns = booking.toGQLReadyCreateCartAddOns().toOptional(),
                                    isApplyFnaWithTopOff = enableCertificationOption,
                                    isFreeNightAwardRequired = enableCertificationOption,
                                    nonRoomProductAddOns = booking.buildCreateCartNonRoomProducts()
                                            .toOptional()
                            )
                    ).toOptional()
            )

    /**
     * Helper method to create the cart success response for both createCart and createCartToModifyOrder
     */
    private suspend fun handleCreateCartSuccessResponse(
        cart: AndroidCommerceCart,
        enableCertificationOption: Boolean,
        confirmationNumber: String?
    ): Either<CartModel, ApiError> {
        val items = cart.itemGroups?.firstOrNull()?.items
        val eligibleFNAs =
            items?.firstOrNull()?.redemptionDetail?.androidCommerceCartItemRedemptionDetails?.awardDetails?.map { awards ->
                awards.toFreeNightAward(dateResolver)
            }.orEmpty()
        // if a new cart was just created to fetch eligible FNAs
        // submit updateCartCertificates to turn off certificates until user chooses to apply one
        if (enableCertificationOption) {
            /**
             * on createCart we check for FNAs if a redemption rate this turns off
             * FNAs till the user chooses one. Since DTT is returning all the required
             * fields on each cart call return this to be converted to cart model
             * rather than the main createCart call.
             */
            return buildUpdateCartCertificates(
                cartId = cart.id,
                cartLineItemGroupId = cart.itemGroups?.firstOrNull()?.id.orEmpty(),
                certificatesToUse = emptyList(),
                eligibleFNAs = eligibleFNAs,
                confirmationNumber = confirmationNumber,
                cartTotalPointsWithCerts = cart.redemptionDetail.toRatePoint()
            )
        }
        return Either.Success(
            cart.toCartModel(
                eligibleFNAs = eligibleFNAs,
                addOns = items.toRoomAddOnsMap(),
                nonRoomProducts = items.toNonRoomProductsMap(),
                cartTotalPointsWithCerts = cart.redemptionDetail.toRatePoint()
            )
        )
    }

    /**
     * Get warning contains "Guest not Authorized" code
     */
    private fun getGuestNotAuthorizedWarning(
        warnings: List<AndroidCommerceCartProductTypeHotelRoom.Warning>
    ): AndroidCommerceCartProductTypeHotelRoom.Warning? {
        return warnings.firstOrNull { warning ->
            warning.code?.equals(API_ERROR_GUEST_NOT_AUTHORIZED_CODE, ignoreCase = true) == true ||
                warning.code?.contains(API_ERROR_GUEST_NOT_AUTHORIZED_FIELD, ignoreCase = true) == true
        }
    }

    /**
     * Calculates whether certification option should be enabled based on user state and booking details
     */
    private suspend fun shouldEnableCertificationOption(
        booking: BookingModel
    ): Boolean {
        if (authManager.isUserSignedIn()) {
            val hasCertificates =
                userRepository.rewards.observeUser().filterTerminalValues().first()
                    .value()?.certificates?.details?.size.isGreaterThan(0) == true
            val isBookingWithPoints = booking.isBookingWithPoints()
            val isMultiRoom = booking.search.isMultiRoom()
            val isFlagEnabled = featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.FREE_NIGHT_AWARDS
            )
            return hasCertificates && isBookingWithPoints && !isMultiRoom && isFlagEnabled
        }
        return false
    }

    /**
     * Handles the modify order flow response
     */
    private suspend fun handleModifyOrderResponse(
        response: Either.Success<GQLResponse<AndroidCreateCartToModifyOrderMutation.Data>>,
        booking: BookingModel,
        enableCertificationOption: Boolean
    ): Either<CartModel, ApiError> {
        val cart = response.value.response?.getCart()
        val warnings = cart.extractRoomWarnings()
        val notAuthorizedWarning = getGuestNotAuthorizedWarning(warnings)
        if (notAuthorizedWarning != null) {
            return Either.Failure(
                ApiError(
                    message = notAuthorizedWarning.message,
                    field = API_ERROR_GUEST_NOT_AUTHORIZED_FIELD
                )
            )
        }
        return cart?.let {
            handleCreateCartSuccessResponse(
                cart = cart,
                enableCertificationOption = enableCertificationOption,
                confirmationNumber = booking.reservation.confirmation?.getPrimaryConfirmationNumberForModify()
            )
        } ?: Either.Failure(ApiError(API_ERROR_CART_DATA_MISSING_FROM_UXL))
    }

    /**
     * Handles the normal create cart flow response
     */
    private suspend fun handleCreateCartResponse(
        response: Either.Success<GQLResponse<AndroidCreateCartMutation.Data>>,
        enableCertificationOption: Boolean
    ): Either<CartModel, ApiError> {
        val cart = response.value.response?.getCart()
        val warnings = cart.extractRoomWarnings()
        val notAuthorizedWarning = getGuestNotAuthorizedWarning(warnings)
        if (notAuthorizedWarning != null) {
            return Either.Failure(
                ApiError(
                    message = notAuthorizedWarning.message,
                    field = API_ERROR_GUEST_NOT_AUTHORIZED_FIELD
                )
            )
        }
        return cart?.let {
            handleCreateCartSuccessResponse(
                cart = cart,
                enableCertificationOption = enableCertificationOption,
                confirmationNumber = null //This is createCart not modify should always be null
            )
        } ?: Either.Failure(ApiError(API_ERROR_CART_DATA_MISSING_FROM_UXL))
    }

    /**
     * @return The list of RoomAddOns for submission in the DTT UXL Cart Input.
     */
    private fun BookingModel.getGQLRoomAddOns() = this.reservation.roomAddOns.filterNot {
        // filter out bed add-ons (not supported by API)
        it.categoryCode == RoomPreferenceCategory.BED.id ||
                // filter out housekeeping add-ons since they're being added separately
                isHouseKeepingAddOn(it.id)
    } + housekeepingUtils.getApiReadyAddOns(this)

    /**
     * @return the list of API ready [CommerceCartAddOnsByRoomInput] (add-ons) for the DTT UXL Create Cart Input. Null if empty
     */
    private fun BookingModel.toGQLReadyCreateCartAddOns(): List<CommerceCartAddOnsByRoomInput>? {
        val addOns = this.getGQLRoomAddOns().groupBy { it.ordinal }.map { roomAddOns ->
            CommerceCartAddOnsByRoomInput(
                    addOnDetails = roomAddOns.value.map { it.toCartAddOn() }.toOptional(),
                    ordinal = roomAddOns.key?.toInt().getOrDefault()
            )
        }

        return addOns.emptyToNull()
    }

    /**
     * @return the list of API ready [CommerceUpdateCartAddOnsItemGroupInput] (add-ons) for the DTT UXL UpdateCartAddOns Input.
     */
    private fun BookingModel.toGQLReadyUpdateCartAddOns(
            lineItemGroupId: String,
            lineItemIds: List<String>,
            chinaAppIdentifier: CommerceCartAddOnsInput? = null
    ): List<CommerceUpdateCartAddOnsItemGroupInput> =
            listOf(
                    CommerceUpdateCartAddOnsItemGroupInput(
                            cartLineItemGroupId = lineItemGroupId,
                            itemAddOns = makeItemAddOnsInput(
                                    itemIds = lineItemIds,
                                    roomAddOns = this.getGQLRoomAddOns(),
                                    chinaAppIdentifier = chinaAppIdentifier
                            ),
                            confirmationNumber = this.reservation.confirmation?.getPrimaryConfirmationNumberForModify()
                                .toOptional(),
                    )
            )

    /**
     * Build China app identifier AddOn
     */
    private suspend fun BookingModel.buildChinaAppIdentifierAddOn(): CommerceCartAddOnsInput? {
        val chinaAppIdentifier = configRepository.config().firstOrNull()?.chinaAppIdentifier
        if (chinaAppIdentifier.isNullOrEmpty()) {
            return null
        }
        // get formatted start and end dates
        val startDate = dateResolver.dateToString(Date(search.startDate.getOrDefault()))
        val endDate = dateResolver.dateToString(Date(search.endDate.getOrDefault()))
        return CommerceCartAddOnsInput(
            id = chinaAppIdentifier.toOptional(),
            requestCode = chinaAppIdentifier,
            startDate = startDate.toOptional(),
            endDate = endDate.toOptional(),
        )
    }
}

private fun FreeNightAwardModel.toAwardRecommendations(): CommerceUpdateCartAwardRecommendationsInput =
        CommerceUpdateCartAwardRecommendationsInput(
                awardNumber = certificateNumber.toString(),
                awardTypeCode = awardTypeCode,
                redeemCurrencyType = CommerceCartRedeemCurrencyType.CERTIFICATES,
        )

/**
 * Convert from [RoomAddOn] to API ready add-on [CommerceCartAddOnsInput] for the DTT UXL Cart Input.
 */
private fun RoomAddOn.toCartAddOn() = CommerceCartAddOnsInput(
        id = id.toOptional(),
        startDate = startDate.toOptional(),
        endDate = endDate.toOptional(),
        requestCode = id //For DTT looks like the ID is the request code
)

/**
 * Convert from [NonRoomProduct] to API ready add-on [CommerceUpdateCartNrpAddOnsInput] for the DTT UXL Cart Input.
 * TODO - determine final [nonRoomProductType] once schema is finalized https://marriottcloud.atlassian.net/browse/APP-38646
 * TODO - determine if quantity will change for MVP right now only one can be selected since only for SRBs
 * TODO - determine if this is the final schema for Non Room Product since we are missing the rate code or is ID enough?
 */
private fun NonRoomProduct.toNonRoomProductAddOn(): CommerceUpdateCartNrpAddOnsInput =
        CommerceUpdateCartNrpAddOnsInput(
                id = id,
                nonRoomProductType = CommerceNrpAddOnType.ANCILLARY,
                quantity = 1,
        )

/**
 * This Assumes that the Line Item from the list and the Room Add Ordinal from Room Add Ons
 * match up for example items[0] = ordinal 1 (because of Base 0 vs Ordinal is Base 1)
 * TODO Verify with APP-42206
 * @return the list of API ready [CommerceUpdateCartAddOnsItemInput], one item input for each room
 */
private fun makeItemAddOnsInput(
        itemIds: List<String>,
        roomAddOns: List<RoomAddOn>,
        chinaAppIdentifier: CommerceCartAddOnsInput? = null
): List<CommerceUpdateCartAddOnsItemInput> =
        itemIds.mapIndexed { index, item ->
            val addOnInputs = roomAddOns.filter {
                it.ordinal?.toInt() == index + 1
            }.map { it.toCartAddOn() }.toMutableList()

            // Append the China app identifier addon
            if (chinaAppIdentifier != null) {
                addOnInputs.add(chinaAppIdentifier)
            }

            CommerceUpdateCartAddOnsItemInput(
                    cartLineItemId = item,
                    addOns = addOnInputs.emptyToNull().toOptional(),
                    isRemoveAllAddOns = addOnInputs.isEmpty().toOptional()
            )
        }

/**
 * Currently only Single Room Bookings can have NRPs
 * @return the list of API ready [CommerceCartNonRoomProductAddOnsInput] (non room products) for the DTT UXL Create Cart Input. Null if empty
 */
private fun BookingModel.buildCreateCartNonRoomProducts(): List<CommerceCartNonRoomProductAddOnsInput>? {
    val nonRoomProducts = this.reservation.nonRoomProducts.map { nonRoomProduct ->
        CommerceCartNonRoomProductAddOnsInput(
                id = nonRoomProduct.id,
                nonRoomProductType = CommerceNrpAddOnType.ANCILLARY, // TODO: APP-38646 revisit this for different enum values
                ordinal = nonRoomProduct.ordinal,
                quantity = 1 //Hardcoded because NRPs for now can only have quantity of 1
        )
    }

    return nonRoomProducts.emptyToNull()
}

/**
 * @return the list of API ready [CommerceUpdateCartAddOnsItemGroupInput] (Non Room Products) for the DTT UXL UpdateCartAddOns Input.
 */
private fun BookingModel.toGQLReadyUpdateCartNonRoomProducts(
        lineItemGroupId: String,
        lineItemIds: List<String>,
): List<CommerceUpdateCartAddOnsItemGroupInput> =
        listOf(
                CommerceUpdateCartAddOnsItemGroupInput(
                        cartLineItemGroupId = lineItemGroupId,
                        itemAddOns = makeItemNonRoomProductsInput(
                                itemIds = lineItemIds,
                                nonRoomProducts = this.reservation.nonRoomProducts,
                        ),
                        confirmationNumber = this.reservation.confirmation?.getPrimaryConfirmationNumberForModify()
                            .toOptional(),
                )
        )

/**
 * @return the list of API ready [CommerceUpdateCartAddOnsItemInput], one item input for each room
 */
private fun makeItemNonRoomProductsInput(
        itemIds: List<String>,
        nonRoomProducts: List<NonRoomProduct>
): List<CommerceUpdateCartAddOnsItemInput> {
    val list = nonRoomProducts.map { nonRoomProduct ->
        nonRoomProduct.toNonRoomProductAddOn()
    }

    return listOf(
            CommerceUpdateCartAddOnsItemInput(
                    cartLineItemId = itemIds.first(),
                    isRemoveAllNonRoomProductAddOns = nonRoomProducts.isEmpty().toOptional(),
                    nonRoomProductAddOns = list.ifEmpty {
                        null
                    }.toOptional()
            )
    )
}

private fun AndroidCreateCartMutation.Data.getCart(): AndroidCommerceCart? =
    commerce.cart.createCart.androidCommerceCreateCartResults?.cart?.androidCommerceCart

private fun AndroidCreateCartToModifyOrderMutation.Data.getCart(): AndroidCommerceCart? =
    commerce.cart.createCartToModifyOrder.androidCommerceCreateCartToModifyOrderResponse.cart?.androidCommerceCart

/** Extract room warnings from cart. Shared by createCart and createCartToModifyOrder flows. */
private fun AndroidCommerceCart?.extractRoomWarnings(): List<AndroidCommerceCartProductTypeHotelRoom.Warning> =
    this?.itemGroups?.firstOrNull()?.items?.firstOrNull()?.productType?.androidCommerceCartProductTypeHotelRoom?.warnings
        ?: emptyList()
