package com.marriott.mrt.v10.features.loyalty.sign_in.sub_features.join.cn_mobile_auth_otp_validation.utils

import kotlinx.coroutines.delay

class CnCountdownUtil {
    private var periodTime = INITIAL_PERIOD_TIME
    private var callback: CountDownCallback? = null

    companion object {
        private const val INITIAL_PERIOD_TIME = 60
        private const val DELAY_TIME_MILLIS = 1000L
    }

    /**
     * Check if the countdown is in progress
     */
    fun isCountDown(): Boolean = periodTime in 1..<INITIAL_PERIOD_TIME

    /**
     * Start to count down
     * @param callBack The callback when the count down is in progress
     */
    suspend fun start(initialPeriodTime: Int = INITIAL_PERIOD_TIME, callBack: CountDownCallback) {
       this.callback = callBack
        periodTime = initialPeriodTime
        countDown()
    }

    /**
     * To stop countdown
     */
    fun stop() {
        periodTime = -1
    }

    private suspend fun countDown() {
        periodTime--
        if (periodTime < 0) {
            callback?.callback(periodTime)
            return
        }
        delay(DELAY_TIME_MILLIS)
        callback?.callback(periodTime)
        countDown()
    }

    /**
     * Callback when the count down is in progress
     * Current period time
     */
    fun interface CountDownCallback {
        fun callback(value: Int)
    }
}
