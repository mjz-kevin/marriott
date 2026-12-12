package com.marriott.mrt.v10.core.util

import android.content.Context
import androidx.annotation.RawRes
import com.marriott.mrt.core.extensions.readResourceFile
import com.marriott.mrt.core.network.GsonObject

/**
 * Utility methods for reading and deserializing resources
 */
object ResourceUtils {

    /**
     * Read the provided raw resource [resId] and deserialize it into the specified [classType]
     * object.
     */
    fun <T> readJsonResourceFile(context: Context, @RawRes resId: Int, classType: Class<T>): T? =
            GsonObject.fromJson(context.readResourceFile(resId), classType)
}
