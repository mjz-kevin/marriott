package com.marriott.lockframework.v2.util

/**
 * Enumeration for mapped data that can be extracted from the Ving lock's payload
 *
 * See [BytePayloadType] for parameter description
 */
enum class VingPayloadDataType(
    override val startPos: Int,
                               override val endPos: Int? = null,
                               override val separator: String? = null,
                               override val transform: ((String) -> String)? = null
) : BytePayloadType {
    UNLOCK_STATUS(startPos = 1, transform = { payload ->
        when (payload) {
            "0" -> PayloadResult.UNLOCK_FAILED
            else -> PayloadResult.UNLOCK_SUCCESS
        }
    }),
    ROOM_NUMBER(startPos = 6),
    BATTERY(
        startPos = 7,
            transform = { payload ->
                when (payload) {
                    "0" -> PayloadResult.BATTERY_OK
                    "1" -> PayloadResult.BATTERY_LOW
                    "2" -> PayloadResult.BATTERY_CRITICAL
                    else -> PayloadResult.UNKNOWN
                }
            }
    ),
    FIRMWARE(startPos = 15, endPos = 16, separator = ".")
}
