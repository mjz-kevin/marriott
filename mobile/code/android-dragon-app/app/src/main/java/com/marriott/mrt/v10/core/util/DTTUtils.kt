package com.marriott.mrt.v10.core.util

import com.google.gson.Gson
import com.google.gson.JsonParseException
import com.google.gson.reflect.TypeToken
import com.marriott.mrt.BuildConfig
import com.marriott.mrt.core.extensions.base64Decode
import com.marriott.mrt.core.extensions.getOrFalse
import com.marriott.mrt.core.extensions.orNull
import com.marriott.mrt.core.logging.TLogger

/**
 * Utility class for core DTT functionality.
 */
object DTTUtils {
    private const val UXL_DEBUG_HEADER_KEY = "uxl-datasource-insight"
    private const val UXL_DEBUG_HEADER_VALUE = "fullRequest,fullResponse"
    const val UXL_MIGRATION_STATUS_HEADER_KEY = "uxl-migration-status"
    const val UXL_DTT_CALLS_HEADER_KEY = "dtt-query"
    private const val UXL_IS_DTT = "isDtt"
    private const val UXL_CRS_SYSTEM = "crsSystem"
    private const val UXL_ACRS = "ACRS"
    private const val tag = "DTTUtils"
    private const val CORRELATION_ID_PREFIX_MAX_LENGTH = 25
    private const val CORRELATION_ID_PREFIX_START_LENGTH = 13
    private const val CORRELATION_ID_PREFIX_END_LENGTH = 12

    /**
     * HTTP header for UXL datasource insights useful when debugging.
     *
     * This will be empty for PROD builds.
     */
    private val dttDebugHeader = mapOf(
            UXL_DEBUG_HEADER_KEY to UXL_DEBUG_HEADER_VALUE,
    ).takeIf { !BuildConfig.IS_PROD }.orEmpty()

    /**
     * Returns the following HTTP headers common for DTT:
     *
     * 1. UXL datasource insights if NOT prod build:
     *
     *     {`"uxl-datasource-insight"`, `"fullRequest,fullResponse"`}
     *
     * 2. DTT migration status if provided:
     *
     *      {`"uxl-migration-status"`,[uxlMigrationStatus]}
     *
     * 3. dtt-query as true to distinguish DTT calls from BAU
     *
     * @param uxlMigrationStatus (optional) the property migration status
     */
    fun getDTTHeaders(
            uxlMigrationStatus: String? = null
    ) = mutableMapOf<String, String>().apply {
        // Adds migration status if provided
        uxlMigrationStatus?.let { status ->
            this[UXL_MIGRATION_STATUS_HEADER_KEY] = status
        }

        // Adds datasource insights header if NOT prod build
        this.putAll(dttDebugHeader)

        // Used to triage issues in all environments
        this[UXL_DTT_CALLS_HEADER_KEY] = true.toString()
    }

    /**
     * Returns the UXL migration status flag `isDTT` indicating whether property is migrated to DTT Domains.
     *
     * This flag is part of an encoded Map returned through the UXL HTTP header: `uxl-migration-status`.
     *
     * @param uxlMigrationStatusHeader the migration status header value returned by UXL.
     * @return `true` if property is migrated to DTT Domains, otherwise `false`.
     */
    fun getDTTMigrationStatus(uxlMigrationStatusHeader: String): Boolean {
        val decodedStringOrNull = uxlMigrationStatusHeader.base64Decode()?.orNull()
        val isDTT = decodedStringOrNull?.let { decodedString ->
            try {
                val map: Map<String, Any?> = Gson().fromJson(
                        decodedString,
                        object : TypeToken<Map<String, Any?>>() {}.type
                )
                val entry = map.entries.firstOrNull { it.key == UXL_IS_DTT }
                entry?.value as? Boolean ?: false
            } catch (ex: JsonParseException) {
                false
            }
        }
        return isDTT.getOrFalse()
    }

    /**
     * Returns a boolean indicating whether the property is an ACRS property
     *
     * This flag is part of an encoded Map returned through the UXL HTTP header: `uxl-migration-status`.
     *
     * @param uxlMigrationStatusHeader the migration status header value returned by UXL.
     * @return `true` if property is an ACRS property, otherwise `false`.
     */
    fun isPropertyACRS(uxlMigrationStatusHeader: String): Boolean {
        val decodedStringOrNull = uxlMigrationStatusHeader.base64Decode()?.orNull()
        val isACRS = decodedStringOrNull?.let { decodedString ->
            try {
                val map: Map<String, Any?> = Gson().fromJson(
                        decodedString,
                        object : TypeToken<Map<String, Any?>>() {}.type
                )
                val entry = map.entries.firstOrNull { it.key == UXL_CRS_SYSTEM }
                entry?.value as? String ?: ""
            } catch (ex: JsonParseException) {
                TLogger.d(tag, "Failed to parse migration status header. ${ex.message}")
                ""
            }
        }
        return isACRS.equals(UXL_ACRS)
    }

    /**
     * Request from UXL (APP-47763) to update correlation id to {prefix}~X~{suffix}
     * Prefix can be no longer than 25 char and should be the operation name.
     * If name is longer that the first 13 chars and the last 12 char for the name.
     *
     * @param operationName name of the GQL operation
     * @return String no more than 25 chars representing the GQL operation
     */
    fun convertOperationNameToCorrelationIdPrefix(operationName: String) =
            if (operationName.length <= CORRELATION_ID_PREFIX_MAX_LENGTH) {
                operationName
            } else {
                "${operationName.take(CORRELATION_ID_PREFIX_START_LENGTH)}${
                    operationName.takeLast(CORRELATION_ID_PREFIX_END_LENGTH)
                }"
            }
}
