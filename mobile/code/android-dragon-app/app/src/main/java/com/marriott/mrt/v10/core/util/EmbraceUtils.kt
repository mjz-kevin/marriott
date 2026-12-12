package com.marriott.mrt.v10.core.util

import com.marriott.mrt.bonvoy_api.network.ApiError
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter

/**
 * Utility functions for the Embrace tracking.
 */
class EmbraceUtils : EmbraceActions {

    /**
     * If [error] has occurred, logs a Failure breadcrumb.
     * Otherwise logs a regular breadcrumb for the user's session.
     */
    override fun logBreadcrumb(
            currentClass: Class<*>,
            methodName: String,
            message: String,
            error: ApiError?
    ) = if (error == null) {
        CrashReporter.leaveBreadCrumb(currentClass, methodName, message)
    } else {
        CrashReporter.logFailureBreadCrumb(currentClass, methodName, message, error)
    }
}

interface EmbraceActions {
    fun logBreadcrumb(currentClass: Class<*>, methodName: String, message: String, error: ApiError? = null)
}
