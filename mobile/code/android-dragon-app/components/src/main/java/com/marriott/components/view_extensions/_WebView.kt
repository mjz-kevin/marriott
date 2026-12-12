package com.marriott.components.view_extensions

import android.annotation.SuppressLint
import android.webkit.WebView
import androidx.core.view.doOnAttach
import androidx.databinding.BindingAdapter

private const val LAST_BOUND_URL_TAG = 0x57454256
private const val JS_BRIDGE_ATTACH_RESYNC_PENDING_TAG = 0x57454257

private var WebView.lastBoundUrl: String?
    get() = getTag(LAST_BOUND_URL_TAG) as? String
    set(value) = setTag(LAST_BOUND_URL_TAG, value)

/**
 * Method loads the [url] and pass headers [headerMap] if given into [this] WebView
 */
@BindingAdapter("android:url", "android:headers")
fun WebView.loadWebContent(url: String, headerMap: Map<String, String>) {
    if (url.isEmpty()) {
        lastBoundUrl = null
        return
    }
    if (url == lastBoundUrl) return
    lastBoundUrl = url
    loadUrl(url, headerMap)
}

fun WebView.forceLoadWebContent(url: String, headerMap: Map<String, String>) {
    lastBoundUrl = null
    loadWebContent(url, headerMap)
}

/**
 * Method applies the common settings to [this] webview
 */
@SuppressLint("SetJavaScriptEnabled")
fun WebView.applySettings() {
    settings.allowContentAccess = true
    settings.allowFileAccess = true
    settings.javaScriptEnabled = true
    settings.domStorageEnabled = true
    settings.useWideViewPort = true
    settings.loadWithOverviewMode = true
    settings.setSupportZoom(false)
    settings.builtInZoomControls = false
    settings.displayZoomControls = false
}

fun WebView.safeEvaluateJavascript(script: String) {
    if (!isAttachedToWindow) return
    runCatching { evaluateJavascript(script, null) }
}

private const val RESYNC_JS_BRIDGE =
    "if(typeof JSBridge!=='undefined'){window.JSBridge=JSBridge;}"

fun WebView.resyncJsBridgeInterface(bridgeScript: String? = null) {
    fun inject() {
        runCatching { evaluateJavascript(RESYNC_JS_BRIDGE, null) }
        bridgeScript?.let { runCatching { evaluateJavascript(it, null) } }
    }

    if (isAttachedToWindow) {
        inject()
    } else {
        scheduleJsBridgeResyncWhenAttached(bridgeScript)
    }
}

fun WebView.clearJsBridgeResyncSchedule() {
    setTag(JS_BRIDGE_ATTACH_RESYNC_PENDING_TAG, null)
}

private fun WebView.scheduleJsBridgeResyncWhenAttached(bridgeScript: String?) {
    if (getTag(JS_BRIDGE_ATTACH_RESYNC_PENDING_TAG) == true) return
    setTag(JS_BRIDGE_ATTACH_RESYNC_PENDING_TAG, true)
    doOnAttach {
        clearJsBridgeResyncSchedule()
        resyncJsBridgeInterface(bridgeScript)
    }
}
