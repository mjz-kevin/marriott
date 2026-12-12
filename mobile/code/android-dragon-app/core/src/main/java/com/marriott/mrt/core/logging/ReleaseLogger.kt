package com.marriott.mrt.core.logging

/**
 * Leave all methods blank as Logger needs to disabled for RELEASE build
 *
 *
 */
internal class ReleaseLogger private constructor() : AbstractLogger() {

    companion object {
        private val INSTANCE: ReleaseLogger by lazy { ReleaseLogger() }

        fun singleInstance(): ReleaseLogger = INSTANCE
    }

    override fun d(tag: String?, message: String?) {
        //empty for release
    }
    override fun e(tag: String?, message: String?) {
        //empty for release
    }
    override fun e(tag: String?, message: String?, throwable: Throwable?) {
        //empty for release
    }
    override fun w(tag: String?, message: String?) {
        //empty for release
    }
    override fun i(tag: String?, message: String?) {
        //empty for release
    }
    override fun v(tag: String?, message: String?) {
        //empty for release
    }
    override fun pst(tag: String?, throwable: Throwable?) {
        //empty for release
    }
}
