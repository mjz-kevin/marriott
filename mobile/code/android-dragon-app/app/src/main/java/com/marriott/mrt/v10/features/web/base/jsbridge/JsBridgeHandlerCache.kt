package com.marriott.mrt.v10.features.web.base.jsbridge

import java.util.concurrent.ConcurrentHashMap

/**
 * Retains [JsBridgeHandler] instances keyed by URL so pooled WebViews can keep calling the same
 * native handler after Compose disposes and recreates [ExComposeWebView].
 *
 * [webViewRefCounts] tracks how many live WebView instances (on-screen or in the keep-alive pool)
 * still need a handler for each URL. When the count reaches zero, the handler is destroyed.
 */
object JsBridgeHandlerCache {
    private val handlers = ConcurrentHashMap<String, JsBridgeHandler>()
    private val webViewRefCounts = ConcurrentHashMap<String, Int>()

    fun obtain(url: String): JsBridgeHandler {
        val existing = handlers[url]
        if (existing != null && !existing.isAlive()) {
            handlers.remove(url)
        }
        return handlers.getOrPut(url, ::JsBridgeHandler).also(JsBridgeHandler::attach)
    }

    fun peek(url: String) = handlers[url]?.takeIf(JsBridgeHandler::isAlive)

    fun retainWebView(url: String) {
        if (!isValidUrl(url)) return
        webViewRefCounts.merge(url, 1, Int::plus)
    }

    fun releaseWebView(url: String) {
        if (!isValidUrl(url)) return
        webViewRefCounts.compute(url) { key, count ->
            val current = count ?: return@compute null
            val newCount = current - 1
            if (newCount <= 0) {
                webViewRefCounts.remove(key)
                destroyInternal(key)
                null
            } else {
                newCount
            }
        }
    }

    fun destroyAll() {
        handlers.values.forEach(JsBridgeHandler::destroy)
        handlers.clear()
        webViewRefCounts.clear()
    }

    private fun destroyInternal(url: String) {
        handlers.remove(url)?.destroy()
    }

    private fun isValidUrl(url: String) = url.isNotBlank() && url != "about:blank"
}
