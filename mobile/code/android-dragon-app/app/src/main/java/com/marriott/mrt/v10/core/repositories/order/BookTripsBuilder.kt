package com.marriott.mrt.v10.core.repositories.order

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.bonvoy_api.network.RetrofitEndpoint
import com.marriott.mrt.core.extensions.getOrDefault
import com.marriott.mrt.core.network.services.trips.TripsService
import com.marriott.mrt.core.network.services.trips.request.AgentBodyParams
import com.marriott.mrt.core.network.services.trips.request.CertificateBodyParams
import com.marriott.mrt.core.network.services.trips.request.PaymentMethodBodyParams
import com.marriott.mrt.core.network.services.trips.request.PostTripsBookRequest
import com.marriott.mrt.core.network.services.trips.request.PostV2TripsBookRequestBodyParams
import com.marriott.mrt.core.network.services.trips.response.PostTripBookResponse
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.features.book_stay.reservation.add_card.model.CodeType
import com.marriott.mrt.v10.core.dependency_injection.NetworkEndpointModule
import com.marriott.mrt.v10.core.networking.executeModelProviderRequest
import com.marriott.mrt.v10.core.networking.fetchRequest
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.booking.ReservationConfirmationModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.user.UserRepository
import com.marriott.mrt.v10.core.util.NetworkExtensions.asApiErrorWithField
import com.marriott.mrt.v10.features.booking.common.ReservationUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Named

/**
 * Builder to book the trip on the final step of the booking flow
 */
@Deprecated("Remove when DTT Order migration is complete and eAPI is retired APP-41395")
class BookTripsBuilder @Inject constructor(
    @Named(NetworkEndpointModule.DSAP_ENDPOINT) private val dsapEndpoint: RetrofitEndpoint,
    private val featureFlagRepository: FeatureFlagRepository,
    private val reservationUtils: ReservationUtils,
    private val authManager: AuthManager,
    private val userRepository: UserRepository
        ) {

    companion object {
        const val ERROR_FIELD_INVALID_CART_ID = "invalid.cart.id"
        const val ERROR_FIELD_INVALID_GUEST_ID = "invalid.guest.id"

        private const val IATA_CODE = "iata"
        const val ITEM_ID_DELIMITER = "."
    }

    /**
     * Method to post booking trip
     */
    @Deprecated("Remove when DTT Order migration is complete")
    suspend fun build(
        cartId: String,
        booking: BookingModel,
        paymentMethod: List<PaymentMethodBodyParams>,
        iataNumber: String?,
        gmtOffset: String?
    ): Either<ReservationConfirmationModel, ApiError> {
        val bookTripResponse = postBookTrip(
                cartId,
                paymentMethod,
                iataNumber,
                booking,
                gmtOffset
        )

        if (!bookTripResponse.isHttpStatusCodeSuccess) {
            val messages = bookTripResponse.failureMessages
            val code = when {
                messages.any { it.field == ERROR_FIELD_INVALID_CART_ID } -> ERROR_FIELD_INVALID_CART_ID
                messages.any { it.field == ERROR_FIELD_INVALID_GUEST_ID } -> ERROR_FIELD_INVALID_GUEST_ID
                else -> null
            }
            return Either.Failure(
                    bookTripResponse.asApiErrorWithField(
                            fallback = bookTripResponse.userFailureMessage
                                    ?: bookTripResponse.appErrorMessage,
                            code = code
                    )
            )
        }

        val itemIds = forceDeductPoints(booking, bookTripResponse) ?: listOf(bookTripResponse.getItemId().getOrDefault("1"))
        return Either.Success(
            ReservationConfirmationModel(
                orderId = null, //This is only used on DTT so null in eAPI
                orderRevisionNumber = null, //This is only used on DTT so null in eAPI
                _roomReservationMetadata = reservationUtils.makeRoomReservationMetadata(
                    confirmationNumber = bookTripResponse.id,
                    //This is used only for migrated reservations from MARSHA to ACRS eAPI will never have this data
                    migratedTripIdByTripId = emptyMap(),
                    itemIds = itemIds,
                    reservationRevisionNumber = 1 // never used in eAPI
                )
            )
        )
    }

    /**
     * Method used to call forceDeductPoints for each room individually for a
     * multi room redemption booking
     *
     * @param tripId - conformation number
     * @param itemIds - unique ids for each room booked
     */
    suspend fun deductPointsForEachRoom(tripId: String, itemIds: List<String>) = withContext(
        Dispatchers.IO
    ) {
        val reunify = if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.REUNIFY_FLAG)) {
            false
        } else {
            null
        }

        itemIds.map { id ->
            async {
                executeModelProviderRequest {
                    dsapEndpoint.service<TripsService>().forceDeductPoints(
                        tripId,
                        id,
                        PostV2TripsBookRequestBodyParams(
                            confirm = true,
                            deductPoints = true,
                            reunify = reunify
                        )
                    )
                }
            }
        }.awaitAll()
    }

    @Deprecated("Remove when DTT Order migration is complete")
    private suspend fun postBookTrip(
        cartId: String,
        paymentMethod: List<PaymentMethodBodyParams>,
        iataNumber: String?,
        booking: BookingModel,
        gmtOffset: String?
    ): PostTripBookResponse {
        val numberOfGuests = booking.search.numberOfGuests.getOrDefault()
        val inAuthTransactionId = booking.reservation.inAuthTransactionId.orEmpty()
        val accertifyTransactionId = booking.reservation.accertifyTransactionId.orEmpty()
        val gmtPropertyOffset = gmtOffset.orEmpty()

        val isDeductPoints = booking.isBookingWithPoints()
        val guestId = booking.reservation.guestsId
        val certificatesToApply = booking.reservation.appliedCertificates

        return fetchRequest(
            PostTripsBookRequest.Builder(null)
                .setCartId(cartId)
                .setNumberOfGuests(numberOfGuests)
                .setPaymentMethod(paymentMethod)
                .setTermsAndCondition(true)
                .setInAuthTransactionId(inAuthTransactionId)
                .setAccertifyTransactionId(accertifyTransactionId)
                .setPropertyGmtOffset(gmtPropertyOffset)
                .setNotification(
                    reservationUtils.getEmailNotificationPreference(
                        isRedemption = isDeductPoints,
                        featureFlagRepository = featureFlagRepository
                    ),
                    reservationUtils.getEmailAddress(
                        booking = booking,
                        authManager = authManager,
                        userRepository = userRepository
                    )
                )
                .apply {
                    if (isDeductPoints) {
                        setDeductPoints(isDeductPoints)
                    }

                    if (!guestId.isNullOrEmpty()) {
                        setGuestId(guestId)
                    }

                    if (!iataNumber.isNullOrEmpty()) {
                        setAgent(
                            AgentBodyParams().apply {
                                id = iataNumber
                                codeType = CodeType(IATA_CODE)
                            }
                        )
                    }

                    if (certificatesToApply.isNotEmpty()) {
                        setCertificates(
                            listOf(
                                CertificateBodyParams().apply {
                                    cartItem = 1
                                    certificateIds = certificatesToApply.map { it.certificateNumber }
                                }
                            )
                        )
                    }
                }
                .build()
        )
    }

    /**
     * Force deducts points from account for multi-room points reservations using POST v2/trips API
     * FSD-64126: Multi-Room Points Booking
     *
     * Changing the calling pattern due to customers not having the right amount of rooms reserved. For more info,
     * https://marriottcloud.atlassian.net/browse/APP-23664 only if [FeatureFlagEntry.MULTI_ROOM_REDEMPTION]
     * is on.
     *
     * @return list of unique room ids to be used on [deductPointsForEachRoom] for Multi-Room Points Booking.
     */
    private suspend fun forceDeductPoints(
        booking: BookingModel,
        bookTripResponse: PostTripBookResponse
    ): List<String>? {
        if (booking.isBookingWithPoints() && booking.search.isMultiRoom()) {
            // ignore any failures of this API call and proceed to
            // Reservation Confirmation as long as the bookTripResponse was successful
            if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MULTI_ROOM_REDEMPTION)) {
                val tripID = bookTripResponse.id
                val itemID = bookTripResponse.getItemId().orEmpty()

                return getItemIdsForMultiRoomRedemption(tripID, itemID)
            } else {
                // leave current implementation if FF is off
                executeModelProviderRequest {
                    dsapEndpoint.service<TripsService>().forceDeductPoints(
                        bookTripResponse.id,
                        bookTripResponse.getItemId().orEmpty(),
                        PostV2TripsBookRequestBodyParams(
                            confirm = true,
                            deductPoints = true
                        )
                    )
                }
            }
        }
        return null
    }

    /**
     * Implement new calling pattern to resolve multi redemption booking bug. Will pass "reunify" as false
     * to the forceDeductPoints API when [FeatureFlagEntry.REUNIFY_FLAG] is true. Then, make
     * subsequent calls for each child room id on [deductPointsForEachRoom]
     *
     * This function will return a list of the itemIDs for each room booked in the reservation.
     *
     * For more info, https://marriottcloud.atlassian.net/browse/APP-24183
     *
     * @param tripId - confirmation number
     * @param itemId - parent room item id
     */
    suspend fun getItemIdsForMultiRoomRedemption(
            tripID: String,
            itemID: String
    ): List<String>? {
        val reunify = if (featureFlagRepository.isFlagEnabled(FeatureFlagEntry.REUNIFY_FLAG)) {
            false
        } else {
            null
        }

        when (
            val response = executeModelProviderRequest {
                dsapEndpoint.service<TripsService>().forceDeductPoints(
                    tripID,
                    itemID,
                    PostV2TripsBookRequestBodyParams(
                        confirm = false,
                        deductPoints = false,
                        reunify = reunify
                    )
                )
            }
        ) {
            is Either.Success -> {
                return response.value.items.map { it.id.substringAfter(ITEM_ID_DELIMITER) }
            }

            is Either.Failure -> {
                return null
            }
        }
    }

    /**
     * Used to parse the item ID from the POST v3/trips booking response.
     */
    private fun PostTripBookResponse.getItemId(): String? = items.firstOrNull()?.id?.substringAfter(
            ITEM_ID_DELIMITER
    )
}
