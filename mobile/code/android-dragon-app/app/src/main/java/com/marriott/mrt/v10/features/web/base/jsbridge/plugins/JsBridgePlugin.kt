package com.marriott.mrt.v10.features.web.base.jsbridge.plugins

import org.json.JSONObject

interface JsBridgePlugin {
    fun getActionName(): String
    fun handle(params: JSONObject, callback: (Result<JSONObject>) -> Unit)

    fun buildFailedResult(error: String) = Result.success(
        JSONObject().apply {
            put("success", false)
            put("error", error)
        }
    )

    fun buildSuccessResult(data: String? = null) = Result.success(
        JSONObject().apply {
            put("success", true)
            put("data", data ?: JSONObject.NULL)
        }
    )
}
