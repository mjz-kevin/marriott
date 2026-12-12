package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins

import android.content.Context
import android.content.Intent
import android.os.Handler
import android.os.Looper
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.JsBridgePlugin
import org.json.JSONObject

class SharePlugin(val context: Context?) : JsBridgePlugin {
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun getActionName() = "share"

    override fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit) {
        val text = params.optString("text", "")
        if (text.isEmpty()) {
            callback(buildFailedResult("Missing 'text' parameter"))
            return
        }

        mainHandler.post {
            context?.let { context ->
                val intent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, text)
                }
                context.startActivity(
                    Intent.createChooser(intent, params.optString("title", "Share"))
                )
            }
        }
        callback(buildSuccessResult())
    }
}
