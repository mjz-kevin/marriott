package com.marriott.mrt.v10.core.persistence.models.mobile_key

enum class MobileKeyStatus(val value: String) {

    KEY_REQUESTED("requested"),
    KEY_READY("mobileKeyReady"),
    KEY_READY_NO_SKIP("mobileKeyReadyNoSkip"),
    NO_SKIP("noSkip"),
    NONE("none"),
    KEY_FAILED("digitalKeyFailed"),
    KEY_EXPIRED("digitalKeyExpired"),
    NOT_REGISTERED("digitalKeyFailedNotRegistered"),
    REGISTERED("registered");

    companion object {
        /**
         * Maps an api value to MobileKeyStatus.
         *
         * @param apiValue the status value.
         */
        fun from(apiValue: String?): MobileKeyStatus? {
            return values().find { status -> status.value.equals(apiValue, ignoreCase = true) }
        }
    }
}
