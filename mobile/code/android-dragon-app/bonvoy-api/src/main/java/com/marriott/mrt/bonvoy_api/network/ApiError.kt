package com.marriott.mrt.bonvoy_api.network

/**
 * Holds an error coming from a network API, such as the EAPIs.
 *
 * @param message standard HTTP message
 * @param field unique error key (ex: max.otp.attempts.exceeded)
 * @param code unique code
 * @param httpStatus http status code
 * @param system the URL endpoint or GQL operation returning this error
 * @param apiErrorMessage this message is sent by EAPIs in the body of the response in case of error
 */
data class ApiError(
        val message: String?,
        val devMessage: String? = null,
        val field: String? = null,
        val code: String? = null,
        val httpStatus: Int? = null,
        val system: String? = null,
        val apiErrorMessage: EAPIErrorMessage? = null
) {

    /**
     * Returns formatted full details of the [ApiError] object
     * with the [httpStatus], [code], and [message].
     *
     * ex. 403 (UGIPS-PLATFORM-006): Request for the resource was understood but failed data access control
     */
    val details: String = StringBuilder().apply {
        httpStatus?.let { append(it) }
        code?.let { append(" ($it)") }
        message?.let { append(": $it") }
        if (this.isBlank()) {
            append("UNKNOWN ERROR") // should never happen but want to provide a fallback
        }
    }.toString()

    /**
     * This message is sent by EAPIs in case of error
     */
    val userMessage: String? by lazy {
        apiErrorMessage?.messages?.find {
            it.type == "user"
        }?.message.orEmpty()
    }
}
