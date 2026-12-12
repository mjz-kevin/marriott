package com.marriott.mrt.v10.core.networking

/**
 * Utility class to hold all HTTP response codes and convenience methods.
 */
object HttpResponseStatus {

    // Standard HTTP response codes - Informational 1xx
    const val INFORMATIONAL_CONTINUE = 100
    const val INFORMATIONAL_SWITCHING_PROTOCOLS = 101

    // Standard HTTP response codes - Success 2xx
    const val SUCCESS_OK = 200
    const val SUCCESS_CREATED = 201
    const val SUCCESS_ACCEPTED = 202
    const val SUCCESS_NON_AUTHORITATIVE_INFORMATION = 203
    const val SUCCESS_NO_CONTENT = 204
    const val SUCCESS_RESET_CONTENT = 205
    const val SUCCESS_PARTIAL_CONTENT = 206

    // Standard HTTP response codes - Redirection 3xx
    const val REDIRECTION_MULTIPLE_CHOICES = 300
    const val REDIRECTION_MOVED_PERMANENTLY = 301
    const val REDIRECTION_FOUND = 302
    const val REDIRECTION_SEE_OTHER = 303
    const val REDIRECTION_NOT_MODIFIED = 304
    const val REDIRECTION_USE_PROXY = 305
    const val REDIRECTION_TEMPORARY_REDIRECT = 307

    // Standard HTTP response codes - Client Error 4xx
    const val ERROR_BAD_REQUEST = 400
    const val ERROR_UNAUTHORIZED = 401
    const val ERROR_PAYMENT_REQUIRED = 402
    const val ERROR_FORBIDDEN = 403
    const val ERROR_NOT_FOUND = 404
    const val ERROR_METHOD_NOT_ALLOWED = 405
    const val ERROR_NOT_ACCEPTABLE = 406
    const val ERROR_PROXY_AUTHENTICATION_REQUIRED = 407
    const val ERROR_REQUEST_TIMEOUT = 408
    const val ERROR_CONFLICT = 409
    const val ERROR_GONE = 410
    const val ERROR_LENGTH_REQUIRED = 411
    const val ERROR_PRECONDITION_FAILED = 412
    const val ERROR_REQUEST_ENTITY_TOO_LARGE = 413
    const val ERROR_REQUEST_URI_TOO_LONG = 414
    const val ERROR_UNSUPPORTED_MEDIA_TYPE = 415
    const val ERROR_REQUESTED_RANGE_NOT_SATISFIABLE = 416
    const val ERROR_EXPECTATION_FAILED = 417
    const val ERROR_UNPROCESSABLE_REQUEST = 422
    const val ERROR_HEADER_TOO_LARGE = 431

    // Standard HTTP response codes - Server Error 5xx
    const val ERROR_INTERNAL_SERVER_ERROR = 500
    const val ERROR_NOT_IMPLEMENTED = 501
    const val ERROR_BAD_GATEWAY = 502
    const val ERROR_SERVICE_UNAVAILABLE = 503
    const val ERROR_GATEWAY_TIMEOUT = 504
    const val ERROR_HTTP_VERSION_NOT_SUPPORTED = 505
    const val ERROR_HTTP_REQUEST_RATE_LIMIT = 429

    // Custom response codes
    const val ERROR_RETROFIT = -1
    const val ERROR_PARSING = -2

    /**
     * Check if a response code is successful (2XX)
     *
     * @param httpStatusCode the response code to check
     *
     * @return `true` if the response code is 2XX, otherwise `false`
     */
    fun Int?.isHttpStatusCodeSuccess(): Boolean = this?.div(100) == 2

    /**
     * Check if a response code is a redirection error (3XX)
     *
     * @param httpStatusCode the response code to check
     *
     * @return `true` if the response code is 3XX, otherwise `false`
     */
    fun Int?.isHttpStatusCode3XX(): Boolean = this?.div(100) == 3

    /**
     * Check if a response code is a client error (4XX)
     *
     * @param httpStatusCode the response code to check
     *
     * @return `true` if the response code is 4XX, otherwise `false`
     */
    fun Int?.isHttpStatusCode4XX(): Boolean = this?.div(100) == 4

    /**
     * Check if a response code is a server error (5XX)
     *
     * @param httpStatusCode the response code to check
     *
     * @return `true` if the response code is 5XX, otherwise `false`
     */
    fun Int?.isHttpStatusCode5XX(): Boolean = this?.div(100) == 5
}
