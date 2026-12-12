package com.marriott.mrt.network.monitoring.internal.support

import okhttp3.HttpUrl

internal class FormattedUrl private constructor(
        val scheme: String,
        val host: String,
        val port: Int,
        val path: String,
        val query: String,
) {
    val pathWithQuery: String
        get() =
            if (query.isBlank()) {
                path
            } else {
                "$path?$query"
            }

    val url: String
        get() {
            return if (shouldShowPort()) {
                "$scheme://$host:$port$pathWithQuery"
            } else {
                "$scheme://$host$pathWithQuery"
            }
        }

    private fun shouldShowPort(): Boolean = when {
        scheme == "https" && port == HTTPS_PORT -> {
            false
        }

        scheme == "http" && port == HTTP_PORT -> {
            false
        }

        else -> true
    }

    companion object {
        private const val HTTPS_PORT = 443
        private const val HTTP_PORT = 80

        fun fromHttpUrl(
                httpUrl: HttpUrl,
                encoded: Boolean,
        ): FormattedUrl {
            return if (encoded) {
                encodedUrl(httpUrl)
            } else {
                decodedUrl(httpUrl)
            }
        }

        private fun encodedUrl(httpUrl: HttpUrl): FormattedUrl {
            val path = httpUrl.encodedPathSegments.joinToString("/")
            return FormattedUrl(
                    httpUrl.scheme,
                    httpUrl.host,
                    httpUrl.port,
                    if (path.isNotBlank()) "/$path" else "",
                    httpUrl.encodedQuery.orEmpty(),
            )
        }

        private fun decodedUrl(httpUrl: HttpUrl): FormattedUrl {
            val path = httpUrl.pathSegments.joinToString("/")
            return FormattedUrl(
                    httpUrl.scheme,
                    httpUrl.host,
                    httpUrl.port,
                    if (path.isNotBlank()) "/$path" else "",
                    httpUrl.query.orEmpty(),
            )
        }
    }
}
