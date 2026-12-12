package com.marriott.mrt.v10.core.analytics.tracker

interface EventTracker {
    /**
     * track event with params
     *
     * @param eventCode event code
     * @param params event information, map size couldn't be empty
     */
    fun trackEvent(eventCode: String, params: Map<String, String>)
}

/**
 * Pag-level tracking interface that extends base app tracking functionality
 * Used for tracking page/compose view lifecycle events
 */
interface PageTracker {

    /**
     * Name pf the current page/screen for tracking identification
     */
    val pageName: String

    /**
     * Triggered when the page becomes visible to the user (onViewCreated/onResume)
     */
    fun trackPageStart()

    /**
     * Triggered when page is hidden or destroyed (onPause/onDestroyView)
     */
    fun trackPageEnd()
}
