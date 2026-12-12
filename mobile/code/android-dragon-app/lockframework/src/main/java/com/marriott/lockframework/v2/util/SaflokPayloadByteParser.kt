package com.marriott.lockframework.v2.util

/**
 * Enumeration for mapped data that can be extracted from the Saflok lock's payload
 *
 * See [BytePayloadType] for parameter description
 */
enum class SaflokPayloadDataType(
    override val startPos: Int,
                                 override val endPos: Int? = null,
                                 override val separator: String? = null,
                                 override val transform: ((String) -> String)? = null
) : BytePayloadType {
    UNLOCK_STATUS(startPos = 2, transform = { payload ->
        when (payload) {
            "0" -> PayloadResult.UNLOCK_SUCCESS
            else -> PayloadResult.UNLOCK_FAILED
        }
    }),
    ROOM_NUMBER(startPos = 21, endPos = 25, separator = ",", transform = { payload ->
        try {
            payload.split(",")
                    .map { it.toInt().toChar() }
                    .joinToString("")
        } catch (e: Exception) {
            ""
        }
    }),
    BATTERY_STATUS(startPos = 6, transform = { payload ->
        when (payload) {
            "1" -> PayloadResult.BATTERY_OK
            else -> PayloadResult.BATTERY_LOW
        }
    }),
    BATTERY_VOLTAGE(startPos = 9, transform = { payload ->
        try {
            val result = payload.toInt() shl 8
            result.toString()
        } catch (e: Exception) {
            ""
        }
    })
}
