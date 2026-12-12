package com.marriott.mrt.v10.core.util

import android.content.Context
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import java.io.File

/** @return The name of the database. */
internal const val WORK_DATABASE_NAME = "androidx.work.workdb"

// Supporting files for a SQLite database
private val DATABASE_EXTRA_FILES = arrayOf("-journal", "-shm", "-wal")

/**
 * Copy logic of get database file and name from androidx.work.impl.WorkDatabasePathHelper
 */
object WorkDatabaseUtils {

    fun deleteDatabase(context: Context, throwable: Throwable?) {
        CrashReporter.logError(
                title = "WorkManager Exception",
                message = "WorkManager initialization failed. Deleting database.",
                throwable = throwable
        )

        val dbFile = getNoBackupPath(context)
        try {
            DATABASE_EXTRA_FILES.forEach { extra ->
                val dbFileExtra = File(dbFile.absolutePath + extra)
                if (dbFileExtra.exists()) dbFileExtra.delete()
            }

            if (dbFile.exists()) {
                if (dbFile.delete()) {
                    CrashReporter.logWarning(
                            title = "WorkManager Exception",
                            message = "Successfully deleted corrupted WorkManager database."
                    )
                } else {
                    CrashReporter.logError(
                            title = "WorkManager Exception",
                            message = "Failed to delete corrupted WorkManager database."
                    )
                }
            } else {
                CrashReporter.logWarning(
                        title = "WorkManager Exception",
                        message = "WorkManager database file not found."
                )
            }
        } catch (e: Exception) {
            CrashReporter.logError(
                    title = "WorkManager Exception",
                    message = "Failed to delete corrupted WorkManager database.",
                    throwable = e
            )
        }
    }

    private fun getNoBackupPath(context: Context): File {
        return File(Api21Impl.getNoBackupFilesDir(context), WORK_DATABASE_NAME)
    }

    internal object Api21Impl {
        fun getNoBackupFilesDir(context: Context): File {
            return context.noBackupFilesDir
        }
    }
}