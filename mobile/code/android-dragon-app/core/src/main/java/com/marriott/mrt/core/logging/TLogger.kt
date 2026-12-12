package com.marriott.mrt.core.logging

import com.marriott.core.BuildConfig

/**
 * This class is created as wrapper class for various kind of logging to be controlled at a common
 * class. Other classes - `FileLogger,DebugLogger, ReleaseLogger` - MUST not be used
 * directly instead this class is provided to be used to log something in application.
 *
 *
 */
object TLogger {

    @JvmStatic
    fun d(tag: String?, message: String?) = logger.d(tag, message)

    @JvmStatic
    fun e(tag: String?, message: String?) = logger.e(tag, message)

    @JvmStatic
    fun e(tag: String?, message: String?, throwable: Throwable?) = logger.e(tag, message, throwable)

    @JvmStatic
    fun w(tag: String?, message: String?) = logger.w(tag, message)

    @JvmStatic
    fun i(tag: String?, message: String?) = logger.i(tag, message)

    @JvmStatic
    fun v(tag: String?, message: String?) = logger.v(tag, message)

    @JvmStatic
    fun pst(tag: String?, throwable: Throwable?) = logger.pst(tag, throwable)

    private val logger: Logger = if (BuildConfig.DEBUG) {
        DebugLogger.singleInstance()
    } else {
        ReleaseLogger.singleInstance()
    }

    @JvmStatic
    val isDebugEnabled: Boolean
        get() = BuildConfig.DEBUG
}
