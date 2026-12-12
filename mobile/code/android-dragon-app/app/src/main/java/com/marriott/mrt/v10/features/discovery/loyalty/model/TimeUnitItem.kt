package com.marriott.mrt.v10.features.discovery.loyalty.model

import kotlin.time.Duration.Companion.milliseconds

data class TimeUnitItem(
    val value: Long,
    val unit: CountdownUnit,
)

enum class CountdownUnit {
    DAYS, HOURS, MINUTES
}

@SuppressWarnings("MagicNumber")
fun Long.toTimeUnitItems(
    minimumMills: Long = 0L,
    maximumDays: Int = 0
): List<TimeUnitItem>? {
    val milliseconds = this.milliseconds
    val days = milliseconds.inWholeDays
    val hours = milliseconds.inWholeHours % 24
    val minutes = milliseconds.inWholeMinutes % 60
    return if (this < minimumMills || days > maximumDays) {
        null
    } else {
        listOf(
            TimeUnitItem(days, CountdownUnit.DAYS),
            TimeUnitItem(hours, CountdownUnit.HOURS),
            TimeUnitItem(minutes, CountdownUnit.MINUTES),
        )
    }
}
