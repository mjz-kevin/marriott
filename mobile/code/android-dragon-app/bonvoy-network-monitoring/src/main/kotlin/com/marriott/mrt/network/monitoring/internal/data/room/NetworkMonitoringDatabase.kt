package com.marriott.mrt.network.monitoring.internal.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.marriott.mrt.network.monitoring.internal.data.entity.HttpTransaction

@Database(entities = [HttpTransaction::class], version = 9, exportSchema = false)
internal abstract class NetworkMonitoringDatabase : RoomDatabase() {
    abstract fun transactionDao(): HttpTransactionDao

    companion object {
        private const val DB_NAME = "networkmonitoring.db"

        fun create(applicationContext: Context): NetworkMonitoringDatabase {
            return Room.databaseBuilder(applicationContext, NetworkMonitoringDatabase::class.java, DB_NAME)
                .fallbackToDestructiveMigration()
                .build()
        }
    }
}
