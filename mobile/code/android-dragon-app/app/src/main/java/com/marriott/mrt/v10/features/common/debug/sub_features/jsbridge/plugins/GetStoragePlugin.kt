package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins

import android.content.Context
import com.marriott.mrt.v10.features.web.base.jsbridge.JS_BRIDGE_PREFS_NAME
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.JsBridgePlugin
import org.json.JSONObject

class GetStoragePlugin(val context: Context?) : JsBridgePlugin {
    override fun getActionName() = "getStorage"

    override fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit) {
        val key = params.optString("key", "")
        if (key.isEmpty()) {
            callback(buildFailedResult("Missing 'key' parameter"))
            return
        }

        val value = context
            ?.getSharedPreferences(JS_BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)
            ?.getString("jsbridge_$key", null)

        callback(buildSuccessResult(value))
    }
}
