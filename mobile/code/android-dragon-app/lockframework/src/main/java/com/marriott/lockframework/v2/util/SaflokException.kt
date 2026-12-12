package com.marriott.lockframework.v2.util

/**
 * Errors sent by Saflok vendor
 */
enum class SaflokException(val code: Int, val message: String) {
    NO_PRE_REGISTRATION(code = 69100, message = ""),
    INVALID_REGISTRATION_CODE(code = 49010, message = ""),
    LOCK_LEVEL_NOT_OPERATIONAL(code = 122, message = ""),
    KEY_NOT_MASTERED(code = 123, message = ""),
    EXPIRATION_INVALID(code = 120, message = ""),
    SEQUENCE_NUMBER_INVALID(code = 165, message = ""),
    MAIN_FUNCTION_INVALID(code = 165, message = ""),
    NO_PASS_NUMBER(code = 127, message = ""),
    KEY_DATE_EARLIER_THAN_LOCK(code = 128, message = ""),
    KEY_TIME_EARLIER_THAN_LOCK(code = 129, message = ""),
    SEQUENCE_NUMBER_USED(code = 131, message = ""),
    KEY_DATE_TIME_EARLIER_THAN_LOCK(code = 132, message = ""),
    SEQUENCE_NUMBER_OLDER_THAN_LOCK(code = 133, message = ""),
    KEY_LIMITED_SEQUENCE(code = 134, message = ""),
    KEY_EXPIRED(code = 141, message = ""),
    DOOR_DEAD_BOLTED(code = 137, message = ""),
    LOCK_DEAD_BOLTED(code = 154, message = ""),
    LOCK_NOT_OPERATIONAL(code = 148, message = ""),
    LOW_BATTERY_NO_SPECIAL_FUNCTION(code = 157, message = ""),
    LOW_BATTERY_SPECIAL_FUNCTION(code = 158, message = ""),
    LOW_BATTERY_HASSLE_NO_SPECIAL_FUNCTION(code = 161, message = ""),
    LOW_BATTERY_HASSLE_SPECIAL_FUNCTION(code = 162, message = "")
}
