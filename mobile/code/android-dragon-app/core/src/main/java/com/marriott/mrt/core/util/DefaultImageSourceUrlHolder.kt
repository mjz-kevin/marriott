package com.marriott.mrt.core.util

import androidx.annotation.VisibleForTesting
import androidx.core.net.toUri
import com.marriott.mrt.core.logging.TLogger
import java.net.URI

/**
 * In-memory holder for [defaultImageBaseUrl] from content config. Updated whenever config is
 * persisted to or loaded from the database.
 */
object DefaultImageSourceUrlHolder {

    const val KEY_DEFAULT_IMAGE_SOURCE_URL = "defaultImageSourceUrl"

    @Volatile
    private var defaultImageBaseUrl: String? = null

    @Volatile
    private var defaultImageSourceHost: String? = null

    fun update(imageBaseUrl: String?) {
        val formattedImageBaseUrl = imageBaseUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return
        val host = runCatching { URI.create(formattedImageBaseUrl).host }
            .getOrNull()
            ?.takeIf { it.isNotEmpty() }
            ?: return
        defaultImageBaseUrl = formattedImageBaseUrl
        defaultImageSourceHost = host
    }

    @VisibleForTesting
    fun clearForTests() {
        defaultImageBaseUrl = null
        defaultImageSourceHost = null
    }

    fun getDefaultImageBaseUrl(): String? = defaultImageBaseUrl

    fun getDefaultImageUrlHost(): String? = defaultImageSourceHost
}

/**
 * Rewrites the global Marriott cache host to the configured [defaultImageSourceUrl] host
 * while preserving the rest of the URL. If [defaultImageSourceUrl] is blank, or the URL
 * does not use [ImageConstants.Hosts.HOST_CACHE_MARRIOTT], the original URL is returned unchanged.
 */
fun String.toDefaultBaseUrlIfNeeded(): String {
    val targetBaseUrl = DefaultImageSourceUrlHolder.getDefaultImageBaseUrl() ?: return this
    return runCatching {
        if (!startsWith(targetBaseUrl, ignoreCase = true)) {
            val targetUri = targetBaseUrl.toUri()
            toUri().buildUpon().scheme(targetUri.scheme).authority(targetUri.authority).build().toString()
        } else {
            this
        }
    }.getOrElse {
        TLogger.e("ImageConstants", it.message, it)
        this
    }
}
