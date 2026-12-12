package com.marriott.mrt.v10.core.repositories.booking.cancel

import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.bonvoy_api.network.mapToLoadingState
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.util.AuthManager
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.CancelOrderCost
import com.marriott.mrt.v10.core.persistence.models.booking.cancel.DTTCancelTripParams
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.order.BookTripsBuilder
import com.marriott.mrt.v10.core.repositories.trips.builders_legacy.LegacyCancelTripBuilder
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Deferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository that provides accessors for cancel reservations.
 */
@Singleton
class CancelRepository @Inject constructor(
    private val cancelTripBuilder: CancelTripBuilder,
    private val legacyCancelTripBuilder: LegacyCancelTripBuilder,
    private val authManager: AuthManager,
    private val dttBookingUtils: DTTBookingUtils,
    private val bookTripsBuilder: BookTripsBuilder,
) {

    /**
     * This function is used to fetch cancellation fee while cancellation of Trip.
     *
     * NOTE: For MRB Redemption - After we cancel the first room we call [getRoomReservationItemIDs]
     * to get the itemIds for the other rooms and call cancel trip for each room.
     *
     * @return - Pair(cost, hasError)
     */
    suspend fun cancelTripRequest(
        params: DTTCancelTripParams
    ): Pair<CancelOrderCost?, Boolean> = withContext(Dispatchers.IO) {
        /**
         * If DTT Cancel is Enabled Cancel All Rooms Except First as that was done when checking
         * if there is a cancel fee.
         */
        val isDTTCancelEnabled = dttBookingUtils.isDTTEnabled(
            params.propertyId,
            FeatureFlagEntry.MRT_DTT_CANCEL_RESERVATION_FEATURE
        )
        val migratedConfirmationNumber =
            params.migratedTripIdByTripId[params.confirmationNumber]?.orNull()
        when (
            val loadingState = executeCancelTrip(
                params = params,
                confirmationNumber = migratedConfirmationNumber ?: params.confirmationNumber,
                itemId = params.itemId,
                isDTTCancelEnabled = isDTTCancelEnabled
            )
        ) {
            is LoadingState.Success -> {
                val cost = loadingState.value()
                if (cost?.hasFee() == true) {
                    Pair(cost, false)
                } else {
                    // only cancel each room separately if this is a multi-room
                    if (params.isMultiRoomBooking) {
                        val hasErrors = cancelMultipleRooms(
                            params = params,
                            isDTTCancelEnabled = isDTTCancelEnabled,
                            coroutineScope = this
                        )
                        Pair(null, hasErrors)
                    } else {
                        Pair(null, false)
                    }
                }
            }

            else -> {
                // error send as true
                Pair(null, true)
            }
        }
    }

    /**
     * This function is used to perform cancellation of a Trip after the user has confirmed a
     * cancellation fee
     */
    suspend fun confirmCancelTripRequest(
        params: DTTCancelTripParams
    ): LoadingState<Unit> = withContext(Dispatchers.IO) {
        /**
         * If DTT Cancel is Enabled Cancel All Rooms Except First as that was done when checking
         * if there is a cancel fee.
         */
        val isDTTCancelEnabled = dttBookingUtils.isDTTEnabled(
            params.propertyId,
            FeatureFlagEntry.MRT_DTT_CANCEL_RESERVATION_FEATURE
        )

        val migratedConfirmationNumber =
            params.migratedTripIdByTripId[params.confirmationNumber]?.orNull()
        when (
            executeConfirmCancelTrip(
                params = params,
                confirmationNumber = migratedConfirmationNumber ?: params.confirmationNumber,
                itemId = params.itemId,
                isDTTCancelEnabled = isDTTCancelEnabled
            )
        ) {
            is LoadingState.Success -> {
                if (params.isMultiRoomBooking && params.isRedemption) {
                    confirmCancelMultipleRooms(
                        params = params,
                        coroutineScope = this,
                        isDTTCancelEnabled = isDTTCancelEnabled
                    )
                } else {
                    // not multi room redemption only one cancellation needed
                    LoadingState.Success(Unit)
                }
            }

            else -> {
                LoadingState.Error(Unit)
            }
        }
    }

    /**
     * Checks the following conditions and uses the appropriate UXL call to start a trip cancellation
     * - DTT Cancel Flag (DTT if On, Marsha if Off)
     * - MRB Redemption (CancelOrderLineItem if On, CancelOrder if Off)
     * - IsSignedIn
     *
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param itemId - Encoded confirmation number.
     */
    private suspend fun executeCancelTrip(
        params: DTTCancelTripParams,
        confirmationNumber: String,
        itemId: String,
        isDTTCancelEnabled: Boolean
    ): LoadingState<CancelOrderCost?> = if (isDTTCancelEnabled) {
        cancelTripBuilder.submitCancelOrderLineItemRequest(
            confirmationNumber = confirmationNumber,
            params = params
        ).mapToLoadingState()
    } else {
        val isSignedIn = authManager.customerIdOrEmpty.isNotEmpty()

        if (isSignedIn) {
            legacyCancelTripBuilder.submitCancelTripRequest(
                confirmationNumber = confirmationNumber,
                itemId = itemId,
                emailAddress = params.emailAddress,
                isRedemption = params.isRedemption
            ).mapToLoadingState()
        } else {
            legacyCancelTripBuilder.submitCancelTripRequestForSignedOutState(
                firstName = params.firstName,
                lastName = params.lastName,
                checkInDate = params.checkInDate,
                confirmationNumber = confirmationNumber,
                itemId = itemId,
                emailAddress = params.emailAddress,
                isRedemption = params.isRedemption
            ).mapToLoadingState()
        }
    }

    /**
     * Checks the following conditions and uses the appropriate UXL call to confirm a trip cancellation
     * after the user has confirmed their cancellation fee
     * - DTT Cancel Flag (DTT if On, Marsha if Off)
     * - MRB Redemption (ConfirmCancelOrderLineItem if On, ConfirmCancelOrder if Off)
     * - IsSignedIn
     *
     * @param confirmationNumber - confirmation number received from marsha when reservation was successful.
     * @param itemId - Encoded confirmation number.
     */
    private suspend fun executeConfirmCancelTrip(
        params: DTTCancelTripParams,
        confirmationNumber: String,
        itemId: String,
        isDTTCancelEnabled: Boolean
    ): LoadingState<Unit> = if (isDTTCancelEnabled) {
        cancelTripBuilder.submitConfirmCancelOrderLineItemRequest(
            confirmationNumber = confirmationNumber,
            params = params
        ).mapToLoadingState()
    } else {
        val isSignedIn = authManager.customerIdOrEmpty.isNotEmpty()

        if (isSignedIn) {
            legacyCancelTripBuilder.submitCancelConfirmationTripRequest(
                confirmationNumber = confirmationNumber,
                itemId = itemId,
                emailAddress = params.emailAddress,
                isRedemption = params.isRedemption
            ).mapToLoadingState()
        } else {
            legacyCancelTripBuilder.submitCancelConfirmationTripRequestForSignedOutState(
                firstName = params.firstName,
                lastName = params.lastName,
                checkInDate = params.checkInDate,
                confirmationNumber = confirmationNumber,
                itemId = itemId,
                emailAddress = params.emailAddress,
                isRedemption = params.isRedemption
            ).mapToLoadingState()
        }
    }

    /**
     * This function is used to cancel multiple rooms in a multi-room booking.
     * If DTT is off, use itemIds, if DTT is on, use tripIds
     *
     * Cancel only if
     * 1. DTT is ON for the PropertyId
     * 2. EAPI MRB Redemption with FF ON
     *
     * @return true if at least one of the calls returned an error, false otherwise
     */
    private suspend fun cancelMultipleRooms(
        params: DTTCancelTripParams,
        isDTTCancelEnabled: Boolean,
        coroutineScope: CoroutineScope
    ): Boolean {
        val roomIds = if (isDTTCancelEnabled) {
            params.tripIds.filter { it != params.confirmationNumber }
        } else {
            getRoomReservationItemIDs(
                params.confirmationNumber,
                params.itemId
            )?.filter { it != params.itemId } // remove parent Id usually the first one
        }

        return if (!roomIds.isNullOrEmpty()) {
            /**
             * If EAPI only make extra cancellation calls if MRB redemption.
             */
            val isEAPICancel = params.isRedemption

            var jobs: List<Deferred<LoadingState<CancelOrderCost?>>> = emptyList()
            /**
             * Only Cancel Individual Rooms if
             * 1. DTT is ON for the PropertyId
             * 2. EAPI MRB Redemption
             */
            when {
                isDTTCancelEnabled -> {
                    jobs = roomIds.map { roomConfirmationId ->
                        val migratedConfirmationNumber =
                            params.migratedTripIdByTripId[roomConfirmationId]?.orNull()
                        coroutineScope.async {
                            executeCancelTrip(
                                confirmationNumber = migratedConfirmationNumber
                                    ?: roomConfirmationId,
                                itemId = params.itemId,
                                params = params,
                                isDTTCancelEnabled = isDTTCancelEnabled
                            )
                        }
                    }
                }

                isEAPICancel -> {
                    jobs = roomIds.map { roomItemId ->
                        coroutineScope.async {
                            executeCancelTrip(
                                confirmationNumber = params.confirmationNumber,
                                itemId = roomItemId,
                                params = params,
                                isDTTCancelEnabled = isDTTCancelEnabled
                            )
                        }
                    }
                }
            }

            jobs.awaitAll().any { it.isError }
        } else {
            false
        }
    }

    /**
     * This function is used to confirm the cancellation of multiple rooms in a multi-room redemption booking
     * after the user has accepted the cancellation fee.
     * If DTT is off, use itemIds, if DTT is on, use tripIds
     *
     * @return an Error loading state if any of the calls failed, Success loading state otherwise
     */
    private suspend fun confirmCancelMultipleRooms(
        params: DTTCancelTripParams,
        coroutineScope: CoroutineScope,
        isDTTCancelEnabled: Boolean
    ): LoadingState<Unit> {
        val roomIds = if (isDTTCancelEnabled) {
            params.tripIds.filter { it != params.confirmationNumber }
        } else {
            getRoomReservationItemIDs(
                params.confirmationNumber,
                params.itemId
            )?.filter { it != params.itemId } // remove parent Id usually the first one
        }

        return if (!roomIds.isNullOrEmpty()) {
            val jobs = if (isDTTCancelEnabled) {
                roomIds.map { roomConfirmationId ->
                    coroutineScope.async {
                        executeConfirmCancelTrip(
                            params = params,
                            confirmationNumber = roomConfirmationId,
                            itemId = params.itemId,
                            isDTTCancelEnabled = isDTTCancelEnabled
                        )
                    }
                }
            } else {
                roomIds.map { roomItemId ->
                    coroutineScope.async {
                        executeConfirmCancelTrip(
                            params = params,
                            confirmationNumber = params.confirmationNumber,
                            itemId = roomItemId,
                            isDTTCancelEnabled = isDTTCancelEnabled
                        )
                    }
                }
            }

            val anyFailures = jobs.awaitAll().any { it.isError }

            if (anyFailures) {
                LoadingState.Error(Unit)
            } else {
                LoadingState.Success(Unit)
            }
        } else {
            // no child items so stop
            LoadingState.Success(Unit)
        }
    }

    /**
     * Get room reservation item ids is part of Multi Redemption room solution
     * https://marriottcloud.atlassian.net/browse/APP-26395
     *
     * If reservation is a multi room booking will retrieve all the itemIDs from each
     * room so that we can later cancel each room separately using the cancel mutation.
     *
     * @return list of itemIDs or null if conditions are not met
     */
    @Deprecated("Remove when DTT Order migration is complete and eAPI is retired APP-41395")
    private suspend fun getRoomReservationItemIDs(
        confirmationNumber: String,
        itemId: String
    ): List<String>? = bookTripsBuilder.getItemIdsForMultiRoomRedemption(
        tripID = confirmationNumber,
        itemID = itemId
    )
}
