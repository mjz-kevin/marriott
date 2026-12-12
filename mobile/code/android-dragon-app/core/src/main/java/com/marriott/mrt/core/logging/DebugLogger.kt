package com.marriott.mrt.core.logging

import android.util.Log
import com.marriott.mrt.core.logging.Logger.Companion.LOG_TYPE_D
import com.marriott.mrt.core.logging.Logger.Companion.LOG_TYPE_E
import com.marriott.mrt.core.logging.Logger.Companion.LOG_TYPE_I
import com.marriott.mrt.core.logging.Logger.Companion.LOG_TYPE_V
import com.marriott.mrt.core.logging.Logger.Companion.LOG_TYPE_W

/**
 * This class is for writing the log on Android Console
 *
 *
 */
internal open class DebugLogger private constructor() : AbstractLogger() {

    companion object {
        private val INSTANCE: DebugLogger by lazy { DebugLogger() }
        fun singleInstance(): DebugLogger = INSTANCE
    }

    override fun d(tag: String?, message: String?) {
        printLogCat(tag, LOG_TYPE_D, message)
    }

    override fun e(tag: String?, message: String?) {
        printLogCat(tag, LOG_TYPE_E, message)
    }

    override fun e(tag: String?, message: String?, throwable: Throwable?) {
        printLogCat(tag, LOG_TYPE_E, message)
    }

    override fun w(tag: String?, message: String?) {
        printLogCat(tag, LOG_TYPE_W, message)
    }

    override fun i(tag: String?, message: String?) {
        printLogCat(tag, LOG_TYPE_I, message)
    }

    override fun v(tag: String?, message: String?) {
        printLogCat(tag, LOG_TYPE_V, message)
    }

    override fun pst(tag: String?, throwable: Throwable?) {
        Log.e(tag, throwable?.message, throwable)
    }

}
