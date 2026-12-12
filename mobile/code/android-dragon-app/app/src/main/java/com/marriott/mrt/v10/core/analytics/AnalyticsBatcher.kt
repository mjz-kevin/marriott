package com.marriott.mrt.v10.core.analytics

/**
 * Interface to provide access to the Analytics Batcher. The Batcher takes care of
 * firing calls Adobe Mobile Core while trying to group items together that have occurred over
 * a set duration of time. Furthermore, the AnalyticsBatcher will consider active network calls and
 * will fire calls sooner if the active calls drop below a specified threshold.
 */
interface AnalyticsBatcher {

    /**
     * Takes all batched calls and force uploads those to Adobe in the order they were added.
     *
     */
    fun forceUpload()

    /**
     * Tracks an event with MobileCore or adds to the BatchQueue depending on the batching flags
     * on the AnalyticsEvent.
     *
     * Note, if the event does not allow batching, this will cause any item currently in the queue
     * to upload and then finally will send the newly added one. This is to preserve call ordering
     *
     * @param event the event to fire or add to the queue.
     */
    fun track(event: AnalyticsEvent)
}
