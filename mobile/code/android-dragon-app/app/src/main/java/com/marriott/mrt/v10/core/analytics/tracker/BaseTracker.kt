package com.marriott.mrt.v10.core.analytics.tracker

import com.marriott.mrt.v10.core.analytics.service.TrackingService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

abstract class BaseTracker(
    private val trackingService: TrackingService,
    private val applicationScope: CoroutineScope,
) : EventTracker {

    abstract val pageName: String

    @TrackingSurface
    protected open val trackingSurface: Int
        get() = TrackingSurface.PAGE

    final override fun trackEvent(eventCode: String, params: Map<String, String>) {
        trackingService.trackEvent(
            eventCode = eventCode,
            params = params,
            pageName = pageName,
            surface = trackingSurface,
        )
    }

    fun trackEvent(eventCode: String, action: suspend TrackingInfoContainer.() -> Unit) {
        applicationScope.launch(Dispatchers.IO) {
            val container = TrackingInfoContainer()
            action(container)
            val map = container.build()
            trackEvent(eventCode, map)
        }
    }

    fun trackEventStart(
        eventCode: String,
        timerKey: String = eventCode,
        action: suspend TrackingInfoContainer.() -> Unit,
    ) {
        applicationScope.launch(Dispatchers.IO) {
            val container = TrackingInfoContainer()
            action(container)
            val map = container.build()
            trackingService.trackingEventTimeStart(
                eventCode = eventCode,
                timerKey = timerKey,
                params = map,
            )
        }
    }

    fun trackEventEnd(eventCode: String, timerKey: String = eventCode) {
        trackingService.trackingEventTimeEnd(timerKey)
    }

    fun setPageProperty(action: suspend TrackingInfoContainer.() -> Unit) {
        applicationScope.launch(Dispatchers.IO) {
            val container = TrackingInfoContainer()
            action(container)
            val map = container.build()
            trackingService.setPageProperty(
                pageName = pageName,
                surface = trackingSurface,
                params = map,
            )
        }
    }

    class TrackingInfoContainer {
        private val map = mutableMapOf<String, String>()

        fun put(key: String, value: String) {
            map[key] = value
        }

        internal fun build(): Map<String, String> = map
    }
}
