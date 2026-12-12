package com.marriott.mrt.network.monitoring.internal.support

import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.LongSparseArray
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.marriott.mrt.core.push.NotificationTypes
import com.marriott.mrt.network.monitoring.R
import com.marriott.mrt.network.monitoring.api.NetworkMonitoring
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpTransaction
import com.marriott.mrt.network.monitoring.internal.ui.BaseNetworkMonitoringActivity
import java.util.HashSet

internal class NotificationHelper(val context: Context) {
    companion object {
        private const val TRANSACTIONS_CHANNEL_ID =
                NotificationTypes.CHANNEL_ID_ON_DEVICE_MONITORING

        private const val TRANSACTION_NOTIFICATION_ID = 1138

        private const val BUFFER_SIZE = 10
        private const val INTENT_REQUEST_CODE = 11
        private val transactionBuffer = LongSparseArray<HttpTransaction>()
        private val transactionIdsSet = HashSet<Long>()

        fun clearBuffer() {
            synchronized(transactionBuffer) {
                transactionBuffer.clear()
                transactionIdsSet.clear()
            }
        }
    }

    private val notificationManager: NotificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    private fun addToBuffer(transaction: HttpTransaction) {
        if (transaction.id == 0L) {
            // Don't store Transactions with an invalid ID (0).
            // Transaction with an Invalid ID will be shown twice in the notification
            // with both the invalid and the valid ID and we want to avoid this.
            return
        }
        synchronized(transactionBuffer) {
            transactionIdsSet.add(transaction.id)
            transactionBuffer.put(transaction.id, transaction)
            if (transactionBuffer.size() > BUFFER_SIZE) {
                transactionBuffer.removeAt(0)
            }
        }
    }

    private fun canShowNotifications(): Boolean {
        val channel = notificationManager.getNotificationChannel(
                NotificationTypes.CHANNEL_ID_ON_DEVICE_MONITORING
        )
        return channel?.let { it.importance != NotificationManager.IMPORTANCE_NONE }
                ?: notificationManager.areNotificationsEnabled()

    }

    fun show(transaction: HttpTransaction) {
        addToBuffer(transaction)
        if (!BaseNetworkMonitoringActivity.isInForeground && canShowNotifications()) {
            val builder =
                    NotificationCompat.Builder(context, TRANSACTIONS_CHANNEL_ID)
                            .setContentIntent(
                                    PendingIntent.getActivity(
                                            context,
                                            TRANSACTION_NOTIFICATION_ID,
                                            NetworkMonitoring.getLaunchIntent(context),
                                            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
                                    )
                            )
                            .setLocalOnly(true)
                            .setSmallIcon(R.drawable.networkmonitoring_ic_transaction_notification)
                            .setColor(
                                    ContextCompat.getColor(context, R.color.networkmonitoring_color_primary)
                            )
                            .setContentTitle(
                                    context.getString(R.string.networkmonitoring_http_notification_title)
                            )
                            .setAutoCancel(true)
                            .addAction(createClearAction())
            val inboxStyle = NotificationCompat.InboxStyle()
            synchronized(transactionBuffer) {
                var count = 0
                for (i in transactionBuffer.size() - 1 downTo 0) {
                    val bufferedTransaction = transactionBuffer.valueAt(i)
                    if ((bufferedTransaction != null) && count < BUFFER_SIZE) {
                        if (count == 0) {
                            builder.setContentText(bufferedTransaction.notificationText)
                        }
                        inboxStyle.addLine(bufferedTransaction.notificationText)
                    }
                    count++
                }
                builder.setStyle(inboxStyle)
                builder.setSubText(transactionIdsSet.size.toString())
            }
            notificationManager.notify(TRANSACTION_NOTIFICATION_ID, builder.build())
        }
    }

    private fun createClearAction(): NotificationCompat.Action {
        val clearTitle = context.getString(R.string.networkmonitoring_clear)
        val clearTransactionsBroadcastIntent =
                Intent(context, ClearDatabaseJobIntentServiceReceiver::class.java)
        val pendingBroadcastIntent =
                PendingIntent.getBroadcast(
                        context,
                        INTENT_REQUEST_CODE,
                        clearTransactionsBroadcastIntent,
                        PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE,
                )
        return NotificationCompat.Action(
                R.drawable.networkmonitoring_ic_delete_white,
                clearTitle,
                pendingBroadcastIntent,
        )
    }

    fun dismissNotifications() {
        notificationManager.cancel(TRANSACTION_NOTIFICATION_ID)
    }
}
