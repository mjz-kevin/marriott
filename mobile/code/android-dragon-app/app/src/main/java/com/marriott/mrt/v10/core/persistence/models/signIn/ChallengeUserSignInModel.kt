package com.marriott.mrt.v10.core.persistence.models.signIn

/**
 * Model used in EAA flow to generate one time password
 * @property sessionId - Session Id returned by API for validity
 * @property statusCode - status code returned by API
 * @property statusMessage - status message returned by API
 */
data class ChallengeUserSignInModel(
        val sessionId: String?,
        val statusCode: String?,
        val statusMessage: String?
)
