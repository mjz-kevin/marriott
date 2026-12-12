package com.marriott.mrt.v10.core.persistence.models.trips

/**
 * The possible statuses of a service request.
 */
enum class ServiceRequestStatus(val value: String) {
    UNKNOWN(""),
    OPEN("open"),
    IN_PROGRESS("in-progress"),
    FAILED("failed"),
    CLOSED("closed");

    companion object {

        /**
         * Maps a service request status api value to [ServiceRequestStatus].
         *
         * @param apiValue the service request status value.
         */
        fun from(apiValue: String?): ServiceRequestStatus? {
            return entries.find { status -> status.value.equals(apiValue, ignoreCase = true) }
        }
    }
}
