package com.marriott.mrt.v10.features.web.base.manager

import android.content.Context
import android.content.ContextWrapper
import android.content.MutableContextWrapper
import android.graphics.Color
import android.os.Looper
import android.view.ViewGroup
import android.webkit.CookieManager
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import androidx.annotation.MainThread
import com.marriott.mrt.core.logging.TLogger
import com.marriott.mrt.v10.features.web.base.jsbridge.JS_INTERFACE_NAME
import com.marriott.mrt.v10.features.web.base.jsbridge.JsBridgeHandlerCache
import com.marriott.mrt.v10.features.web.base.manager.WebViewManager.Companion.destroy
import com.marriott.mrt.v10.features.web.base.manager.WebViewManager.Companion.recycle

private const val KEEP_ALIVE_CAPACITY = 3

private const val TAG = "WebViewManager"

/**
 * Manages pooled WebView instances. All public APIs must be called on the main thread;
 * [keepAlivePool] is not thread-safe.
 */
@SuppressWarnings("SetJavaScriptEnabled")
class WebViewManager private constructor() {

    companion object {
        /**
         * Singleton instance.
         *
         * Lint reports a StaticFieldLeak warning because this class indirectly holds [spareWebView],
         * which internally contains a Context reference.
         * However, this class ensures no Activity leakage through the following invariants:
         * - [spareWebView] is always created with ApplicationContext (see [warmupSpareWebView]);
         * - During [recycle], [MutableContextWrapper.baseContext] is reset to ApplicationContext,
         *   and a final safety check via [isSafeForSparePool] is performed before allowing entry into the idle pool.
         * Hence, the Lint warning is explicitly suppressed here.
         */
        @SuppressWarnings("StaticFieldLeak")
        private var INSTANCE: WebViewManager? = null

        private fun getInstance() = INSTANCE ?: synchronized(WebViewManager::class.java) {
            INSTANCE ?: WebViewManager().also { INSTANCE = it }
        }

        fun prepare(context: Context) = getInstance().prepare(context)

        @MainThread
        fun destroy() = getInstance().destroy()

        /**
         * Called when memory is tight: Clears the keep-alive pool and retains only one idle [spareWebView].
         * The difference from [destroy] is that it preserves the pre-warmed instance for instant reuse in subsequent obtain calls.
         */
        @MainThread
        fun trimToSpare() = getInstance().trimToSpare()

        @MainThread
        fun obtain(context: Context, url: String): WebView = getInstance()
            .obtain(context, url)

        @MainThread
        fun recycle(webView: WebView, url: String?) = getInstance().recycle(webView, url)
    }

    private var spareWebView: WebView? = null

    private val keepAlivePool: LinkedHashMap<String, WebView> = LinkedHashMap(KEEP_ALIVE_CAPACITY, 0.75f, true)

    private fun prepare(context: Context) {
        val appContext = context.applicationContext
        Looper.myQueue().addIdleHandler {
            warmupSpareWebView(appContext)
            false
        }
    }

    private fun warmupSpareWebView(appContext: Context) {
        if (spareWebView == null) {
            try {
                // Created with ApplicationContext to ensure the idle instance never holds an Activity from the start.
                spareWebView = create(appContext.applicationContext)
            } catch (e: Exception) {
                TLogger.e(TAG, "warmupSpareWebView failed", e)
            }
        }
    }

    private fun create(context: Context): WebView {
        // Always use MutableContextWrapper as the baseContext to safely switch between Activities without holding Activity references.
        val wrapper = MutableContextWrapper(context)
        val webView = WebView(wrapper)
        webView.apply {
            clipToOutline = true
            setBackgroundColor(Color.TRANSPARENT)
            overScrollMode = WebView.OVER_SCROLL_NEVER
            isVerticalScrollBarEnabled = false
            settings.apply {
                allowFileAccess = true
                cacheMode = WebSettings.LOAD_CACHE_ELSE_NETWORK
                domStorageEnabled = true
                javaScriptEnabled = true
                loadWithOverviewMode = true
                displayZoomControls = false
                useWideViewPort = true
                mediaPlaybackRequiresUserGesture = true
            }
        }
        CookieManager.getInstance().setAcceptThirdPartyCookies(webView, true)
        return webView
    }

    private fun obtain(context: Context, url: String): WebView {
        val cached = keepAlivePool.remove(url)
        val webView: WebView
        val reuseFromKeepAlive: Boolean
        if (cached != null) {
            webView = cached
            reuseFromKeepAlive = true
        } else {
            webView = spareWebView?.also { spareWebView = null } ?: create(context)
            reuseFromKeepAlive = false
        }
        (webView.context as? MutableContextWrapper)?.baseContext = context
        if (webView.parent != null) {
            (webView.parent as ViewGroup).removeView(webView)
        }
        // Clear clients before reuse to prevent corruption from the previous page's client.
        webView.tag = null
        webView.webChromeClient = null
        webView.webViewClient = WebViewClient()
        webView.setOnLongClickListener(null)
        webView.setDownloadListener(null)
        if (!reuseFromKeepAlive && webView.url != url) {
            webView.stopLoading()
            webView.clearHistory()
        }
        if (!reuseFromKeepAlive) {
            JsBridgeHandlerCache.retainWebView(url)
        }
        return webView
    }

    /**
     * Recycles the WebView:
     * - Unbinds all Activity/Composable related callbacks to prevent long-term references;
     * - Resets the baseContext of [MutableContextWrapper] to ApplicationContext;
     * - If the WebView's current URL is valid, stores it in the keep-alive pool to preserve page states
     *   (scroll position, form data, JS context), allowing direct reuse on next obtain with the same URL without reloading;
     * - Otherwise, returns it to the single idle slot as a pre-warmed instance for new pages;
     * - Destroys the instance directly if the pool is full or safety invariants are not satisfied.
     *
     * @param url able to call webView.url to get current url . but sometimes it is not the same as the original one.
     * so add this to pass the original url
     */
    private fun recycle(webView: WebView, url: String? = null) {
        try {
            webView.webChromeClient = null
            webView.webViewClient = WebViewClient()
            webView.setOnLongClickListener(null)
            webView.setDownloadListener(null)
            webView.tag = null
            if (webView.parent != null) {
                (webView.parent as ViewGroup).removeView(webView)
            }
            (webView.context as? MutableContextWrapper)?.let { wrapper ->
                wrapper.baseContext = wrapper.baseContext.applicationContext
            }
            runCatching { webView.removeJavascriptInterface(JS_INTERFACE_NAME) }

            val cacheKey = url ?: webView.url
            if (!isSafeForSparePool(webView)) {
                webView.stopLoading()
                webView.removeAllViews()
                releaseHandlerForUrl(cacheKey)
                webView.destroy()
                return
            }
            when {
                !cacheKey.isNullOrBlank() && cacheKey != "about:blank" -> {
                    val previous = keepAlivePool.put(cacheKey, webView)
                    if (previous != null && previous !== webView) {
                        destroyQuietly(previous, cacheKey)
                    }
                    trimKeepAlivePool()
                }
                spareWebView == null -> {
                    webView.stopLoading()
                    releaseHandlerForUrl(cacheKey)
                    spareWebView = webView
                }
                else -> {
                    webView.stopLoading()
                    webView.removeAllViews()
                    releaseHandlerForUrl(cacheKey)
                    webView.destroy()
                }
            }
        } catch (e: Exception) {
            TLogger.e(TAG, "recycle failed", e)
        }
    }

    private fun trimKeepAlivePool() {
        while (keepAlivePool.size > KEEP_ALIVE_CAPACITY) {
            val iterator = keepAlivePool.entries.iterator()
            if (!iterator.hasNext()) break
            val entry = iterator.next()
            iterator.remove()
            destroyQuietly(
                webView = entry.value,
                cacheKey = entry.key,
            )
        }
    }

    private fun destroyQuietly(webView: WebView, cacheKey: String? = null) {
        try {
            if (webView.parent != null) {
                (webView.parent as ViewGroup).removeView(webView)
            }
            webView.stopLoading()
            webView.loadUrl("about:blank")
            webView.removeAllViews()
            webView.destroy()
            releaseHandlerForUrl(cacheKey)
        } catch (e: Exception) {
            TLogger.e(TAG, "destroyQuietly failed", e)
        }
    }

    private fun releaseHandlerForUrl(url: String?) {
        url?.let { JsBridgeHandlerCache.releaseWebView(it) }
    }

    /**
     * ensure context is ApplicationContext
     */
    private fun isSafeForSparePool(webView: WebView): Boolean {
        val ctx = webView.context
        val base = if (ctx is ContextWrapper) ctx.baseContext else ctx
        return base === base.applicationContext
    }

    private fun destroy() {
        try {
            spareWebView?.let { destroyQuietly(it) }
            spareWebView = null
            keepAlivePool.forEach { (cacheKey, webView) ->
                destroyQuietly(webView, cacheKey)
            }
            keepAlivePool.clear()
            JsBridgeHandlerCache.destroyAll()
        } catch (e: Exception) {
            TLogger.e(TAG, "destroy failed", e)
        }
    }

    private fun trimToSpare() {
        try {
            if (keepAlivePool.isEmpty()) return
            val snapshot = keepAlivePool.entries.toList()
            keepAlivePool.clear()
            snapshot.forEach { (cacheKey, webView) ->
                destroyQuietly(webView, cacheKey)
            }
        } catch (e: Exception) {
            TLogger.e(TAG, "trimToSpare failed", e)
        }
    }
}
