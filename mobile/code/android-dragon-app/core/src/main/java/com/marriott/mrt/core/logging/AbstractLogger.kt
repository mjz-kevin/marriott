package com.marriott.mrt.core.logging

import android.util.Log

/**
 * Provides common method available for all subclasses
 *
 *
 */
internal abstract class AbstractLogger : Logger {
    /**
     * Break the message into chunk of some specific limit of characters and print it on console
     *
     * @param tag
     * @param logType
     * @param message
     */
    protected fun printLogCat(tag: String?, logType: Char, message: String?) {
        if (message == null || "" == message.trim { it <= ' ' }) {
            return
        }
        val msgLength = message.length
        //Check if message is less the specified character limit
        if (msgLength < Logger.CHAR_LIMIT) {
            printMsg(tag, message, logType)
        } else {
            // break the message into chunks
            var startLimit = 0
            var endLimit = Logger.CHAR_LIMIT
            while (true) {
                val msg = message.substring(startLimit, endLimit)
                startLimit = endLimit
                endLimit += Logger.CHAR_LIMIT
                //check if end limit is greater or equal to the message length.
                if (endLimit >= msgLength) {
                    printMsg(tag, message.substring(startLimit, msgLength), logType)
                    break
                }
                printMsg(tag, msg, logType)
            }
        }
    }

    //Print log on Android console
    private fun printMsg(tag: String?, msg: String, logType: Char) {
        when (logType) {
            Logger.LOG_TYPE_D -> Log.d(tag, msg)
            Logger.LOG_TYPE_E -> Log.e(tag, msg)
            Logger.LOG_TYPE_W -> Log.w(tag, msg)
            Logger.LOG_TYPE_I -> Log.i(tag, msg)
            Logger.LOG_TYPE_V -> Log.v(tag, msg)
        }
    }
}
