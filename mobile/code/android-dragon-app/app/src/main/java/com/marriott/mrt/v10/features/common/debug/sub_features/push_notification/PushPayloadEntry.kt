package com.marriott.mrt.v10.features.common.debug.sub_features.push_notification

/**
 * Represents a single raw push payload received from the push service, retained in-memory for the
 * debug push notification console.
 *
 * @param json the raw JSON payload as received from the push service
 * @param receivedAt epoch millis when the payload was captured
 */
data class PushPayloadEntry(
    val json: String,
    val receivedAt: Long
)
