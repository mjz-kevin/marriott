package com.marriott.lockframework.v2.persistence

import androidx.room.TypeConverter
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.lang.reflect.Type
import java.util.Date

object Converters {

    @TypeConverter
    fun toDate(dateLong: Long?): Date? {
        return dateLong?.let { Date(it) }
    }

    @TypeConverter
    fun fromDate(date: Date?): Long? {
        return date?.time
    }

    @TypeConverter
    fun saveMapOfStrings(map: Map<String, String>?): String = toJson(map)

    @TypeConverter
    fun restoreMapOfStrings(value: String): Map<String, String>? = fromJson(value, type())
}

/**
 * Helper class for storing type information of type [T].
 */
private class TypeInformation<T>(
        val type: Type
)

/**
 * Helper function for creating [TypeInformation].
 * Exists solely for compiler to infer types nicely when calling [fromJson]
 * so we don't have to repeat types in code.
 */
private inline fun <reified T> type() = TypeInformation<T>(
        object : TypeToken<T>() {}.type
)

/**
 * Deserializes a JSON string to a value of [T].
 */
private inline fun <reified T> fromJson(
        value: String,
    type: TypeInformation<T>
): T {
    return Gson().fromJson(value, type.type)
}

/**
 * Serializes a value of [T] to a JSON string.
 */
private inline fun <reified T> toJson(value: T): String {
    return Gson().toJson(value)
}
