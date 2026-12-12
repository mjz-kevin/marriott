package com.marriott.mrt.core.util

import android.os.SystemClock
import java.time.Instant

object ServerTimeManager {
    private var lastSyncedServerTime: Long = 0L
    private var bootTimeOffsetMillis = 0L

    fun syncUpServerTime(serverTime: String?) {
        serverTime?.let { serverTime ->
            runCatching {
                Instant.parse(serverTime).toEpochMilli()
            }.getOrNull()?.let {
                lastSyncedServerTime = it
                bootTimeOffsetMillis = it - SystemClock.elapsedRealtime()
            }
        }
    }

    /**
     * endTimeMills - bootTimeOffsetMillis means
     * endTimeMills - serverTime + SystemClock.elapsedRealtime() , will get a deadlineMills base on SystemClock.elapsedRealtime()
     * before showing this on UI , just minus SystemClock.elapsedRealtime() , can get real remaining time mills
     */
    fun calculateDeadlineMills(endTimeMills: Long?): Long? = when {
        endTimeMills == null || lastSyncedServerTime == 0L || endTimeMills < getEstimatedServerTime() -> null
        else -> endTimeMills - bootTimeOffsetMillis
    }

    private fun getEstimatedServerTime(): Long {
        return bootTimeOffsetMillis + SystemClock.elapsedRealtime()
    }

}
