package com.marriott.lockframework.v2.persistence

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.marriott.lockframework.v2.dao.RoomKeyDao
import com.marriott.lockframework.v2.model.RoomKey
import com.marriott.mrt.core.logging.TLogger
import java.io.File

@Database(entities = [RoomKey::class], version = 1, exportSchema = false)
@TypeConverters(Converters::class)
abstract class MobileKeyDatabase : RoomDatabase() {
    abstract fun roomKeyDao(): RoomKeyDao

    companion object {
        private const val TAG = "MK_DATABASE"
        const val DATABASE_NAME = "mobile_key_db"

        private val DATABASE_EXTRA_FILES = arrayOf("-journal", "-shm", "-wal")

        @Volatile
        private var INSTANCE: MobileKeyDatabase? = null

        fun getDatabase(context: Context): MobileKeyDatabase = INSTANCE ?: synchronized(this) {
            INSTANCE ?: buildDatabase(context.applicationContext).also { INSTANCE = it }
        }

        fun recoverFromCorruption(context: Context, throwable: Throwable?) {
            TLogger.e(TAG, "Recovering from corrupted mobile_key_db", throwable)
            synchronized(this) {
                closeAndClearInstance()
                deleteDatabaseFiles(context.applicationContext)
            }
        }

        private fun closeAndClearInstance() {
            INSTANCE?.close()
            INSTANCE = null
        }

        private fun buildDatabase(context: Context): MobileKeyDatabase {
            return Room.databaseBuilder(
                context = context,
                klass = MobileKeyDatabase::class.java,
                name = DATABASE_NAME,
            )
                .fallbackToDestructiveMigration()
                .build()
        }

        private fun deleteDatabaseFiles(context: Context) {
            val dbFile = context.getDatabasePath(DATABASE_NAME)
            try {
                DATABASE_EXTRA_FILES.forEach { extra ->
                    val extraFile = File(dbFile.absolutePath + extra)
                    if (extraFile.exists()) {
                        extraFile.delete()
                    }
                }

                if (dbFile.exists()) {
                    TLogger.d(
                        tag = TAG,
                        message = if (dbFile.delete()) {
                            "Successfully deleted corrupted mobile_key_db."
                        } else {
                            "Failed to delete corrupted mobile_key_db."
                        },
                    )
                }
            } catch (e: Exception) {
                TLogger.e(TAG, "Failed to delete corrupted mobile_key_db.", e)
            }
        }
    }
}
