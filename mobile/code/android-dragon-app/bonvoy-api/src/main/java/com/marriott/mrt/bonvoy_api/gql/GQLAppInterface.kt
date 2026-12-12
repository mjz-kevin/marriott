package com.marriott.mrt.bonvoy_api.gql

/**
 * An interface provided by the app module so that the apollo module is able to perform actions
 * without having direct access to items such as CrashReporter, Analytics, and Context.
 */
interface GQLAppInterface {
    fun breadCrumb(method: String, details: String)
    fun isDeviceConnected(): Boolean
    fun getConnectionError(): String
    fun trackAPIError(system: String?, errorCode: String?, message: String?)
}
