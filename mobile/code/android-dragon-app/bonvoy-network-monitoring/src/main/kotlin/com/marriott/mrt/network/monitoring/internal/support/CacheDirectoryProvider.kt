package com.marriott.mrt.network.monitoring.internal.support

import java.io.File

/**
 * An interface that returns a reference to a cache directory where temporary files can be
 * saved.
 */
fun interface CacheDirectoryProvider {
    fun provide(): File?
}
