package com.marriott.mrt.v10.core.util

import android.content.Context
import android.graphics.Bitmap
import android.media.MediaScannerConnection
import android.net.Uri
import androidx.core.content.FileProvider
import com.marriott.mrt.BuildConfig
import dagger.hilt.android.qualifiers.ApplicationContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject

class DiskCacheUtils @Inject constructor(
        @ApplicationContext val applicationContext: Context
) {

    companion object {
        const val ACTIONABLE_SHARING_DIRECTORY = "actionable_sharing"
        private const val BITMAP_QUALITY = 100
        private const val FILE_PROVIDER_AUTHORITY: String = BuildConfig.APPLICATION_ID + ".provider"
        private val SHARE_FILE_NAME = "IMG_${System.currentTimeMillis()}.jpg"
    }

    /**
     * This methods saves the bitmap in Cache directory and returns the Uri
     */
    fun getUriAfterSave(bitmap: Bitmap, directoryName: String): Uri {
        val dir = getOrCreateCacheDir(directoryName)
        val file = File(dir, SHARE_FILE_NAME)
        val outStream = FileOutputStream(file)
        bitmap.compress(Bitmap.CompressFormat.PNG, BITMAP_QUALITY, outStream)
        outStream.flush()
        outStream.close()
        MediaScannerConnection.scanFile(
                applicationContext,
                arrayOf(file.absolutePath),
                null,
                null
        )
        return FileProvider.getUriForFile(
                applicationContext,
                FILE_PROVIDER_AUTHORITY,
                file
        )
    }

    // Create the directory with given cacheName
    private fun getOrCreateCacheDir(cacheName: String): File {
        val cacheDir = File(applicationContext.cacheDir, cacheName)
        if (!cacheDir.exists()) {
            cacheDir.mkdirs()
        }
        return cacheDir
    }

    // Delete the directory
    fun deleteCacheDir(cacheName: String): Boolean {
        val cacheDir = File(applicationContext.cacheDir, cacheName)
        return deleteDir(cacheDir)
    }

    // Recursively wipe all the files in this directory
    private fun deleteDir(dir: File?): Boolean {
        if (dir != null && dir.isDirectory) {
            val children = dir.list()
            if (children != null) {
                for (child in children) {
                    val success = deleteDir(File(dir, child))
                    if (!success) {
                        return false
                    }
                }
            }
        }

        // The directory is now empty so delete it
        return dir?.delete() ?: false
    }
}
