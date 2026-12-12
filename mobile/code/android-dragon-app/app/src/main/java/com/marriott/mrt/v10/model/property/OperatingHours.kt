package com.marriott.mrt.v10.model.property

import java.time.DayOfWeek

/**
 * Data model to hold the operating hours for property restaurants, lounges etc
 * @param day - day of week -Sunday, Monday .
 * @param hours First - Open Hour (millis from midnight), Second - Close Hour (millis from midnight)
 */
data class OperatingHours(
    val day: DayOfWeek? = null,
    val hours: List<Pair<Long, Long>>? = null
)
