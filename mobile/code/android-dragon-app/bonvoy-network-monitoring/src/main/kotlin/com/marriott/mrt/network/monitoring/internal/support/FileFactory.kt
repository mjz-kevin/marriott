package com.marriott.mrt.network.monitoring.internal.support

import com.marriott.mrt.core.logging.TLogger
import java.io.File
import java.io.IOException
import java.util.concurrent.atomic.AtomicLong

internal object FileFactory {

    private const val tag = "FileFactory"

    private val uniqueIdGenerator = AtomicLong()

    fun create(directory: File) = create(
        directory,
        fileName = "networkmonitoring-${uniqueIdGenerator.getAndIncrement()}"
    )

    fun create(
        directory: File,
        fileName: String,
    ): File? =
        try {
            File(directory, fileName).apply {
                if (exists() && !delete()) {
                    throw IOException("Failed to delete file $this")
                }
                parentFile?.mkdirs()
                if (!createNewFile()) {
                    throw IOException("File $this already exists")
                }
            }
        } catch (e: IOException) {
            TLogger.e(tag, "An error occurred while creating a file", e)
            null
        }
}
