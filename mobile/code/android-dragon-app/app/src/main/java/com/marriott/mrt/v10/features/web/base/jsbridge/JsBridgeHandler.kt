package com.marriott.mrt.v10.features.web.base.jsbridge

import android.os.Handler
import android.os.Looper
import android.webkit.JavascriptInterface
import com.marriott.mrt.v10.core.crash_reporting.CrashReporter
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.JsBridgePlugin
import org.json.JSONObject
import java.util.concurrent.ConcurrentHashMap

const val JS_BRIDGE_PREFS_NAME = "JSBridge"
const val JS_INTERFACE_NAME = "JSBridge"

class JsBridgeHandler(private var msgToJs: ((String) -> Unit)? = null) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private val plugins = ConcurrentHashMap<String, JsBridgePlugin>()

    @Volatile
    private var isDestroyed = false

    init {
        registerDefaultPlugins()
    }

    private fun registerDefaultPlugins() {
        val plugins = emptyList<JsBridgePlugin>() // add basic plugin here in the feature
        plugins.forEach {
            registerPlugin(it)
        }
    }

    fun registerPlugin(plugin: JsBridgePlugin) {
        plugins[plugin.getActionName()] = plugin
    }

    fun bindMsgToJs(callback: (String) -> Unit) {
        msgToJs = callback
    }

    fun notifyHandlerAttached(onCreated: (JsBridgeHandler) -> Unit) {
        onCreated(this)
    }

    fun detach() {
        mainHandler.removeCallbacksAndMessages(null)
    }

    fun attach() {
        isDestroyed = false
    }

    fun isAlive() = !isDestroyed

    fun destroy() {
        isDestroyed = true
        detach()
    }

    @JavascriptInterface
    fun postMessage(message: String) {
        if (isDestroyed) return
        try {
            val json = JSONObject(message)
            val action = json.getString("action")
            val params = json.optJSONObject("params") ?: JSONObject()
            val callbackId = json.optString("callbackId", null)
                ?.takeIf { it != "null" }

            val plugin = plugins[action]
            if (plugin != null) {
                mainHandler.post {
                    if (isDestroyed) return@post
                    plugin.handle(params) { result ->
                        if (callbackId != null) {
                            sendCallback(callbackId, result)
                        }
                    }
                }
            } else {
                if (callbackId != null) {
                    sendCallback(
                        callbackId,
                        Result.failure(Exception("Handler not found: $action"))
                    )
                }
            }
        } catch (e: Exception) {
            // Best-effort: nothing we can send back without a callbackId.
            CrashReporter.logWarning("JsBridgeHandler.postMessage", throwable = e)
        }
    }

    private fun sendCallback(callbackId: String, result: Result<JSONObject>) {
        val response = JSONObject().apply {
            put("callbackId", callbackId)
        }

        result.fold(
            onSuccess = { data ->
                response.put("success", true)
                response.put("data", data)
            },
            onFailure = { error ->
                response.put("success", false)
                response.put("error", error.message ?: "Unknown error")
            }
        )

        val jsCode = "window.MarriottJSBridge._receiveFromNative($response);"
        dispatchToJs(jsCode)
    }

    fun sendMessageToJS(message: JSONObject) {
        val jsCode = "window.MarriottJSBridge._receiveFromNative($message);"
        dispatchToJs(jsCode)
    }

    private fun dispatchToJs(jsCode: String) {
        if (isDestroyed) return
        mainHandler.post {
            if (isDestroyed) return@post
            msgToJs?.invoke(jsCode)
        }
    }
}
