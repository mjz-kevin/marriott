package com.marriott.mrt.v10.core.persistence.models.shared_key

/**
 * Holds the shared key token details used to create a shared key invitation.
 *
 * @param token: The shared key token
 * @param expiryTime: The expiry time of the token
 */
data class SharedKeyTokenData(
        val token: String,
        val expiryTime: String,
)
