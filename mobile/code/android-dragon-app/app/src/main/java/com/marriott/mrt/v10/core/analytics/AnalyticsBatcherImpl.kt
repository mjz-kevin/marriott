package com.marriott.mrt.v10.core.analytics

import com.adobe.marketing.mobile.MobileCore
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.core.repositories.debug.DebugRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import okhttp3.OkHttpClient

/**
 * Class used to batch analytics calls into a set time period. Once an event is added, the max
 * duration of time that may pass before it is sent to Adobe is the duration set in prefs, or 10
 * seconds for prod users.
 *
 * The OkHttpClient is passed to monitor for free network space. If the client is free of queued and
 * active calls, then the batcher will allow Adobe Items to be sent early as to prioritize a time
 * when the user isn't making active network calls.
 *
 * @param applicationScope - the Coroutine scope for the application. Used here to run delays.
 * @param debugSharedPrefs - The Debug Shared Prefs to allow the Pref Menu to reduce/expand duration time
 * @param okHttpClient - OkHttp Client that network calls run through for monitoring free bandwidth
 */
class AnalyticsBatcherImpl(
        private val applicationScope: CoroutineScope,
        private val debugRepository: DebugRepository,
        private val okHttpClient: OkHttpClient
) : AnalyticsBatcher {
    companion object {
        private val TAG = AnalyticsBatcherImpl::class.simpleName
        private const val DEFAULT_BATCH_DURATION = 10L * 1000L // 10 seconds
        private const val RUNNING_CALL_DELAY_CHECK = 1000L
    }

    private var batchJob: Job? = null

    private val mutex = Mutex()
    private val batchedItems = mutableListOf<AnalyticsEvent>()

    /**
     * Force fire anything in the Analytics Batching Queue
     */
    override fun forceUpload() {
        synchronized(mutex) {
            batchJob?.cancel()
            batchedItems.forEach { event ->
                when (event) {
                    is AnalyticsEvent.Action -> {
                        TLogger.d("$TAG Sending Action", event.action)
                        MobileCore.trackAction(event.action, event.contextData)
                    }

                    is AnalyticsEvent.State -> {
                        TLogger.d("$TAG Sending State", event.pageName)
                        MobileCore.trackState(event.pageName, event.contextData)
                    }
                }
            }

            batchedItems.clear()
        }
    }

    override fun track(event: AnalyticsEvent) {
        synchronized(mutex) {
            batchedItems.add(event)
            TLogger.d("$TAG Adding", event.toString())
            if (!event.allowBatching || !debugRepository.getAnalyticsBatchingEnabled()) {
                //when no batching allowed, fire all stored events in order including the newly added one
                forceUpload()
            } else {
                checkStartBatchJob()
            }
        }
    }

    private fun checkStartBatchJob() {
        if (batchJob?.isActive != true) {
            //null or hasn't started.
            batchJob = applicationScope.launch {
                launch {
                    //every second check to see if runningCalls goes to 0. If we hit 0,
                    //we will go ahead and trigger our upload even if we haven't hit our max Time
                    while (isActive) {
                        delay(RUNNING_CALL_DELAY_CHECK)
                        val activeQueuedRequests = okHttpClient.dispatcher.runningCallsCount() +
                                okHttpClient.dispatcher.queuedCallsCount()
                        if (activeQueuedRequests == 0) {
                            TLogger.d("$TAG", "Network Free. Triggering Adobe Upload Early.")
                            forceUpload()
                        }
                    }
                }
                delay(DEFAULT_BATCH_DURATION)
                forceUpload()
            }
        } //do nothing if its running.
    }
}
