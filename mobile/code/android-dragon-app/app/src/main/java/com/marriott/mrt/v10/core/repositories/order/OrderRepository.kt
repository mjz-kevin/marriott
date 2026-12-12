package com.marriott.mrt.v10.core.repositories.order

import com.marriott.mrt.bonvoy_api.apollo.marriott.type.CommerceOrderPaymentMethodInput
import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.services.trips.request.PaymentMethodBodyParams
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.carts.CartModel
import com.marriott.mrt.v10.core.persistence.models.user.UserPaymentMethodModel
import com.marriott.mrt.v10.core.repositories.booking.ModifyTripPaymentMethodBuilder
import com.marriott.mrt.v10.core.repositories.booking.ModifyTripsBuilder
import com.marriott.mrt.v10.core.repositories.great_landing.GreatLandingBookingBuilder
import com.marriott.mrt.v10.core.repositories.paymentmethods.DTT_TEMPORARY_PAYMENT_METHOD_ID
import com.marriott.mrt.v10.core.util.NetworkExtensions.toOptional
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import java.util.Locale
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository to manage the creation of booking reservations
 */
@Singleton
class OrderRepository @Inject constructor(
    private val bookTripsBuilder: BookTripsBuilder,
    private val dttBookTripsBuilder: DTTBookTripsBuilder,
    private val modifyTripsBuilder: ModifyTripsBuilder,
    private val dttModifyTripsBuilder: DTTModifyTripsBuilder,
    private val modifyTripPaymentMethodBuilder: ModifyTripPaymentMethodBuilder,
    private val dttModifyTripPaymentMethodBuilder: DTTModifyTripPaymentMethodBuilder,
    private val greatLandingBookingBuilder: GreatLandingBookingBuilder,
    private val dttBookingUtils: DTTBookingUtils
) {

    /**
     * Book a trip using information stored in the BookingModel
     */
    suspend fun bookTrip(
        booking: BookingModel,
        userPaymentMethodModel: UserPaymentMethodModel?,
        isAdvancePayment: Boolean,
        paymentMethodId: String,
        iataNumber: String? = null,
        cart: CartModel,
        gmtOffset: String?,
    ): LoadingState<ReservationConfirmationModel> {
        greatLandingBookingBuilder.build(booking, userPaymentMethodModel).let {
            if (it is Either.Failure) {
                return LoadingState.Error(value = null, error = it.reason)
            }
        }
        return if (dttBookingUtils.isDTTEnabled(booking)) {
            dttBookTripsBuilder.build(
                booking = booking,
                paymentMethod = getGQLPaymentMethodBodyParams(
                    paymentMethodId,
                    isAdvancePayment
                ),
                iataNumber = iataNumber,
                cart = cart
            ).mapToLoadingState()
        } else {
            bookTripsBuilder.build(
                cartId = cart.id,
                booking = booking,
                paymentMethod = getEAPIPaymentMethodBodyParams(
                    paymentMethodId,
                    isAdvancePayment
                ),
                iataNumber = iataNumber,
                gmtOffset = gmtOffset
            ).mapToLoadingState()
        }
    }

    /**
     * Deduct points from each room for a multi room points booking only, returns null for eApi
     *
     * @param booking - used for FF checks
     * @param confirmationModel - used to provide the orderRevisionNumber and roomReservationMetaData
     */
    suspend fun deductPointsFromEachRoom(
        booking: BookingModel,
        confirmationModel: ReservationConfirmationModel
    ): Either<ReservationConfirmationModel, ApiError> =
        if (dttBookingUtils.isDTTEnabled(booking)) {
            dttBookTripsBuilder.forceDeductPointsForEachRoom(
                propertyId = booking.propertyCode.getOrDefault(),
                confirmationModel = confirmationModel
            )
        } else {
            val forceDeductPointsSuccessful: Boolean = bookTripsBuilder.deductPointsForEachRoom(
                tripId = confirmationModel.getPrimaryConfirmationNumber().getOrDefault(),
                itemIds = confirmationModel.getItemIds()
            ).all { it.isSuccess }

            if (forceDeductPointsSuccessful) {
                Either.Success(confirmationModel)
            } else {
                Either.Failure(ApiError("ERROR: eAPI MRB Redemption forceDeductPoints"))
            }
        }

    /**
     * Modify an existing reservation.
     * Includes Error Handling for a null confirmation model.
     */
    suspend fun modifyTrip(
        cartId: String,
        booking: BookingModel,
        isAdvancePayment: Boolean,
        paymentMethodId: String,
        gmtOffset: String? = null,
    ): LoadingState<ReservationConfirmationModel> {
        return if (dttBookingUtils.isDTTEnabled(booking)) {
            if (booking.reservation.confirmation != null) {
                dttModifyTripsBuilder.build(
                    cartId = cartId,
                    booking = booking,
                    paymentMethods = getModifyGQLPaymentMethodBodyParams(
                        paymentMethodId,
                        isAdvancePayment
                    ),
                    gmtOffset = gmtOffset,
                    confirmationModel = booking.reservation.confirmation,
                    propertyId = booking.search.propertyCode?.uppercase(Locale.ROOT)
                        .orEmpty(),
                ).mapToLoadingState()
            } else {
                LoadingState.Error(
                    error = ApiError(
                        message = "Null confirmation model when modifying trip"
                    )
                )
            }
        } else {
            modifyTripsBuilder.build(
                cartId,
                booking,
                paymentMethod = getEAPIPaymentMethodBodyParams(
                    paymentMethodId,
                    isAdvancePayment
                ),
                gmtOffset
            ).mapToLoadingState()
        }
    }

    /**
     * Modify an existing reservation's payment method
     */
    suspend fun modifyTripPaymentMethod(
        booking: BookingModel,
        isAdvancePayment: Boolean,
        paymentMethodId: String
    ): LoadingState<ReservationConfirmationModel> =
        if (dttBookingUtils.isDTTEnabled(booking)) {
            if (booking.reservation.confirmation != null) {
                dttModifyTripPaymentMethodBuilder.build(
                    confirmationModel = booking.reservation.confirmation,
                    propertyId = booking.search.propertyCode?.uppercase(Locale.ROOT)
                        .orEmpty(),
                    paymentTrackingId = booking.reservation.accertifyTransactionId.getOrDefault(),
                    deviceTrackingToken = booking.reservation.inAuthTransactionId,
                    paymentMethods = getGQLPaymentMethodBodyParams(
                        paymentMethodId = paymentMethodId,
                        isAdvancePayment = isAdvancePayment
                    )
                ).mapToLoadingState()
            } else {
                LoadingState.Error(
                    error = ApiError(
                        "Null confirmation model when modifying payment method"
                    )
                )
            }
        } else {
            modifyTripPaymentMethodBuilder.build(
                confirmationNumber = booking.reservation.confirmation?.getPrimaryConfirmationNumber()
                    .orEmpty(),
                itemId = booking.reservation.confirmation?.getItemIds()?.firstOrNull()
                    .orEmpty(),
                paymentMethod = getEAPIPaymentMethodBodyParams(
                    paymentMethodId,
                    isAdvancePayment
                ),
                accertifyTransactionId = booking.reservation.accertifyTransactionId.orEmpty()
            ).mapToLoadingState()
        }

    /**
     * Get the Payment Method Body Params for booking a trip with
     * response
     */
    @Deprecated("Remove when DTT Order migration is complete")
    private fun getEAPIPaymentMethodBodyParams(
        paymentMethodId: String,
        isAdvancePayment: Boolean
    ): List<PaymentMethodBodyParams> =
        listOf(
            PaymentMethodBodyParams().apply {
                asPayment = isAdvancePayment
                id = paymentMethodId
            }
        )

    /**
     * Get the Payment Method Body Params for booking a trip with GQL response
     */
    private fun getGQLPaymentMethodBodyParams(
        paymentMethodId: String,
        isAdvancePayment: Boolean = true
    ): List<CommerceOrderPaymentMethodInput> = listOf(
        CommerceOrderPaymentMethodInput(
            asPayment = isAdvancePayment.toOptional(),
            id = paymentMethodId
        )
    )

    /**
     * Get the Payment Method Body Params for modifying a trip with GQL response.
     * If the payment is not saved to profile do not send in payment information. Domains will
     * use the payment on file if no payment methods are provided.
     */
    private fun getModifyGQLPaymentMethodBodyParams(
        paymentMethodId: String,
        isAdvancePayment: Boolean = true
    ): List<CommerceOrderPaymentMethodInput>? =
        if (paymentMethodId != DTT_TEMPORARY_PAYMENT_METHOD_ID) {
            listOf(
                CommerceOrderPaymentMethodInput(
                    asPayment = isAdvancePayment.toOptional(),
                    id = paymentMethodId
                )
            )
        } else {
            null
        }
}
