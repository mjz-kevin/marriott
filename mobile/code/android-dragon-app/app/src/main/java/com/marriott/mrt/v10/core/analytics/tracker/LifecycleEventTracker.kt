package com.marriott.mrt.v10.core.analytics.tracker

import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner

class LifecycleEventTracker(private val pageTracker: PageTracker) : LifecycleEventObserver {
    override fun onStateChanged(source: LifecycleOwner, event: Lifecycle.Event) {
        when (event) {
            Lifecycle.Event.ON_RESUME -> pageTracker.trackPageStart()
            Lifecycle.Event.ON_PAUSE -> pageTracker.trackPageEnd()
            Lifecycle.Event.ON_DESTROY -> source.lifecycle.removeObserver(this)
            else -> {}
        }
    }
}
