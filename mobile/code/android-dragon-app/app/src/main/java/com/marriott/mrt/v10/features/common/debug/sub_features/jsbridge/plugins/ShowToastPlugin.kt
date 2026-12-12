package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins

import android.content.Context
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.JsBridgePlugin
import org.json.JSONObject

class ShowToastPlugin(val context: Context?) : JsBridgePlugin {
    private val mainHandler = Handler(Looper.getMainLooper())

    override fun getActionName(): String = "showToast"

    override fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit) {
        val message = params.optString("message", "")
        if (message.isEmpty()) {
            callback(buildFailedResult("Missing 'message' parameter"))
            return
        }

        val duration = if (params.optString("duration") == "long") Toast.LENGTH_LONG else Toast.LENGTH_SHORT

        mainHandler.post {
            context?.let { context ->
                Toast.makeText(context, message, duration).show()
            }
        }
        callback(buildSuccessResult())
    }
}
