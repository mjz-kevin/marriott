package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins

import android.content.Context
import androidx.core.content.edit
import com.marriott.mrt.v10.features.web.base.jsbridge.JS_BRIDGE_PREFS_NAME
import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.JsBridgePlugin
import org.json.JSONObject

class SetStoragePlugin(val context: Context?) : JsBridgePlugin {
    override fun getActionName() = "setStorage"

    override fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit) {
        val key = params.optString("key", "")
        val value = params.opt("value")
        if (key.isEmpty() || value == null) {
            callback(buildFailedResult("Missing 'key' or 'value' parameter"))
            return
        }

        context?.getSharedPreferences(JS_BRIDGE_PREFS_NAME, Context.MODE_PRIVATE)?.edit {
            putString("jsbridge_$key", value.toString())
        }
        callback(buildSuccessResult())
    }
}
