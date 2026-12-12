package com.marriott.mrt.v10.features.common.debug.sub_features.jsbridge.plugins

import com.marriott.mrt.v10.features.web.base.jsbridge.plugins.JsBridgePlugin
import org.json.JSONObject

class OpenCameraPlugin : JsBridgePlugin {
    override fun getActionName() = "openCamera"

    override fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit) {
        callback(buildFailedResult("Camera not yet implemented"))
    }
}
