package com.marriott.mrt.network.monitoring.api

import android.content.Context
import android.net.Uri
import kotlinx.coroutines.CoroutineScope

/**
 * No-op implementation.
 */
@Suppress("UnusedPrivateMember", "UNUSED_PARAMETER")
class NetworkMonitoringInfoCollector @JvmOverloads constructor(
        context: Context,
        var showNotification: Boolean = true,
        retentionPeriod: RetentionManager.Period = RetentionManager.Period.ONE_WEEK,
        scope: CoroutineScope,
        isNetworkMonitoringEnabled: Boolean = true
) {
    @Suppress("FunctionOnlyReturningConstant")
    public fun writeTransactions(
            context: Context,
            startTimestamp: Long?,
            exportFormat: ExportFormat = ExportFormat.LOG
    ): Uri? = null
}
