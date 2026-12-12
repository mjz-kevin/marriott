package com.marriott.mrt.v10.core.repositories.carts

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.carts.FreeNightAwardModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.reservation.NonRoomProduct
import com.marriott.mrt.v10.core.persistence.models.reservation.RoomAddOn
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CartsRepository @Inject constructor(
        private val dttCartBuilder: DTTCartBuilder,
        private val cartBuilder: CartBuilder,
        private val featureFlagRepository: FeatureFlagRepository,
        private val dttBookingUtils: DTTBookingUtils
) {

    /**
     * Holds onto the current [CartModel] for booking a reservation.
     * May be [null] to indicate loading while refreshing content.
     */
    private val cartStateFlow: MutableStateFlow<CartModel?> = MutableStateFlow(null)
    val cartFlow: Flow<CartModel?> = cartStateFlow

    fun getExistingCart(): CartModel? = cartStateFlow.value

    /**
     * (A) Makes backend call attempting to create a new cart.
     * (B) If eAPI, re-fetches carts.total-pricing to get an updated [CartModel].
     * (C) Updates the [cartStateFlow] with the corresponding [CartModel]
     *      from step (A) when DTT, or step (B) when eAPI.
     *
     * If steps (A) or (B) fail, returns a [LoadingState.Error] and clears out the [cartStateFlow].
     */
    suspend fun createCart(booking: BookingModel): LoadingState<CartModel> =
            if (dttBookingUtils.isDTTEnabled(booking)) {
                dttCartBuilder.buildCreateCart(booking)
                        .mapToLoadingState()
            } else {
                when (
                    val response = cartBuilder.buildCreateCart(booking)
                ) {
                    is Either.Failure -> LoadingState.Error(error = response.reason)
                    is Either.Success -> getCartDetails(cartMetaData = response.value)
                }
            }.updateCartStateFlow(booking = booking)

    /**
     * Make an eAPI/GQL call based on the value of MRTDTTReviewResCartFeature feature flag.
     * eAPI: POST v2/carts/<cartId>
     * DTT UXL: updateCartRedemptionRecommendations
     *
     * (A) Makes backend call attempting to apply FNA certificates to the cart
     * (B) If eAPI, re-fetches carts.total-pricing to get an updated [CartModel].
     * (C) Updates the [cartStateFlow] with the corresponding [CartModel]
     *      from step (A) when DTT, or step (B) when eAPI.
     *
     * If steps (A) or (B) fail, returns a [LoadingState.Error] and clears out the [cartStateFlow].
     */
    suspend fun applyCertificatesToCart(
            cartId: String,
            certificatesToUse: List<FreeNightAwardModel>,
            booking: BookingModel
    ): LoadingState<CartModel> =
            if (dttBookingUtils.isDTTEnabled(booking)) {
                dttCartBuilder.buildUpdateCartCertificates(
                        cartId = cartId,
                        certificatesToUse = certificatesToUse,
                        eligibleFNAs = getExistingCart()?.eligibleFNAs.orEmpty(),
                        cartLineItemGroupId = getExistingCart()?.lineItemGroupId.orEmpty(),
                        confirmationNumber = booking.reservation.confirmation?.getPrimaryConfirmationNumberForModify(),
                    //Passing in what was in the existing cart as create cart value should be used as it is the amount if certs were used
                        cartTotalPointsWithCerts = getExistingCart()?.totalPointsCostWithCertsRate,
                ).mapToLoadingState()
            } else {
                when (
                    val response = cartBuilder.buildUpdateCartCertificates(
                            cartId = cartId,
                            certificatesToUse = certificatesToUse,
                            eligibleFNAs = getExistingCart()?.eligibleFNAs.orEmpty()
                    )
                ) {
                    is Either.Failure -> LoadingState.Error(error = response.reason)
                    is Either.Success -> getCartDetails(cartMetaData = response.value)
                }
            }.updateCartStateFlowOnSuccess()

    /**
     * Make an eAPI/GQL call based on the value of MRTDTTReviewResCartFeature feature flag.
     * eAPI: POST v2/carts/<cartId>
     * DTT UXL: updateCartAddOns
     *
     * (A) Makes backend call attempting to add the add-ons to the cart
     * (B) If eAPI, re-fetches carts.total-pricing to get an updated [CartModel].
     * (C) Updates the [cartStateFlow] with the corresponding [CartModel]
     *      from step (A) when DTT, or step (B) when eAPI.
     *
     * If steps (A) or (B) fail, returns a [LoadingState.Error] and clears out the [cartStateFlow].
     */
    suspend fun updateCartAddOns(
            booking: BookingModel,
    ): LoadingState<CartModel> = getExistingCart()?.let { cart ->
        if (dttBookingUtils.isDTTEnabled(booking)) {
            dttCartBuilder.buildUpdateCartAddOns(booking, cart).mapToLoadingState()
        } else {
            when (
                val response = cartBuilder.buildUpdateCartAddOns(booking, cart)
            ) {
                is Either.Failure -> LoadingState.Error(error = response.reason)
                is Either.Success -> getCartDetails(cartMetaData = response.value)
            }
        }.updateCartStateFlowOnSuccess()
    } ?: LoadingState.Error(value = null, error = ApiError("No Existing Cart"))

    /**
     *
     * If DTT FF is ON, a Single Room Booking, and Non-Room Product FF is ON.
     * Also ensures that a cart already exists before attempting the edit cart call.
     *
     * DTT UXL: updateCartNonRoomProducts
     *
     * (A) Makes backend call attempting to add the NRPs to the cart
     * (B) Updates the [cartStateFlow] with the corresponding [CartModel].
     *
     * In a failure, returns a [LoadingState.Error].
     */
    suspend fun updateCartNonRoomProducts(
        booking: BookingModel,
    ): LoadingState<CartModel>? = getExistingCart()?.let { cart ->
        return if (
            featureFlagRepository.isFlagEnabled(FeatureFlagEntry.ROOM_RATE_NON_ROOM_PRODUCTS) &&
            dttBookingUtils.isDTTEnabled(booking)
        ) {
            dttCartBuilder.buildUpdateCartNonRoomProducts(
                booking = booking,
                existingCart = cart
            ).mapToLoadingState().updateCartStateFlowOnSuccess()
        } else {
            null
        }?.updateCartStateFlowOnSuccess()
    } ?: LoadingState.Error(value = null, error = ApiError("No Existing Cart"))

    /**
     * Makes an API call to extend the duration of this cart while the user is in the cobrand page
     *
     * @param cartId - id of the cart being extended
     * @param booking - booking model of the current booking
     */
    suspend fun extendCartSession(
        cartId: String,
        booking: BookingModel,
    ): LoadingState<Unit> =
        if (dttBookingUtils.isDTTEnabled(booking)) {
            dttCartBuilder.buildExtendCart(cartId).mapToLoadingState()
        } else {
            cartBuilder.buildExtendCart(cartId).mapToLoadingState()
        }

    /**
     * Method to delete the cart in order to free up the product(s) associated with it.
     *
     * @param cartId - id of the cart that should be deleted
     */
    suspend fun deleteCart(
            cartId: String,
            booking: BookingModel
    ): LoadingState<Unit> {
        // if any certificates applied, PATCH cart to remove applied certificates before cart deletion
        // workaround for API issue https://jira.marriott.com/browse/CEAPI-3498
        if (booking.reservation.appliedCertificates.isNotEmpty()) {
            /**
             * Response is ignored because we are deleting cart and if failure or success
             * as the app has nothing it can do either way
             */
            applyCertificatesToCart(
                    cartId = cartId,
                    certificatesToUse = emptyList(),
                    booking = booking
            )
        }

        /**
         * Per UXL Delete Cart By Id will be the same for SRB, MRB, and Modify since the ids on the
         * backend are not changing. The decision was made with APP-34122 not to check anything
         * but the feature flag associated with DTT for the Carts feature.
         */
        val response: Either<Unit, ApiError> = if (
            dttBookingUtils.isDTTEnabled(
                    booking.propertyCode.orEmpty(),
                    FeatureFlagEntry.MRT_DTT_BOOKING_FEATURE
            )
        ) {
            dttCartBuilder.buildDeleteCart(cartId)
        } else {
            cartBuilder.buildDeleteCart(cartId)
        }

        return response.mapToLoadingState().apply {
            // always clear cart state flow when done, whether it succeeded or failed
            cartStateFlow.value = null
        }
    }

    /**
     * Used to clear out the [cartFlow] when the user navigates away from ReviewReservation.
     */
    fun abandonCart() {
        cartStateFlow.value = null
    }

    /**
     * Re-fetches cart details to get an updated [CartModel].
     * eAPI: carts.total-pricing ---- v2/carts/<cartId>/items/<itemId>/total-pricing
     */
    private suspend fun getCartDetails(
            cartMetaData: CartTotalPricingMetaData,
    ): LoadingState<CartModel> =
            cartBuilder.buildCartsTotalPricing(
                    cartId = cartMetaData.id,
                    itemId = cartMetaData.listSize,
                    eligibleFNAs = cartMetaData.eligibleFNAs,
                    addOns = cartMetaData.addOns,
                    nonRoomProducts = cartMetaData.nonRoomProducts
            ).mapToLoadingState()

    /**
     * Extension helper function to update the [cartFlow] instance based on the
     * success / failure of this [LoadingState].
     */
    private suspend fun LoadingState<CartModel>.updateCartStateFlow(
            booking: BookingModel
    ): LoadingState<CartModel> =
            also {
                when {
                    isSuccess -> {
                        cartStateFlow.value = this.successValue()
                    }

                    isError -> {
                        // just in case, DELETE the cart to free up the product so it's not "locked"
                        cartStateFlow.value?.id?.let { cartId ->
                            deleteCart(
                                    cartId = cartId,
                                    booking = booking
                            )
                        }

                        cartStateFlow.value = null
                    }
                }
            }

    /**
     * Extension helper function to update the [cartFlow] instance only on success of this
     * [LoadingState]. When it fails we don't want to clear the cart since we want the user
     * to be able to retry.
     */
    private fun LoadingState<CartModel>.updateCartStateFlowOnSuccess(): LoadingState<CartModel> =
        also {
            if (isSuccess) {
                cartStateFlow.value = this.successValue()
            }
        }
}

/**
 * Helper data class used to pass information about the cart after successful creation / edit
 * to the GET cart details [carts.total-pricing] call.
 *
 * @param id cartId
 * @param listSize used to inform the [cartLineItemId] for eAPI (currently hardcoded to 1 for SRB + MRB)
 * @param eligibleFNAs for the current cart (NOT necessarily the FNAs in use / applied)
 *                  note that the selected + applied FNAs live in the BookingModel
 * @param addOns that are currently applied to the cart
 * @param nonRoomProducts that are currently applied to the cart (ACRS hotels only)
 */
data class CartTotalPricingMetaData(
        val id: String,
        val listSize: Int,
        val eligibleFNAs: List<FreeNightAwardModel>,
        val addOns: Map<String, List<RoomAddOn>>,
        val nonRoomProducts: Map<String, List<NonRoomProduct>>
)
