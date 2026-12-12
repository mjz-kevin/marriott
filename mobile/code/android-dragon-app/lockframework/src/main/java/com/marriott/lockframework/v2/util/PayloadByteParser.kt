package com.marriott.lockframework.v2.util

/**
 * Enumeration for mapped data that can be extracted from the Ving/Saflok lock's payload
 *
 * startPos - the starting position in the byte array for this data type
 * endPos - the end position in the byte array for this data type.
 * Defaults to (startPos + 1) if not provided
 * separator - the string separator used between each byte of data.
 * Defaults to no separator if not provided
 * transform - the lambda function to transform the payload into consumable information
 */
interface BytePayloadType {
    val startPos: Int
    val endPos: Int?
    val separator: String?
    val transform: ((String) -> String)?
}

/**
 * Standardized strings used to represent translated
 * byte data returned by locks.
 */
object PayloadResult {
    const val UNLOCK_SUCCESS = "UNLOCKED"
    const val UNLOCK_FAILED = "FAILED"
    const val BATTERY_OK = "BATTERY_OK"
    const val BATTERY_LOW = "BATTERY_LOW"
    const val BATTERY_CRITICAL = "BATTERY_CRITICAL"
    const val UNKNOWN = "UNKNOWN"
}

object PayloadByteParser {
    /**
     * When communicating with locks, a ByteArray payload is sent back
     * from the SDK providing information on the requested action or lock status.
     * This utility function parses the payload and transform the data into strings
     * that is easier to consume.
     *
     * @param payload - the ByteArray payload from the Ving/Saflok lock
     * @param type - the [SaflokPayloadDataType] && [VingPayloadDataType] from the payload
     */
    fun dataForType(payload: ByteArray, type: BytePayloadType): String {
        val endPos = (type.endPos ?: type.startPos) + 1
        val typePayload = if (payload.size >= endPos) {
            payload.copyOfRange(type.startPos, endPos)
                    .joinToString(type.separator.orEmpty())
        } else {
            ""
        }
        return type.transform?.invoke(typePayload) ?: typePayload
    }
}
