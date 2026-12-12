package com.marriott.mrt.v10.core.persistence.models.mobile_key

enum class DeviceRegistrationStatus(val value: String) {
    REGISTERED("Registered"),
    NOT_REGISTERED("NotRegistered"),
    PENDING("Unknown");

    companion object {
        /**
         * Maps an api value to DeviceRegistrationStatus.
         *
         * @param apiValue the status value.
         */
        fun from(apiValue: String?): DeviceRegistrationStatus? {
            return values().find { status -> status.value.equals(apiValue, ignoreCase = true) }
        }
    }
}
