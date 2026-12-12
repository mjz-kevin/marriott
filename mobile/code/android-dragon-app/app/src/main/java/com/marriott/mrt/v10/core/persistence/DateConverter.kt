package com.marriott.mrt.v10.core.persistence

import androidx.room.TypeConverter
import com.google.gson.JsonDeserializationContext
import com.google.gson.JsonDeserializer
import com.google.gson.JsonElement
import com.google.gson.JsonPrimitive
import com.google.gson.JsonSerializationContext
import com.google.gson.JsonSerializer
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import java.lang.reflect.Type
import java.text.DateFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone
import java.util.concurrent.ConcurrentHashMap

/**
 * Handles common formats including month abbreviations and timezone offsets.
 */
object DateConverter : JsonSerializer<Date>, JsonDeserializer<Date> {

    private val utc = TimeZone.getTimeZone("UTC")

    private val formats = arrayOf(
        "yyyy-MM-dd'T'HH:mm:ss.SSSXXX", // ISO with timezone offset
        "yyyy-MM-dd'T'HH:mm:ssXXX", // ISO with timezone offset (no milliseconds)
        "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", // ISO UTC
        "yyyy-MM-dd'T'HH:mm:ss'Z'", // ISO UTC (no milliseconds)
        "dd-MMM-yyyy HH:mm:ss",
        "dd-MMM-yyyy",
        "MMM dd, yyyy",
        "yyyy-MM-dd HH:mm:ss",
        "yyyy-MM-dd",
        "EEE MMM dd HH:mm:ss zzz yyyy", // Date.toString()
    )

    private val dateFormaterCache = ConcurrentHashMap<String, DateFormat>()

    private fun getInitDateFormater() = getDateFormater(formats[0])

    private fun getDateFormater(pattern: String) =
        dateFormaterCache.getOrPut(pattern) {
            SimpleDateFormat(pattern, Locale.US).apply {
                isLenient = false
                // For formats that do not include time zone information, use the UTC time zone.
                if (!pattern.contains("XXX") && !pattern.endsWith("'Z'")) {
                    timeZone = utc
                }
            }
        }

    @TypeConverter
    fun fromTimestampNullable(value: String?) =
        when {
            value.isNullOrBlank() -> null

            // Try numeric timestamp
            value.matches(Regex("\\d+")) -> runCatching { Date(value.toLong()) }.getOrNull()

            // Try date formats with strict parsing
            else -> {
                var throwable: Throwable? = null

                formats.forEach { pattern ->
                    runCatching {
                        val formatter = getDateFormater(pattern)
                        return synchronized(formatter) {
                            formatter.parse(value)
                        }
                    }.onFailure {
                        throwable = it
                    }
                }

                CrashReporter.logWarning(
                    title = "Date format failed",
                    message = "raw String: $value",
                    throwable = throwable,
                )

                null
            }
        }

    @TypeConverter
    fun dateToTimestamp(date: Date?): String? {
        return date?.let {
            // Convert to ISO 8601 format with timezone offset for storage
            getInitDateFormater().format(it)
        }
    }

    override fun serialize(
        src: Date?,
        typeOfSrc: Type?,
        context: JsonSerializationContext?,
    ): JsonElement? {
        src ?: return null
        return JsonPrimitive(getInitDateFormater().format(src))
    }

    override fun deserialize(
        json: JsonElement?,
        typeOfT: Type?,
        context: JsonDeserializationContext?,
    ): Date? {
        return fromTimestampNullable(json?.asString)
    }
}
