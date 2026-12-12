package com.marriott.mrt.core.logging

/**
 * Interface defines all methods for logging
 *
 */
internal interface Logger {
    /**
     * Debug log
     *
     * @param tag
     * - File name
     * @param message
     * - message to be printed
     */
    fun d(tag: String?, message: String?)

    /**
     * For logging error
     *
     * @param tag
     * - File name
     * @param message
     * - message to be printed
     */
    fun e(tag: String?, message: String?)

    /**
     * For logging error with stacktrace
     *
     * @param tag
     * - File name
     * @param message
     * - message to be printed
     * @param throwable
     * - exception if any
     */
    fun e(tag: String?, message: String?, throwable: Throwable?)

    /**
     * For logging warning
     *
     * @param tag
     * - File name
     * @param message
     * - message to be printed
     */
    fun w(tag: String?, message: String?)

    /**
     * For logging INFO
     *
     * @param tag
     * - File name
     * @param message
     * - message to be printed
     */
    fun i(tag: String?, message: String?)

    /**
     * For verbose
     *
     * @param tag
     * - File name
     * @param message
     * - message to be printed
     */
    fun v(tag: String?, message: String?)

    /**
     * For writing stack trace on console and file
     *
     * @param tag
     * - File name
     * @param throwable
     * - Exception to be printed
     */
    fun pst(tag: String?, throwable: Throwable?)

    companion object {
        const val CHAR_LIMIT = 4000
        const val LOG_TYPE_D = 'D'
        const val LOG_TYPE_E = 'E'
        const val LOG_TYPE_W = 'W'
        const val LOG_TYPE_I = 'I'
        const val LOG_TYPE_V = 'V'
    }
}
