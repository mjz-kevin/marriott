package com.marriott.mrt.v10.core.util.gql_fragment_extensions.trips

import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.DailyOperationSchedule
import com.marriott.mrt.bonvoy_api.apollo.marriott.fragment.ScheduleHours
import com.marriott.mrt.v10.features.trips.common.util.TripUtils
import com.marriott.mrt.v10.model.property.OperatingHours
import java.time.DayOfWeek

/**
 * Converts a [DailyOperationSchedule] GraphQL fragment into a list of [OperatingHours],
 * one entry per day of the week (Monday through Sunday).
 *
 * Each [OperatingHours] contains sorted open/close time pairs in milliseconds for that day.
 * Returns a full week of entries even if certain days have no scheduled hours.
 *
 * @return a list of [OperatingHours] covering every [DayOfWeek]
 */
fun DailyOperationSchedule?.toOperationHoursList(): List<OperatingHours> {
    val operatingHours = mutableListOf<OperatingHours>()

    DayOfWeek.entries.forEach { day ->
        operatingHours.add(OperatingHours(day, getHoursForDay(day)))
    }

    return operatingHours
}

/**
 * Extracts the open/close hour entries for a specific [DayOfWeek] from the schedule
 * and converts them to pairs of epoch milliseconds sorted by opening time.
 *
 * @param day the day of the week to retrieve hours for
 * @return sorted list of (open, close) millis pairs, or empty if no hours are defined
 */
private fun DailyOperationSchedule?.getHoursForDay(
    day: DayOfWeek
): List<Pair<Long, Long>> {
    val hours = when (day) {
        DayOfWeek.SUNDAY -> this?.sunday?.scheduleHours?.hours
        DayOfWeek.MONDAY -> this?.monday?.scheduleHours?.hours
        DayOfWeek.TUESDAY -> this?.tuesday?.scheduleHours?.hours
        DayOfWeek.WEDNESDAY -> this?.wednesday?.scheduleHours?.hours
        DayOfWeek.THURSDAY -> this?.thursday?.scheduleHours?.hours
        DayOfWeek.FRIDAY -> this?.friday?.scheduleHours?.hours
        DayOfWeek.SATURDAY -> this?.saturday?.scheduleHours?.hours
    }

    return hours
        ?.mapNotNull { it?.toPairMillis() }
        ?.sortedBy { it.first }
        ?: emptyList()
}

/**
 * Parses the open and close time strings into a [Pair] of epoch milliseconds.
 *
 * @return a (openMillis, closeMillis) pair, or `null` if either time cannot be parsed
 */
private fun ScheduleHours.Hour.toPairMillis(): Pair<Long, Long>? {
    val openMillis = this.open?.let { TripUtils.parseTimeToMillis(it) }
    val closeMillis = this.close?.let { TripUtils.parseTimeToMillis(it) }
    return if (openMillis != null && closeMillis != null) Pair(openMillis, closeMillis) else null
}

/**
 * Grouped consecutive [OperatingHours] entries with identical hours and maps each group
 *
 * To share operation-hours grouping logic.
 * @param buildTile - Function invoked for each grouped block of consecutive days, receiving:
 * - `days`: the list of grouped [DayOfWeek] values
 * - `hours`: the shared list of `(openMillis, closeMillis)` pairs for those days
 */
fun <T> List<OperatingHours>?.groupByHours(
    buildTile: (days: List<DayOfWeek>, hours: List<Pair<Long, Long>>?) -> T
): List<T> {
    val opTiles = mutableListOf<T>()
    var currentHours: List<Pair<Long, Long>>? = null
    val currentDays = mutableListOf<DayOfWeek>()

    this?.forEachIndexed { index, opHours ->
        opHours.day?.let { day ->
            when {
                opHours.hours.isNullOrEmpty() -> {
                    if (currentDays.isNotEmpty()) {
                        opTiles += buildTile(currentDays, currentHours)
                        currentHours = null
                        currentDays.clear()
                    }
                    return@forEachIndexed
                }

                currentHours == null -> {
                    currentHours = opHours.hours
                    currentDays += day
                }

                currentHours != opHours.hours -> {
                    opTiles += buildTile(currentDays, currentHours)
                    currentHours = opHours.hours
                    currentDays.apply {
                        clear()
                        add(day)
                    }
                }

                else -> currentDays += day
            }

            if (index == this.lastIndex) {
                opTiles += buildTile(currentDays, currentHours)
            }
        }
    }
    return opTiles
}
