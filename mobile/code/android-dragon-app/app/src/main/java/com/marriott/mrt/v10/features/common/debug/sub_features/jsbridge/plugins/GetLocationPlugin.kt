package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins

import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.JsBridgePlugin
import org.json.JSONObject

class GetLocationPlugin : JsBridgePlugin {
    override fun getActionName() = "getLocation"

    override fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit) {
        val data = JSONObject().apply {
            put("latitude", 0)
            put("longitude", 0)
            put("address", "Beijing")
        }
        callback(Result.success(data))
    }
}
