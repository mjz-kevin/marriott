package com.marriott.mrt.v10.core.persistence

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.marriott.mrt.v10.core.models.persistence.property.PreLoadPropertyInfoDao
import com.marriott.mrt.v10.model.property.PreLoadPropertyModel

/**
 * [RoomDatabase] class for new Kotlin-based architecture for Models that are in the
 * Default Database shipped with the app.
 * Entities and DAOs are configured in this class.
 *
 * DOCUMENTATION ON HOW TO USE THIS BUILDER AND GENERATE NEW DEFAULT DB FILES:
 * https://confluence.marriott.com/display/DBU4/Default+Property+File
 */
@Database(
        version = 87,
        exportSchema = false,
        entities = [
            PreLoadPropertyModel::class
        ]
)
@TypeConverters(
        Converters::class
)
abstract class PreLoadDatabase : RoomDatabase() {
    abstract fun preLoadPropertyDao(): PreLoadPropertyInfoDao

    companion object {
        const val NAME = "PreLoadDatabase.db"
    }
}
