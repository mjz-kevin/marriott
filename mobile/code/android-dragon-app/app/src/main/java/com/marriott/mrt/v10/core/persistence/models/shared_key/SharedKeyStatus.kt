package com.marriott.mrt.v10.core.persistence.models.shared_key

/**
 * Enum to represent the status of a shared key
 */
enum class SharedKeyStatus(val value: String) {
    INVITED("invited"),
    ACCEPTED("accepted"),
    APPROVED("approved"),
    REMOVED("removed"),
    DENIED("denied"),
    PENDING_REMOVE("pending-remove"),
    EXPIRED("expired");

    /**
     * Whether this represents an active shared key status.
     *
     * Shared keys whose status are not 'invited', 'accepted', or 'approved' are no longer
     * available, either because they expired before being accepted or the sender revoked access.
     */
    val isActive: Boolean
        get() = when (this) {
            INVITED, ACCEPTED, APPROVED -> true
            else -> false
        }

    companion object {
        /**
         * Maps an api value to SharedKeyStatus.
         *
         * @param apiValue the status value.
         */
        fun from(apiValue: String, default: SharedKeyStatus = INVITED): SharedKeyStatus {
            return entries.find { status -> status.value.equals(apiValue, ignoreCase = true) }
                    ?: default
        }
    }
}
