package com.marriott.mrt.v10.features.web.base.jsbridge.plugins

import androidx.fragment.app.Fragment
import com.marriott.mrt.v10.features.web.WebController
import org.json.JSONObject

class OpenWebPlugin(
    val fragment: Fragment,
    val webController: WebController,
    val needPopBack: Boolean,
) : JsBridgePlugin {

    override fun getActionName() = "openWeb"

    override fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit) {
        val url = params.optString("url", "")
        if (url.isEmpty()) {
            callback(buildFailedResult("Missing 'path' parameter"))
            return
        }

        if (needPopBack) {
            fragment.parentFragmentManager.popBackStack()
        }
        webController.openWeb(url, fragment)
        callback(buildSuccessResult())
    }
}
