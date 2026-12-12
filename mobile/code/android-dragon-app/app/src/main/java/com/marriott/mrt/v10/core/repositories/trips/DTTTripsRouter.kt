package com.marriott.mrt.v10.core.repositories.trips

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.bonvoy_api.network.Either
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.getOrTrue
import com.marriott.mrt.v10.core.persistence.daos.trips.TripsDao
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_A
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_B
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FLAG_RECIPE_C
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.persistence.models.trips.TripStatus
import com.marriott.mrt.v10.core.persistence.models.trips.getTripById
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.features.booking.common.DTTBookingUtils
import javax.inject.Inject
import javax.inject.Singleton

/**
 *
 */
@Singleton
class DTTTripsRouter @Inject constructor(
    private val featureFlagRepository: FeatureFlagRepository,
    private val dttBookingUtils: DTTBookingUtils,
    private val tripsDao: TripsDao
) {

    /**
     * Determines if the given Trip Id is enabled for DTT.
     *
     * [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED]
     * Recipe A (BAU) - False
     * Recipe B (Mixed) - True if reservation's property is in DTT.json.
     * Default is true if active trip is not found to provide maximum compatibility with
     * unknown trip that could be ACRS or MARSHA.
     */
    suspend fun isReservationDttEnabled(
        tripId: String
    ): Boolean = featureFlagRepository.isABFlagEnabled(
        FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
        mapOf(
            FLAG_RECIPE_A to { false },
            FLAG_RECIPE_B to { isReservationPropertyDTTEnabled(tripId) },
            FLAG_RECIPE_C to { true }
        )
    ).getOrTrue()

    /**
     * Determines if the given Property Code is enabled for DTT.
     *
     * [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED]
     * Recipe A (BAU) - False
     * Recipe B (Mixed) - True if the property code is in DTT.json.
     * Default is false, but should never happen.
     */
    suspend fun isPropertyDttEnabled(
        propertyCode: String
    ): Boolean = featureFlagRepository.isABFlagEnabled(
        FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
        mapOf(
            FLAG_RECIPE_A to { false },
            FLAG_RECIPE_B to { dttBookingUtils.propertyInDTTJson(propertyCode) },
            FLAG_RECIPE_C to { true }
        )
    ).getOrFalse()

    /**
     * Dynamically executes the DTT or BAU call depending on the following conditions.
     *
     * [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED]
     * Recipe A (BAU) - Invoke BAU lambda
     * Recipe B (Mixed) - Invoke DTT lambda if the provided migration status signifies an
     * ACRS property reservation or the property code associated to the confirmation number is
     * in the DTT.json file. The [uxlMigrationStatus] is checked first to prevent unnecessary calls
     * to the local DB. Otherwise, invoke BAU
     * Recipe C (DTT) - Invoke DTT lambda
     *
     * @param dttCall - The lambda that invokes the DTT API call
     * @param bauCall - The lambda that invokes the BAU API call
     * @param confirmationNumber - the confirmation number associated with the API call
     * @param uxlMigrationStatus - the migration status associated with the API call.
     */
    suspend fun <T> routeBuilder(
        dttCall: suspend () -> Either<T, ApiError>,
        bauCall: suspend () -> Either<T, ApiError>,
        confirmationNumber: String,
        uxlMigrationStatus: String? = null
    ): Either<T, ApiError> = internalRouteBuilder(
        dttCall = dttCall,
        bauCall = bauCall,
        propertyCode = null,
        confirmationNumber = confirmationNumber,
        uxlMigrationStatus = uxlMigrationStatus
    )

    /**
     * Dynamically executes the DTT or BAU call depending on the following conditions.
     *
     * [FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED]
     * Recipe A (BAU) - Invoke BAU lambda
     * Recipe B (Mixed) - Invoke DTT lambda if the property code associated to the confirmation number is
     * in the DTT.json file. Otherwise, invoke BAU.
     * Recipe C (DTT) - Invoke DTT lambda
     *
     * @param dttCall - The lambda that invokes the DTT API call
     * @param bauCall - The lambda that invokes the BAU API call
     * @param propertyCode - the property code associated with the API call
     */
    suspend fun <T> routeBuilder(
        dttCall: suspend () -> Either<T, ApiError>,
        bauCall: suspend () -> Either<T, ApiError>,
        propertyCode: String
    ): Either<T, ApiError> = internalRouteBuilder(
        dttCall = dttCall,
        bauCall = bauCall,
        propertyCode = propertyCode,
        confirmationNumber = null,
        uxlMigrationStatus = null
    )

    /**
     * Refer to documentation for [routeBuilder].
     * Not exposed directly to ensure the required inputs to successfully determine the
     * routing is provided.
     */
    private suspend fun <T> internalRouteBuilder(
        dttCall: suspend () -> Either<T, ApiError>,
        bauCall: suspend () -> Either<T, ApiError>,
        uxlMigrationStatus: String?,
        confirmationNumber: String?,
        propertyCode: String?
    ): Either<T, ApiError> = featureFlagRepository.isABFlagEnabled(
        FeatureFlagEntry.MRT_DTT_TRIPS_DOMAIN_ENABLED,
        mapOf(
            FLAG_RECIPE_A to { bauCall() },
            FLAG_RECIPE_B to {
                val isACRS = uxlMigrationStatus?.let { DTTUtils.isPropertyACRS(it) }
                    .getOrFalse()
                val isInDttJson = propertyCode?.let {
                    dttBookingUtils.propertyInDTTJson(it)
                } ?: run {
                    isReservationPropertyDTTEnabled(confirmationNumber)
                }
                val shouldCallViaDtt = isACRS || isInDttJson

                if (shouldCallViaDtt) {
                    dttCall()
                } else {
                    bauCall()
                }
            },
            FLAG_RECIPE_C to { dttCall() }
        )
    ) ?: Either.Failure(ApiError(message = "Unable to route API call"))

    /**
     * 1. Gets the Active Trip associated with the given TripId
     * 2. Checks if the property code is in the DTT.json file.
     * 3. Returns the result, if the trip is not found or provided the
     * default value will be True.
     */
    private suspend fun isReservationPropertyDTTEnabled(tripId: String?) = tripId?.let {
        val trip = getActiveTripFromDB(it) ?: return false
        dttBookingUtils.propertyInDTTJson(trip.propertyCode)
    }.getOrTrue()

    /**
     * Get trip for confirmation number from DB
     */
    private suspend fun getActiveTripFromDB(confirmationNumber: String) =
        tripsDao.getTrips(TripStatus.ACTIVE)?.getTripById(confirmationNumber)

}
