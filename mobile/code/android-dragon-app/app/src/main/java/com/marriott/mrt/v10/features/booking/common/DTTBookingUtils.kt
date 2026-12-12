package com.marriott.mrt.v10.features.booking.common

import com.marriott.mrt.BuildConfig
import com.marriott.mrt.MainApplication
import com.marriott.mrt.bonvoy_api.network.LoadingState
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys.CORRELATION_ID
import com.marriott.mrt.core.network.interceptors.InterceptorUtils.HeaderKeys.X_PROPERTY_CODE
import com.marriott.mrt.v10.core.persistence.models.BaseModel
import com.marriott.mrt.v10.core.persistence.models.booking.BookingModel
import com.marriott.mrt.v10.core.persistence.models.feature_flag.FeatureFlagEntry
import com.marriott.mrt.v10.core.repositories.MRTModelState
import com.marriott.mrt.v10.core.repositories.cachePolicyFiveMinutes
import com.marriott.mrt.v10.core.repositories.config.ConfigRepository
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import com.marriott.mrt.v10.core.repositories.feature_flag.FeatureFlagRepository
import com.marriott.mrt.v10.core.repositories.properties.PropertyRepository
import com.marriott.mrt.v10.core.util.DTTUtils
import com.marriott.mrt.v10.core.util.filterTerminalValues
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Utility class for Booking DTT logic.
 */
@SuppressWarnings("UnusedPrivateProperty")
@Singleton
class DTTBookingUtils @Inject constructor(
    private val featureFlagRepository: FeatureFlagRepository,
    private val configRepository: ConfigRepository,
    private val debugRepository: DebugRepository,
    private val propertyRepository: PropertyRepository
) {

    companion object {
        /**
         * These are UXL headers that are needed currently and should be reevaluated once
         * all properties are on the new ACRS system. TODO Remove with APP-38529
         */
        private const val UXL_MGP_HEADER = "uxl-mgp"
    }

    /**
     * @param uxlMgp when `true` overwrites [DTTUtils.UXL_MIGRATION_STATUS_HEADER_KEY] and forces isDTT to be `true`
     */
    suspend fun generateDTTHeaders(
        uxlMgp: Boolean = true,
        operationName: String
    ): Map<String, String> = mutableMapOf<String, String>().apply {
        val bookingModel = MainApplication.instance.bookingRepository.booking().first()
        val roomRate = bookingModel.roomRate
        bookingModel.propertyCode?.let { propertyCode ->
            this[X_PROPERTY_CODE] = propertyCode
        }
        roomRate.correlationId?.let { id ->
            this[CORRELATION_ID] =
                "${DTTUtils.convertOperationNameToCorrelationIdPrefix(operationName)}~X~$id"
        }

        putAll(DTTUtils.getDTTHeaders(uxlMigrationStatus = roomRate.uxlMigrationStatusHeader))

        if (debugRepository.shouldIncludeUXLMGPHeaderForDTT() && !BuildConfig.IS_PROD) {
            // Only add uxl-mgp header if it's enabled in the debug menu
            put(UXL_MGP_HEADER, uxlMgp.toString())
        }
    }

    /**
     * Gets the map containing HTTP headers to be included in the LAR request. If UXL-MGP is enabled
     * in the debug menu then we include it on the header
     *
     * @param uxlMgpHeaderValue string value `"true"` or `"false"`
     * @return the header map
     */
    fun getLowestAvailableRateHeaders(
        uxlMgpHeaderValue: String,
    ): Map<String, String> = mutableMapOf<String, String>().apply {
        putAll(DTTUtils.getDTTHeaders())

        if (debugRepository.shouldIncludeUXLMGPHeaderForDTT() && !BuildConfig.IS_PROD) {
            put(UXL_MGP_HEADER, uxlMgpHeaderValue)
        }
    }

    /**
     * TODO Remove with APP-38529
     * This is anti-pattern we are doing this because for DTT we need to store
     * uxl migration status header to pass to subsequent calls.
     *
     * @param uxlMigrationStatusHeader used to send information to DTT they will use to determine
     *                                 what backend system to use
     */
    suspend fun storeUXLMigrationStatusHeader(uxlMigrationStatusHeader: String?) {
        MainApplication.instance.bookingRepository.updateRoomRate {
            copy(
                uxlMigrationStatusHeader = uxlMigrationStatusHeader
            )
        }
    }

    /**
     * TODO reevaluate with Remove with APP-38529
     * This is anti-pattern we are doing this because for DTT we need to store
     * the correlation id so that it will be the same for all booking call from RLM
     * to order. This will be reset for each new RLM call.
     *
     * @param correlationId used for RLM to Order to help UXL in the debugging process
     */
    suspend fun storeCorrelationId(correlationId: String?) {
        MainApplication.instance.bookingRepository.updateRoomRate {
            copy(
                correlationId = correlationId
            )
        }
    }

    /**
     * Determines if DTT UXL is enabled for the booking based on whether it is SRB vs. MRB
     * or a Modify flow. The propertyId must also be listed in the remote config DTT.json.
     */
    suspend fun isDTTEnabled(
        booking: BookingModel
    ): Boolean = booking.propertyCode?.let { propertyId ->
        isDTTEligible(
            propertyId = propertyId,
            isModifyFlow = booking.reservation.isExistingReservation()
        )
    }.getOrFalse()

    /**
     * Determines if DTT UXL is enabled for the given [propertyId] by checking if it is
     * in the Config list of DTT properties AND if the corresponding [featureFlag] is enabled.
     * If rollout feature flag is on then DTT is enabled even if property is not in the JSON
     * TODO: APP-48795: CRS check and FF check
     */
    suspend fun isDTTEnabled(
        propertyId: String,
        featureFlag: FeatureFlagEntry
    ): Boolean = featureFlagRepository.isFlagEnabled(
        FeatureFlagEntry.MRT_DTT_BOOKING_ROLLOUT_FEATURE
    ) || (
        featureFlagRepository.isFlagEnabled(featureFlag) &&
            propertyInDTTJson(
                propertyId
            ) //If in DTT Properties List or all boolean set to true
        )

    /**
     * Determines if DTT UXL is enabled for the given [propertyId] by checking if it is
     * in the dtt.json file OR if the user is in the ramp up group AND if the corresponding
     * [featureFlag] is enabled.
     *
     * In order to allow for additional ramp up, we check if te value of the ramp up feature flag,
     * [FeatureFlagEntry.MRT_DTT_FLEX_DATE_ROLL_OUT_FEATURE], is enabled. This flag will
     * be percentage based in target to incrementally ramp up usage beyond the calls for properties
     * in the dtt.json. The given [featureFlag] must also be enabled in order to go to DTT.
     */
    suspend fun isDTTEnabledForFlexDatesWithRampUp(
        propertyId: String,
        featureFlag: FeatureFlagEntry
    ): Boolean = featureFlagRepository.isFlagEnabled(featureFlag) && (
        propertyInDTTJson(propertyId) ||
            featureFlagRepository.isFlagEnabled(
                FeatureFlagEntry.MRT_DTT_FLEX_DATE_ROLL_OUT_FEATURE
            )
        )

    /**
     * Utility class for DTT eligibility check
     * Checks to see if the see if the flags are set and makes sure that there are available NRPs
     *
     * @param propertyId must be in the DTT properties JSON in order to hit DTT UXL
     * @param numRooms Number of rooms ( must be 1 for NRPs for now )
     * @param isModifyFlow `true` if modifying reservation otherwise `false`
     * @return `true` if NRP conditions are met and DTT conditions are met
     */
    suspend fun isNRPEligible(
        propertyId: String,
        numRooms: Int,
        isModifyFlow: Boolean,
        isGroupFlow: Boolean
    ): Boolean {
        val dttNonRoomProduct = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.ROOM_RATE_NON_ROOM_PRODUCTS
        )

        val dttGroupSuppressNRP = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_DTT_GROUPS_RESLINK_SUPPRESS_NRP
        ) && isGroupFlow

        return dttNonRoomProduct && !dttGroupSuppressNRP && numRooms == 1 &&
            isDTTEligible(propertyId, isModifyFlow)
    }

    /**
     * @return TRUE when we should go directly to Payment Domain Services (PDS)
     *         FALSE when we should continue with the existing /v3/payment-methods calls
     *
     * @param propertyId must be in the DTT properties JSON in order to hit DTT UXL
     * @param uxlMigrationStatusHeader decoded, the value of [DTTUtils.getDTTMigrationStatus] must be `true`
     */
    suspend fun isDTTPaymentMethodsService(
        propertyId: String,
        uxlMigrationStatusHeader: String?
    ): Boolean {
        val dttProperties: List<String> = configRepository.config().first().dttProperties
        return featureFlagRepository.isFlagEnabled(FeatureFlagEntry.MRT_DTT_BOOKING_FEATURE) &&
            dttProperties.contains(propertyId.uppercase()) &&
            uxlMigrationStatusHeader?.let { DTTUtils.getDTTMigrationStatus(it) }.getOrFalse()
    }

    /**
     * `true` if property Id is in the list of properties in DTT Json or if All is set to `true`.
     * All will be set to `true` only when every property is migrated to DTT.
     */
    suspend fun propertyInDTTJson(propertyId: String) =
        configRepository.config().first().let { config ->
            config.allPropertiesUseDTT ||
                config.dttProperties.contains(propertyId.uppercase())
        }

    /**
     * Utility class for DTT FF eligibility check, considering MRB and Modify and
     * whether or not the propertyId is contained in the DTT.json.
     *
     * (A) Checks against the DTT Booking FF to see if the "killswitch" is on
     * (B) Checks if property is in the dtt.json
     * (C) Only if CRS check FF is ON, checks against backend whether property [isDtt]
     * (D) DTT Booking Rollout FF is enabled (based on remote Target value and used for incremental % traffic rollout)
     *
     * @param propertyId must be in the DTT properties JSON in order to hit DTT UXL
     * @param isModifyFlow `true` if modifying reservation otherwise `false`
     * @return `true` if app should use DTT UXL otherwise `false` if should use existing BAU (eAPI or UXL) calls
     */
    private suspend fun isDTTEligible(
        propertyId: String,
        isModifyFlow: Boolean
    ): Boolean {
        val bookingEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_DTT_BOOKING_FEATURE
        )
        val modifyEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_DTT_MODIFY_BOOKING_FEATURE
        )
        val bookingRolloutEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_DTT_BOOKING_ROLLOUT_FEATURE
        )
        val crsLookupEnabled = featureFlagRepository.isFlagEnabled(
            FeatureFlagEntry.MRT_DTT_PROPERTY_RESERVATION_SYSTEM_LOOKUP
        )

        val isFeatureEnabled =
            bookingEnabled && (!isModifyFlow || modifyEnabled) // If Modify Flow then Modify FF needs to be on
        return when {
            !isFeatureEnabled -> false // could use DTT Booking FF as a killswitch
            propertyInDTTJson(propertyId) -> true // any properties in dtt.json go to DTT UXL
            crsLookupEnabled && isDttDomainsEnabled(propertyId) -> true // isDtt: true -> DTT UXL
            else -> bookingRolloutEnabled // % rollout for remaining traffic
        }
    }

    /**
     * Checks which reservation system (Marsha / ERS / ACRS) against the backend endpoint
     * that identifies which one this property belongs to.
     * Assumes that if the response has *isDtt: true* for this property, then we must
     * go through DTT UXL to the DTT Domains (instead of eAPI).
     *
     * TODO: Error handling in APP-46939
     */
    private suspend fun isDttDomainsEnabled(propertyId: String): Boolean =
        propertyRepository.getPropertyReservationSystem(propertyId)
            .observeDttProperty().filterTerminalValues().first().successValue()
            ?.isDTT.getOrFalse()
}

/**
 * Generic Policies for DTT Property data that may need a more frequent refresh than
 * typical Property data.
 */
private val expirePolicy = cachePolicyFiveMinutes
private val refreshPolicy = cachePolicyFiveMinutes

/**
 * This observer should used when we need to fetch the information about only one property
 */
fun <T : BaseModel> MRTModelState<T>.observeDttProperty(): Flow<LoadingState<T>> = observe(
    expirePolicy,
    refreshPolicy
)
